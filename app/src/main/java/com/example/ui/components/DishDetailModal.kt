package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.MenuItemEntity
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CreamText
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoElevated
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.StoneMuted
import com.example.util.formatNpr
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DishDetailModal(
    dish: MenuItemEntity,
    onDismiss: () -> Unit,
    onAddToCart: (Long, Int) -> Unit,
    onOpenArCamera: (MenuItemEntity) -> Unit,
    onConfigureArUrl: (MenuItemEntity) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var quantity by remember(dish.id) { mutableIntStateOf(1) }
    var useWebModelViewer by remember(dish.id) { mutableStateOf(dish.hasRemote3DModel) }
    var autoRotate by remember(dish.id) { mutableStateOf(true) }
    var showArSetupDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EspressoCard,
        contentColor = CreamText,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            // Top 3D & AR Interactive Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF23180E), EspressoVoid)
                        )
                    )
            ) {
                if (useWebModelViewer && dish.hasRemote3DModel) {
                    GoogleModelViewerPane(
                        glbUrl = dish.modelGlbUrl,
                        usdzUrl = dish.modelUsdzUrl,
                        title = dish.name,
                        autoRotate = autoRotate,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Interactive3DStudioStage(
                        dish = dish,
                        autoRotate = autoRotate,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Close button
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .testTag("close_detail_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xB80E0A07))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close dish preview",
                            tint = CreamText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Viewer Mode / Auto-Rotate Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dish.arEnabled) {
                        ArBadge(compact = false)
                    }
                    if (dish.hasRemote3DModel) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xCC1B130B))
                                .border(1.dp, AmberPrimary.copy(alpha = 0.55f), RoundedCornerShape(99.dp))
                                .clickable { useWebModelViewer = !useWebModelViewer }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (useWebModelViewer) "3D Card" else "GLB 3D",
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamText
                            )
                        }
                    }
                }

                // Glowing "View in AR (टेबलमा हेर्नुहोस्)" CTA overlaid at bottom of stage
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { autoRotate = !autoRotate },
                        modifier = Modifier.testTag("toggle_rotate_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xCC1B130B))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (autoRotate) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (autoRotate) "Pause 3D rotation" else "Auto rotate 3D",
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { onOpenArCamera(dish) },
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberPrimary,
                            contentColor = EspressoVoid
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .border(1.dp, Color(0xCCFFF2C2), RoundedCornerShape(99.dp))
                            .testTag("view_in_ar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewInAr,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "View in AR (टेबलमा हेर्नुहोस्)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Dish Metadata & Description
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DietaryIndicator(isVeg = dish.isVeg)
                            Text(
                                text = dish.categoryEnum.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                            if (dish.badgeText.isNotBlank()) {
                                Text(
                                    text = "• ${dish.badgeText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StoneMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dish.name,
                            style = MaterialTheme.typography.headlineLarge,
                            color = CreamText
                        )
                    }
                    Text(
                        text = formatNpr(dish.priceNpr),
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Quick stats row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${dish.rating}",
                            style = MaterialTheme.typography.titleSmall,
                            color = CreamText
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = StoneMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${dish.prepTimeMinutes} min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StoneMuted
                        )
                    }
                    SpiceMeter(level = dish.spiceLevel)
                }

                Text(
                    text = dish.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CreamText.copy(alpha = 0.88f)
                )

                // Ingredients chips
                if (dish.ingredientList.isNotEmpty()) {
                    Text(
                        text = "KEY INGREDIENTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        dish.ingredientList.forEach { ingredient ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(EspressoElevated)
                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(99.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = ingredient,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CreamText.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Quantity selector + Add to Cart button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(EspressoElevated)
                            .border(1.dp, AmberPrimary.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier.testTag("detail_qty_minus")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Decrease quantity",
                                tint = CreamText
                            )
                        }
                        Text(
                            text = "$quantity",
                            style = MaterialTheme.typography.titleMedium,
                            color = CreamText,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = { if (quantity < 20) quantity++ },
                            modifier = Modifier.testTag("detail_qty_plus")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Increase quantity",
                                tint = GoldBright
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onAddToCart(dish.id, quantity)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberPrimary,
                            contentColor = EspressoVoid
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("add_to_cart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Add • ${formatNpr(dish.priceNpr * quantity)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }

    if (showArSetupDialog) {
        AlertDialog(
            onDismissRequest = { showArSetupDialog = false },
            containerColor = EspressoElevated,
            titleContentColor = CreamText,
            textContentColor = StoneMuted,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.ViewInAr,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text("AR Table Preview", style = MaterialTheme.typography.headlineMedium)
            },
            text = {
                Text(
                    "To place \"${dish.name}\" directly on your table with Google Scene Viewer / WebXR, add a .glb 3D model URL (and optional .usdz URL for iOS) in the Owner / QR panel.\n\nMeanwhile, drag the 3D card above to inspect it from every angle!",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showArSetupDialog = false
                        onConfigureArUrl(dish)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberPrimary,
                        contentColor = EspressoVoid
                    )
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add .glb URL")
                }
            },
            dismissButton = {
                TextButton(onClick = { showArSetupDialog = false }) {
                    Text("Keep Exploring", color = GoldBright)
                }
            }
        )
    }
}

@Composable
private fun Interactive3DStudioStage(
    dish: MenuItemEntity,
    autoRotate: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "stageSpin")
    val orbit by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stageOrbit"
    )
    var dragRotX by remember { mutableFloatStateOf(0f) }
    var dragRotY by remember { mutableFloatStateOf(0f) }

    val animRotX by animateFloatAsState(
        targetValue = dragRotX,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "stageRotX"
    )
    val animRotY by animateFloatAsState(
        targetValue = if (autoRotate && dragRotY == 0f) sin(orbit) * 18f else dragRotY,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow),
        label = "stageRotY"
    )
    val floatOffset = if (autoRotate) sin(orbit * 2f) * 8f else 0f

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragRotY = (dragRotY + dragAmount.x * 0.25f).coerceIn(-35f, 35f)
                        dragRotX = (dragRotX - dragAmount.y * 0.22f).coerceIn(-25f, 25f)
                    },
                    onDragEnd = {
                        dragRotX = 0f
                        dragRotY = 0f
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // 3D floor pedestal rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.74f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x45F59E0B), Color.Transparent),
                    center = Offset(cx, size.height * 0.45f),
                    radius = size.minDimension * 0.65f
                )
            )
            drawOval(
                color = GoldBright.copy(alpha = 0.3f),
                topLeft = Offset(cx - 120.dp.toPx(), cy - 22.dp.toPx()),
                size = Size(240.dp.toPx(), 44.dp.toPx()),
                style = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), orbit * 22f)
                )
            )
            drawOval(
                color = AmberPrimary.copy(alpha = 0.2f),
                topLeft = Offset(cx - 90.dp.toPx(), cy - 14.dp.toPx()),
                size = Size(180.dp.toPx(), 28.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Elevated rotating 3D dish card
        Box(
            modifier = Modifier
                .size(216.dp, 180.dp)
                .graphicsLayer {
                    rotationX = animRotX
                    rotationY = animRotY
                    translationY = floatOffset - 16f
                    cameraDistance = 14f * density
                    shadowElevation = 28.dp.toPx()
                }
                .clip(RoundedCornerShape(28.dp))
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(GoldBright.copy(alpha = 0.8f), AmberPrimary.copy(alpha = 0.25f), Color.White.copy(alpha = 0.3f))
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
        ) {
            DishImage(
                item = dish,
                contentDescription = dish.name,
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 72.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.TouchApp,
                contentDescription = null,
                tint = StoneMuted,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Drag to tilt 3D",
                style = MaterialTheme.typography.labelSmall,
                color = StoneMuted
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun GoogleModelViewerPane(
    glbUrl: String,
    usdzUrl: String,
    title: String,
    autoRotate: Boolean,
    modifier: Modifier = Modifier
) {
    val htmlContent = remember(glbUrl, usdzUrl, title, autoRotate) {
        val iosAttr = if (usdzUrl.isNotBlank()) """ios-src="$usdzUrl"""" else ""
        val rotateAttr = if (autoRotate) "auto-rotate" else ""
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <script type="module" src="https://ajax.googleapis.com/ajax/libs/model-viewer/3.4.0/model-viewer.min.js"></script>
          <style>
            html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #140F0A; overflow: hidden; }
            model-viewer { width: 100%; height: 100%; --poster-color: #140F0A; }
          </style>
        </head>
        <body>
          <model-viewer
            src="$glbUrl"
            $iosAttr
            alt="$title"
            ar
            ar-modes="webxr scene-viewer quick-look"
            camera-controls
            $rotateAttr
            shadow-intensity="1"
            exposure="1.05">
          </model-viewer>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                webViewClient = WebViewClient()
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                }
                setBackgroundColor(android.graphics.Color.parseColor("#140F0A"))
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("https://modelviewer.dev", htmlContent, "text/html", "utf-8", null)
        },
        modifier = modifier
    )
}

private fun launchSceneViewerAr(context: android.content.Context, dish: MenuItemEntity) {
    val encodedModel = Uri.encode(dish.modelGlbUrl.trim())
    val encodedTitle = Uri.encode(dish.name)
    val sceneViewerUri = Uri.parse(
        "https://arvr.google.com/scene-viewer/1.0?file=$encodedModel&mode=ar_preferred&title=$encodedTitle"
    )
    val intent = Intent(Intent.ACTION_VIEW, sceneViewerUri).apply {
        setPackage("com.google.android.googlequicksearchbox")
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, sceneViewerUri))
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "AR Scene Viewer is unavailable on this device.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
