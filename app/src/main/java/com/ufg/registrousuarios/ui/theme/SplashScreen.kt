package com.ufg.registrousuarios.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }

    // Animaciones
    val scaleAnimation by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.3f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "scale"
    )

    val rotationAnimation by animateFloatAsState(
        targetValue = if (startAnimation) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val alphaAnimation by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 800,
            delayMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(3000) // 3 segundos de splash
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        DarkTheme.Background,
                        Color(0xFF0A0E13),
                        Color(0xFF050709)
                    ),
                    center = Offset.Infinite
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo principal con animación
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scaleAnimation),
                contentAlignment = Alignment.Center
            ) {
                // Círculo exterior rotativo
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(rotationAnimation)
                ) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.minDimension / 2 - 10.dp.toPx()

                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                DarkTheme.Primary,
                                DarkTheme.Secondary,
                                DarkTheme.Primary.copy(alpha = 0.3f),
                                DarkTheme.Primary
                            )
                        ),
                        center = center,
                        radius = radius,
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                // Círculo interior
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    DarkTheme.Primary.copy(alpha = 0.2f),
                                    DarkTheme.Surface
                                )
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = DarkTheme.Primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Título con animación de aparición
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Registro de Usuarios",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTheme.OnBackground.copy(alpha = alphaAnimation),
                        letterSpacing = 3.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "AH101024",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkTheme.Primary.copy(alpha = alphaAnimation),
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(60.dp))

            // Indicador de carga moderno
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(alphaAnimation),
                    color = DarkTheme.Primary,
                    strokeWidth = 3.dp,
                    trackColor = DarkTheme.Primary.copy(alpha = 0.2f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Cargando...",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkTheme.OnSurfaceVariant.copy(alpha = alphaAnimation),
                textAlign = TextAlign.Center
            )
        }
    }
}