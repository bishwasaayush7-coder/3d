package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.EspressoGlass
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.SpiceOrange
import com.example.ui.theme.StoneDim
import com.example.ui.theme.SubtleGlassStroke
import com.example.ui.theme.VegGreen

@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    borderWidth: Dp = 1.dp,
    accentBorder: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val borderBrush = if (accentBorder) {
        Brush.linearGradient(
            colors = listOf(
                GoldBright.copy(alpha = 0.55f),
                AmberPrimary.copy(alpha = 0.16f),
                SubtleGlassStroke
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.06f),
                AmberPrimary.copy(alpha = 0.12f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xD8241C14),
                        EspressoGlass
                    )
                )
            )
            .border(borderWidth, borderBrush, shape),
        content = content
    )
}

/** Atmospheric espresso backdrop with subtle warm amber ambient orbs. */
@Composable
fun AtmosphericBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = EspressoVoid)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x30F59E0B), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.width * 0.72f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x1CD97706), Color.Transparent),
                center = Offset(size.width * 0.1f, size.height * 0.42f),
                radius = size.width * 0.65f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x1AFBBF24), Color.Transparent),
                center = Offset(size.width * 0.9f, size.height * 0.86f),
                radius = size.width * 0.68f
            )
        )
    }
}

/** Classic Indian/Nepali veg or non-veg square emblem dot. */
@Composable
fun DietaryIndicator(isVeg: Boolean, modifier: Modifier = Modifier) {
    val color = if (isVeg) VegGreen else NonVegRed
    Box(
        modifier = modifier
            .size(16.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xCC0D0A07))
            .border(1.4.dp, color, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun ArBadge(modifier: Modifier = Modifier, compact: Boolean = true) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(99.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xCC1B130B), Color(0xCC301F0C))
                )
            )
            .border(
                1.dp,
                GoldBright.copy(alpha = 0.65f),
                RoundedCornerShape(99.dp)
            )
            .padding(horizontal = if (compact) 7.dp else 10.dp, vertical = if (compact) 3.dp else 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.ViewInAr,
            contentDescription = "3D and AR Ready",
            tint = GoldBright,
            modifier = Modifier.size(if (compact) 11.dp else 14.dp)
        )
        Text(
            text = if (compact) "3D/AR" else "3D / AR READY",
            style = MaterialTheme.typography.labelSmall,
            color = GoldBright
        )
    }
}

@Composable
fun SpiceMeter(level: Int, modifier: Modifier = Modifier) {
    if (level <= 0) {
        Text(
            text = "Mild / Sweet",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(3) { idx ->
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (idx < level) SpiceOrange else StoneDim.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp)
                )
            }
            val label = when (level) {
                1 -> "Mild"
                2 -> "Medium"
                else -> "Spicy"
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = SpiceOrange,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}
