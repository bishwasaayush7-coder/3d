package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MenuItemEntity
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CreamText
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.GoldBright
import com.example.util.formatNpr
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hero 3D floating/orbiting dish showcase carousel for featured signature items.
 */
@Composable
fun Featured3DShowcase(
    items: List<MenuItemEntity>,
    onDishClick: (MenuItemEntity) -> Unit,
    onQuickAdd: (MenuItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val infiniteTransition = rememberInfiniteTransition(label = "showcaseOrbit")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitPhase"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "3D Signature Showcase",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CreamText
                )
                Text(
                    text = "Drag any card to tilt • Tap for AR table view",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items, key = { "feat_${it.id}" }) { dish ->
                val itemPhase = phase + (dish.id * 1.1f)
                val floatY = sin(itemPhase) * 6f
                val swayRotY = cos(itemPhase) * 5f

                Tilt3DCard(
                    modifier = Modifier
                        .width(268.dp)
                        .height(216.dp),
                    onClick = { onDishClick(dish) }
                ) {
                    GlassContainer(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(24.dp),
                        accentBorder = true
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Subtle rotating 3D pedestal ring behind floating dish
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width * 0.72f
                                val cy = size.height * 0.44f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0x40F59E0B), Color.Transparent),
                                        center = Offset(cx, cy),
                                        radius = 120.dp.toPx()
                                    )
                                )
                                drawOval(
                                    color = GoldBright.copy(alpha = 0.28f),
                                    topLeft = Offset(cx - 70.dp.toPx(), cy + 32.dp.toPx()),
                                    size = Size(140.dp.toPx(), 26.dp.toPx()),
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), phase * 20f)
                                    )
                                )
                            }

                            // Floating 3D-styled dish image
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 12.dp, end = 12.dp)
                                    .size(134.dp)
                                    .graphicsLayer {
                                        translationY = floatY
                                        rotationY = swayRotY
                                        cameraDistance = 12f * density
                                        shadowElevation = 18.dp.toPx()
                                    }
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(
                                        1.5.dp,
                                        GoldBright.copy(alpha = 0.55f),
                                        RoundedCornerShape(22.dp)
                                    )
                            ) {
                                DishImage(
                                    item = dish,
                                    contentDescription = dish.name,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // Top-left badges
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp)
                                    .width(120.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (dish.arEnabled) {
                                    ArBadge(compact = true)
                                }
                                if (dish.badgeText.isNotBlank()) {
                                    Text(
                                        text = dish.badgeText.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    DietaryIndicator(isVeg = dish.isVeg)
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${dish.rating}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CreamText
                                    )
                                }
                            }

                            // Bottom info strip
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xE60C0906))
                                        )
                                    )
                                    .padding(start = 14.dp, end = 12.dp, bottom = 12.dp, top = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dish.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CreamText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatNpr(dish.priceNpr),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldBright
                                    )
                                }
                                androidx.compose.material3.IconButton(
                                    onClick = { onQuickAdd(dish) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(GoldBright, AmberPrimary)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Quick add ${dish.name}",
                                            tint = EspressoVoid,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
