package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.RunnerCharacter

@Composable
fun CharacterAvatar(
    character: RunnerCharacter,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Glow halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(character.accentColor.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(cx, h * 0.48f),
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = Offset(cx, h * 0.48f)
        )

        // Shadow base
        drawOval(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(cx - w * 0.22f, h * 0.85f),
            size = Size(w * 0.44f, h * 0.08f)
        )

        // Legs
        drawRoundRect(
            color = character.pantsColor,
            topLeft = Offset(cx - w * 0.14f, h * 0.58f),
            size = Size(w * 0.11f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = character.pantsColor,
            topLeft = Offset(cx + w * 0.03f, h * 0.58f),
            size = Size(w * 0.11f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )

        // Sneakers
        drawRoundRect(
            color = character.shoeColor,
            topLeft = Offset(cx - w * 0.17f, h * 0.77f),
            size = Size(w * 0.15f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = character.shoeColor,
            topLeft = Offset(cx + w * 0.02f, h * 0.77f),
            size = Size(w * 0.15f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )

        // Jacket torso
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(character.bodyColor, character.jacketColor)),
            topLeft = Offset(cx - w * 0.18f, h * 0.35f),
            size = Size(w * 0.36f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Center jacket stripe
        drawRoundRect(
            color = character.accentColor,
            topLeft = Offset(cx - w * 0.04f, h * 0.36f),
            size = Size(w * 0.08f, h * 0.23f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Arms
        drawRoundRect(
            color = character.jacketColor,
            topLeft = Offset(cx - w * 0.28f, h * 0.37f),
            size = Size(w * 0.10f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            color = character.jacketColor,
            topLeft = Offset(cx + w * 0.18f, h * 0.37f),
            size = Size(w * 0.10f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        // Head
        drawCircle(
            color = character.skinColor,
            radius = w * 0.135f,
            center = Offset(cx, h * 0.24f)
        )
        // Cap / Hair
        drawArc(
            color = character.hairColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - w * 0.145f, h * 0.095f),
            size = Size(w * 0.29f, h * 0.24f)
        )
        // Cap visor accent
        drawRoundRect(
            color = character.accentColor,
            topLeft = Offset(cx - w * 0.15f, h * 0.18f),
            size = Size(w * 0.30f, h * 0.055f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Eyes
        drawCircle(color = Color(0xFF0F172A), radius = w * 0.021f, center = Offset(cx - w * 0.05f, h * 0.255f))
        drawCircle(color = Color(0xFF0F172A), radius = w * 0.021f, center = Offset(cx + w * 0.05f, h * 0.255f))
        drawCircle(color = Color.White, radius = w * 0.008f, center = Offset(cx - w * 0.044f, h * 0.249f))
        drawCircle(color = Color.White, radius = w * 0.008f, center = Offset(cx + w * 0.056f, h * 0.249f))
    }
}
