package com.puntoventa.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.border
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.ui.theme.CyberSurfaceCard
import com.puntoventa.ui.theme.neonGlowAnimation

@Composable
fun NeonCategoryButton(
    title: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLarge: Boolean = false,
    glowColor: Color = gradientColors.first()
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )
    val glowAlpha = neonGlowAnimation()

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(if (isLarge) 24.dp else 16.dp))
            .background(CyberSurfaceCard)
            .border(2.dp, glowColor, RoundedCornerShape(if (isLarge) 24.dp else 16.dp))
            .shadow(
                elevation = if (isPressed) 4.dp else (8.dp * glowAlpha),
                shape = RoundedCornerShape(if (isLarge) 24.dp else 16.dp),
                ambientColor = glowColor.copy(alpha = 0.3f * glowAlpha),
                spotColor = glowColor.copy(alpha = 0.5f * glowAlpha)
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(if (isLarge) 24.dp else 16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = glowColor,
                modifier = Modifier.size(if (isLarge) 48.dp else 32.dp)
            )
            Spacer(Modifier.height(if (isLarge) 12.dp else 8.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = if (isLarge) 20.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
