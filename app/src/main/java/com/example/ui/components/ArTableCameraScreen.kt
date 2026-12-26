package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.MenuItemEntity
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CreamText
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.StoneMuted
import com.example.util.formatNpr
import com.example.util.sanitizeTableNumber

/**
 * Full-screen live in-app Camera AR View where customers see the real rear camera feed
 * and place, drag, resize, tilt, and rotate any 3D dish right on their restaurant table.
 */
@Composable
fun ArTableCameraScreen(
    activeDish: MenuItemEntity,
    allDishes: List<MenuItemEntity>,
    tableNumber: String,
    onSelectDish: (MenuItemEntity) -> Unit,
    onAddToCart: (Long, Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf(false) }
    var showSurfaceGrid by remember { mutableStateOf(true) }
    var isLockedOnTable by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(false) }

    // 3D AR Placement Transform State
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var scale by remember { mutableFloatStateOf(1f) }
    var rotationYDeg by remember { mutableFloatStateOf(0f) }
    var tiltXDeg by remember { mutableFloatStateOf(24f) } // Natural tabletop angle

    val animatedTiltX by animateFloatAsState(
        targetValue = tiltXDeg,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "arTiltX"
    )
    val animatedRotY by animateFloatAsState(
        targetValue = rotationYDeg,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "arRotY"
    )
    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "arScale"
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) cameraError = false
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "arReticle")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EspressoVoid)
            .pointerInput(isLockedOnTable) {
                if (!isLockedOnTable) {
                    detectTransformGestures { _, pan, zoom, rotate ->
                        offsetX = (offsetX + pan.x).coerceIn(-650f, 650f)
                        offsetY = (offsetY + pan.y).coerceIn(-750f, 600f)
                        scale = (scale * zoom).coerceIn(0.45f, 2.3f)
                        rotationYDeg = (rotationYDeg + rotate).coerceIn(-180f, 180f)
                    }
                }
            }
    ) {
        // Layer 1: Live CameraX Rear Feed (or Virtual Tabletop fallback if no camera/denied)
        if (hasCameraPermission && !cameraError) {
            LiveCameraPreview(
                onCameraUnavailable = { cameraError = true },
                modifier = Modifier.fillMaxSize()
            )
            // Subtle warm vignette for legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x660A0705),
                                Color.Transparent,
                                Color.Transparent,
                                Color(0x990A0705)
                            )
                        )
                    )
            )
        } else {
            VirtualTabletopFallback(
                hasPermission = hasCameraPermission,
                cameraError = cameraError,
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Layer 2: Perspective AR Table Surface Grid & Reticle
        if (showSurfaceGrid && !isLockedOnTable) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f + offsetX
                val cy = size.height * 0.50f + offsetY + 68.dp.toPx() * animatedScale
                val lineColor = GoldBright.copy(alpha = 0.28f)
                val horizonY = size.height * 0.34f

                // Subtle tabletop guide lines radiating behind the plate
                for (i in -3..3) {
                    val bottomX = size.width / 2f + i * 110.dp.toPx()
                    val topX = size.width / 2f + i * 28.dp.toPx()
                    drawLine(
                        color = Color.White.copy(alpha = 0.12f),
                        start = Offset(topX, horizonY),
                        end = Offset(bottomX, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                for (j in 0..4) {
                    val t = j / 4f
                    val y = horizonY + (size.height - horizonY) * (t * t)
                    drawLine(
                        color = Color.White.copy(alpha = 0.10f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Glowing dashed AR anchor ring directly under the dish
                drawOval(
                    color = lineColor,
                    topLeft = Offset(cx - 142.dp.toPx() * animatedScale, cy - 38.dp.toPx() * animatedScale),
                    size = Size(284.dp.toPx() * animatedScale, 76.dp.toPx() * animatedScale),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), pulse * 24f)
                    )
                )
            }
        }

        // Layer 3: Interactive 3D Food Dish placed on the Camera Table
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    translationX = offsetX
                    translationY = offsetY
                    scaleX = animatedScale
                    scaleY = animatedScale
                },
            contentAlignment = Alignment.Center
        ) {
            // Soft tabletop contact shadow directly under the plate
            Canvas(
                modifier = Modifier
                    .size(260.dp, 86.dp)
                    .graphicsLayer { translationY = 82.dp.toPx() }
            ) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xB8000000), Color(0x55000000), Color.Transparent),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.width * 0.5f
                    ),
                    size = size
                )
            }

            // 3D tilted plated food model
            Box(
                modifier = Modifier
                    .size(236.dp)
                    .graphicsLayer {
                        rotationX = animatedTiltX
                        rotationY = animatedRotY
                        cameraDistance = 14f * density
                        shadowElevation = 28.dp.toPx()
                    }
                    .clip(CircleShape)
                    .background(Color(0xFF1A140F))
                    .border(
                        width = 3.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                GoldBright.copy(alpha = 0.9f),
                                Color(0xFF423020),
                                AmberPrimary.copy(alpha = 0.7f)
                            )
                        ),
                        shape = CircleShape
                    )
            ) {
                DishImage(
                    item = activeDish,
                    contentDescription = activeDish.name,
                    modifier = Modifier.fillMaxSize()
                )
                // Glossy ceramic rim lighting
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 6.dp,
                            brush = Brush.radialGradient(
                                colors = listOf(Color.Transparent, Color(0x44000000))
                            ),
                            shape = CircleShape
                        )
                )
            }

            // Floating mini dish label above the 3D plate
            if (!isLockedOnTable) {
                GlassContainer(
                    shape = RoundedCornerShape(99.dp),
                    accentBorder = true,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .graphicsLayer { translationY = (-142).dp.toPx() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DietaryIndicator(isVeg = activeDish.isVeg)
                        Text(
                            text = activeDish.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamText,
                            maxLines = 1
                        )
                        Text(
                            text = formatNpr(activeDish.priceNpr),
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright
                        )
                    }
                }
            }
        }

        // Layer 4: Top HUD Bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("close_ar_camera_button")
            ) {
                GlassContainer(shape = CircleShape, modifier = Modifier.size(40.dp)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close AR Camera",
                            tint = CreamText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            GlassContainer(
                shape = RoundedCornerShape(99.dp),
                accentBorder = true
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TableRestaurant,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "AR Table ${sanitizeTableNumber(tableNumber)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright
                    )
                    if (hasCameraPermission && !cameraError) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                    }
                }
            }

            if (activeDish.hasRemote3DModel) {
                GlassContainer(
                    shape = RoundedCornerShape(99.dp),
                    accentBorder = true,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable {
                            launchSceneViewerFromCamera(context, activeDish)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .height(48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewInAr,
                            contentDescription = "Open native Scene Viewer GLB",
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("GLB", style = MaterialTheme.typography.labelSmall, color = CreamText)
                    }
                }
            } else {
                IconButton(onClick = { showSurfaceGrid = !showSurfaceGrid }) {
                    GlassContainer(shape = CircleShape, modifier = Modifier.size(40.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.GridOn,
                                contentDescription = "Toggle table grid",
                                tint = if (showSurfaceGrid) GoldBright else StoneMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Helper hint chip below top bar
        if (!isLockedOnTable) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 66.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0x990D0906))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Drag to place on table • Pinch to resize • 2-finger rotate",
                    style = MaterialTheme.typography.bodySmall,
                    color = CreamText.copy(alpha = 0.9f)
                )
            }
        }

        // Layer 5: Bottom AR Camera Control Deck & Dish Switcher
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Collapsible 3D Tilt / Spin Angle Sliders
            AnimatedVisibility(
                visible = showControls && !isLockedOnTable,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                GlassContainer(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Table Tilt (3D Angle)", style = MaterialTheme.typography.labelSmall, color = StoneMuted)
                            Text("${tiltXDeg.toInt()}°", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                        }
                        Slider(
                            value = tiltXDeg,
                            onValueChange = { tiltXDeg = it },
                            valueRange = 0f..55f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldBright,
                                activeTrackColor = AmberPrimary
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Size on Table", style = MaterialTheme.typography.labelSmall, color = StoneMuted)
                            Text("${(scale * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                        }
                        Slider(
                            value = scale,
                            onValueChange = { scale = it },
                            valueRange = 0.5f..2.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldBright,
                                activeTrackColor = AmberPrimary
                            )
                        )
                    }
                }
            }

            // Dish Switcher Strip right inside AR Camera
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(allDishes, key = { "ar_chip_${it.id}" }) { dish ->
                    val selected = dish.id == activeDish.id
                    GlassContainer(
                        shape = RoundedCornerShape(16.dp),
                        accentBorder = selected,
                        borderWidth = if (selected) 2.dp else 1.dp,
                        modifier = Modifier
                            .width(154.dp)
                            .clickable { onSelectDish(dish) }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DishImage(
                                item = dish,
                                contentDescription = dish.name,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(
                                        1.dp,
                                        if (selected) GoldBright else Color.White.copy(alpha = 0.2f),
                                        CircleShape
                                    )
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dish.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) GoldBright else CreamText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatNpr(dish.priceNpr),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StoneMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Lock / Unlock on Table
                IconButton(
                    onClick = { isLockedOnTable = !isLockedOnTable },
                    modifier = Modifier.testTag("ar_lock_button")
                ) {
                    GlassContainer(shape = CircleShape, accentBorder = isLockedOnTable, modifier = Modifier.size(48.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isLockedOnTable) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = if (isLockedOnTable) "Unlock dish" else "Lock dish on table",
                                tint = if (isLockedOnTable) GoldBright else CreamText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Tilt / Size Controls toggle
                IconButton(
                    onClick = { showControls = !showControls },
                    modifier = Modifier.testTag("ar_controls_toggle")
                ) {
                    GlassContainer(shape = CircleShape, accentBorder = showControls, modifier = Modifier.size(48.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CenterFocusStrong,
                                contentDescription = "Adjust 3D tilt and size",
                                tint = if (showControls) GoldBright else CreamText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Reset Position
                IconButton(
                    onClick = {
                        offsetX = 0f
                        offsetY = 0f
                        scale = 1f
                        rotationYDeg = 0f
                        tiltXDeg = 24f
                        isLockedOnTable = false
                    },
                    modifier = Modifier.testTag("ar_reset_button")
                ) {
                    GlassContainer(shape = CircleShape, modifier = Modifier.size(48.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = "Reset position on table",
                                tint = CreamText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Primary Add to Cart CTA
                Button(
                    onClick = {
                        onAddToCart(activeDish.id, 1)
                        Toast.makeText(context, "Added ${activeDish.name} to order", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberPrimary,
                        contentColor = EspressoVoid
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("ar_add_to_cart_button")
                ) {
                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Add • ${formatNpr(activeDish.priceNpr)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveCameraPreview(
    onCameraUnavailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var providerRef: ProcessCameraProvider? = null

        cameraProviderFuture.addListener({
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                providerRef = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    error("No camera available")
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            }.onFailure {
                onCameraUnavailable()
            }
        }, executor)

        onDispose {
            providerRef?.unbindAll()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@Composable
private fun VirtualTabletopFallback(
    hasPermission: Boolean,
    cameraError: Boolean,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A120C),
                        Color(0xFF281C12),
                        Color(0xFF140E09)
                    )
                )
            )
    ) {
        if (!hasPermission) {
            GlassContainer(
                shape = RoundedCornerShape(18.dp),
                accentBorder = true,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 104.dp, start = 20.dp, end = 20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Allow camera to view food on your real table",
                        style = MaterialTheme.typography.bodySmall,
                        color = CreamText,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = EspressoVoid),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Allow", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        } else if (cameraError) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 104.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xAA0D0906))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Virtual Cafe Tabletop Mode (no camera detected)",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldBright
                )
            }
        }
    }
}

private fun launchSceneViewerFromCamera(context: android.content.Context, dish: MenuItemEntity) {
    val encodedModel = Uri.encode(dish.modelGlbUrl.trim())
    val encodedTitle = Uri.encode(dish.name)
    val sceneViewerUri = Uri.parse(
        "https://arvr.google.com/scene-viewer/1.0?file=$encodedModel&mode=ar_preferred&title=$encodedTitle"
    )
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, sceneViewerUri).setPackage("com.google.android.googlequicksearchbox")
        )
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, sceneViewerUri))
        } catch (_: Exception) {
            Toast.makeText(context, "Scene Viewer unavailable on this device.", Toast.LENGTH_SHORT).show()
        }
    }
}
