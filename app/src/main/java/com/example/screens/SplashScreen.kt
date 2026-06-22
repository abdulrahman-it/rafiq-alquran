package com.example.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.QuranAccent
import com.example.ui.theme.QuranDarkBackground
import com.example.ui.theme.QuranPrimary
import com.example.ui.theme.QuranSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToHome: () -> Unit) {
    var startAnim by remember { mutableStateOf(false) }

    val scaleValue by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "LogoScale"
    )

    val alphaValue by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "TextAlpha"
    )

    LaunchedEffect(Unit) {
        startAnim = true
        delay(2500)
        onNavigateToHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        QuranDarkBackground,
                        Color(0xFF064E3B), // Extra deep green
                        QuranDarkBackground
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Beautiful Islamic Logo drawn live on Canvas!
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .scale(scaleValue),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val halfWidth = size.width / 2
                    val halfHeight = size.height / 2

                    // 1. Draw Golden Crescent Moon
                    val moonPath = Path().apply {
                        addArc(
                            oval = androidx.compose.ui.geometry.Rect(
                                left = halfWidth - 70.dp.toPx(),
                                top = halfHeight - 75.dp.toPx(),
                                right = halfWidth + 50.dp.toPx(),
                                bottom = halfHeight + 45.dp.toPx()
                            ),
                            startAngleDegrees = -90f,
                            sweepAngleDegrees = 200f
                        )
                        // Inner carve out for crescent
                        quadraticTo(
                            x1 = halfWidth - 20.dp.toPx(),
                            y1 = halfHeight - 10.dp.toPx(),
                            x2 = halfWidth - 40.dp.toPx(),
                            y2 = halfHeight - 75.dp.toPx()
                        )
                    }
                    drawPath(
                        path = moonPath,
                        color = QuranAccent
                    )

                    // 2. Draw Open Holy Book (Quran)
                    val bookPath = Path().apply {
                        // Left Page
                        moveTo(halfWidth - 10.dp.toPx(), halfHeight + 10.dp.toPx())
                        cubicTo(
                            x1 = halfWidth - 30.dp.toPx(), y1 = halfHeight - 15.dp.toPx(),
                            x2 = halfWidth - 60.dp.toPx(), y2 = halfHeight - 15.dp.toPx(),
                            x3 = halfWidth - 75.dp.toPx(), y3 = halfHeight + 5.dp.toPx()
                        )
                        lineTo(halfWidth - 75.dp.toPx(), halfHeight + 35.dp.toPx())
                        cubicTo(
                            x1 = halfWidth - 60.dp.toPx(), y1 = halfHeight + 15.dp.toPx(),
                            x2 = halfWidth - 30.dp.toPx(), y2 = halfHeight + 15.dp.toPx(),
                            x3 = halfWidth - 10.dp.toPx(), y3 = halfHeight + 40.dp.toPx()
                        )
                        close()

                        // Right Page
                        moveTo(halfWidth + 10.dp.toPx(), halfHeight + 10.dp.toPx())
                        cubicTo(
                            x1 = halfWidth + 30.dp.toPx(), y1 = halfHeight - 15.dp.toPx(),
                            x2 = halfWidth + 60.dp.toPx(), y2 = halfHeight - 15.dp.toPx(),
                            x3 = halfWidth + 75.dp.toPx(), y3 = halfHeight + 5.dp.toPx()
                        )
                        lineTo(halfWidth + 75.dp.toPx(), halfHeight + 35.dp.toPx())
                        cubicTo(
                            x1 = halfWidth + 60.dp.toPx(), y1 = halfHeight + 15.dp.toPx(),
                            x2 = halfWidth + 30.dp.toPx(), y2 = halfHeight + 15.dp.toPx(),
                            x3 = halfWidth + 10.dp.toPx(), y3 = halfHeight + 40.dp.toPx()
                        )
                        close()
                    }

                    // Fill pages with white overlay
                    drawPath(
                        path = bookPath,
                        color = Color.White
                    )

                    // Draw green spine and borders for Quran
                    drawPath(
                        path = bookPath,
                        color = QuranSecondary,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Center golden bookmark/ribbon
                    val ribbonPath = Path().apply {
                        moveTo(halfWidth - 3.dp.toPx(), halfHeight + 20.dp.toPx())
                        lineTo(halfWidth + 3.dp.toPx(), halfHeight + 20.dp.toPx())
                        lineTo(halfWidth + 3.dp.toPx(), halfHeight + 65.dp.toPx())
                        lineTo(halfWidth, halfHeight + 55.dp.toPx())
                        lineTo(halfWidth - 3.dp.toPx(), halfHeight + 65.dp.toPx())
                        close()
                    }
                    drawPath(
                        path = ribbonPath,
                        color = QuranAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Application Name in Premium Arabic Styling
            Text(
                text = "رَفِيقُ القُرْآن",
                fontSize = 38.sp,
                color = QuranAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.scale(alphaValue)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Subtitle
            Text(
                text = "نورٌ يرافقك في يومك",
                fontSize = 18.sp,
                color = QuranSecondary,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier.scale(alphaValue)
            )
        }
    }
}
