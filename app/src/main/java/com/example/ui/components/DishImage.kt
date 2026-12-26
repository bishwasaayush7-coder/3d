package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MenuItemEntity
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GoldBright

fun resolveDishDrawable(imageResKey: String): Int = when (imageResKey.lowercase()) {
    "burger" -> R.drawable.img_gourmet_burger_1798279563886
    "pizza" -> R.drawable.img_woodfired_pizza_1798279565018
    "coffee", "drink" -> R.drawable.img_specialty_coffee_1798279565252
    else -> R.drawable.img_momo_platter_1798279562764
}

/**
 * Renders either an owner-supplied remote image URL, bundled food photography,
 * or a richly shaded dark-chocolate plated dessert graphic for desserts without URLs.
 */
@Composable
fun DishImage(
    item: MenuItemEntity,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val hasCustomUrl = item.imageUrl.isNotBlank() &&
        (item.imageUrl.startsWith("http://") || item.imageUrl.startsWith("https://"))

    if (!hasCustomUrl && item.imageResKey.equals("dessert", ignoreCase = true)) {
        MoltenDessertArtwork(modifier = modifier)
    } else {
        val fallbackRes = resolveDishDrawable(item.imageResKey)
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(fallbackRes)
        } else {
            null
        }
        AsyncImage(
            model = if (hasCustomUrl) item.imageUrl else fallbackRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = painterResource(fallbackRes),
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
private fun MoltenDessertArtwork(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF432615),
                        Color(0xFF1F120A),
                        Color(0xFF0E0906)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.56f
            val rx = size.width * 0.36f
            val ry = size.height * 0.14f

            // Plate warm halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55F59E0B), Color.Transparent),
                    center = Offset(cx, cy - ry * 0.7f),
                    radius = size.minDimension * 0.55f
                )
            )
            // Slate plate ellipse
            drawOval(
                color = Color(0xFF161311),
                topLeft = Offset(cx - rx, cy - ry * 0.25f),
                size = Size(rx * 2f, ry * 2f)
            )
            // Golden rim
            drawOval(
                brush = Brush.horizontalGradient(listOf(Color(0x66FBBF24), Color(0x11F59E0B), Color(0x66FBBF24))),
                topLeft = Offset(cx - rx * 0.94f, cy - ry * 0.12f),
                size = Size(rx * 1.88f, ry * 1.74f)
            )
            // Molten chocolate dome shadow
            drawOval(
                color = Color(0xFF2B150B),
                topLeft = Offset(cx - rx * 0.45f, cy - ry * 1.45f),
                size = Size(rx * 0.9f, ry * 1.9f)
            )
            // Flowing amber caramel drizzle
            drawCircle(
                color = AmberPrimary.copy(alpha = 0.85f),
                radius = size.minDimension * 0.08f,
                center = Offset(cx, cy - ry * 0.9f)
            )
            drawCircle(
                color = GoldBright.copy(alpha = 0.35f),
                radius = size.minDimension * 0.03f,
                center = Offset(cx - rx * 0.5f, cy + ry * 0.3f)
            )
            drawCircle(
                color = GoldBright.copy(alpha = 0.3f),
                radius = size.minDimension * 0.024f,
                center = Offset(cx + rx * 0.48f, cy + ry * 0.15f)
            )
        }
        Icon(
            imageVector = Icons.Rounded.Cake,
            contentDescription = "Molten dark chocolate cake",
            tint = GoldBright.copy(alpha = 0.9f),
            modifier = Modifier.size(38.dp)
        )
    }
}
