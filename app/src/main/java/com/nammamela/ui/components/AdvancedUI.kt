package com.nammamela.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammamela.data.model.Seat
import com.nammamela.ui.theme.*

// 1. Glassmorphic Surface (Light version)
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            // Semi-transparent light background
            .background(Color.White.copy(alpha = 0.8f))
            // Subtle gradient to simulate glass reflection
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.5f),
                        Color.White.copy(alpha = 0.1f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            // 1dp Slate border for the clean feel
            .border(1.dp, Slate200, shape),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// 2. Animated Theater Seat
@Composable
fun AnimatedTheaterSeat(
    seat: Seat,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Scale animation (pop effect)
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.2f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "SeatScale"
    )
    
    // Color transition animation
    val color by animateColorAsState(
        targetValue = when {
            isSelected -> PrimaryBlue
            seat.isReserved -> Slate200
            else -> Slate500
        },
        label = "SeatColor"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clickable(enabled = !seat.isReserved, onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.EventSeat,
            contentDescription = "Seat ${seat.row}${seat.number}",
            tint = color,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// 3. Shimmer Loading Effect (Light)
@Composable
fun ShimmerEffect(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "Shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerTranslate"
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            Slate100,
            Slate200,
            Slate100
        ),
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )

    Box(
        modifier = modifier.background(brush)
    )
}

// 4. Custom Ticket Shape & Button
val TicketShape = GenericShape { size, _ ->
    val cutoutRadius = 24f
    val w = size.width
    val h = size.height

    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, h / 2 - cutoutRadius)
    // Right cutout
    arcTo(
        rect = Rect(w - cutoutRadius, h / 2 - cutoutRadius, w + cutoutRadius, h / 2 + cutoutRadius),
        startAngleDegrees = 270f,
        sweepAngleDegrees = -180f,
        forceMoveTo = false
    )
    lineTo(w, h)
    lineTo(0f, h)
    lineTo(0f, h / 2 + cutoutRadius)
    // Left cutout
    arcTo(
        rect = Rect(-cutoutRadius, h / 2 - cutoutRadius, cutoutRadius, h / 2 + cutoutRadius),
        startAngleDegrees = 90f,
        sweepAngleDegrees = -180f,
        forceMoveTo = false
    )
    lineTo(0f, 0f)
    close()
}

@Composable
fun TheatricalTicketButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = TicketShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryBlue,
            contentColor = PureWhite
        ),
        modifier = modifier.height(60.dp)
    ) {
        Text(
            text = text.uppercase(),
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}
