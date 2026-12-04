package com.example.rubricapp.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.rubricapp.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinalizar: () -> Unit) {
    val escalaLogo = remember { Animatable(0.5f) }
    val alfaLogo = remember { Animatable(0f) }
    val progresoAro = remember { Animatable(0f) }
    val alfaTexto = remember { Animatable(0f) }
    val desplazamientoTexto = remember { Animatable(60f) }   // en píxeles
    val escalaLinea = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { alfaLogo.animateTo(1f, tween(500)) }
        launch {
            escalaLogo.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch { progresoAro.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }

        delay(600)

        launch { alfaTexto.animateTo(1f, tween(500)) }
        launch { desplazamientoTexto.animateTo(0f, tween(500, easing = FastOutSlowInEasing)) }

        delay(400)

        escalaLinea.animateTo(1f, tween(400))

        delay(600)
        onFinalizar()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(VerdeInstitucional, VerdeOscuro))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Box(
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer {
                        scaleX = escalaLogo.value
                        scaleY = escalaLogo.value
                        alpha = alfaLogo.value
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val grosor = 4.dp.toPx()
                    drawArc(
                        color = Dorado,
                        startAngle = -90f,
                        sweepAngle = 360f * progresoAro.value,
                        useCenter = false,
                        topLeft = Offset(grosor / 2, grosor / 2),
                        size = Size(size.width - grosor, size.height - grosor),
                        style = Stroke(width = grosor, cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(128.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "Logo institucional",
                        modifier = Modifier.size(96.dp)
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = alfaTexto.value
                    translationY = desplazamientoTexto.value
                }
            ) {
                Text(
                    text = "RubricApp",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Sistema de evaluación académica",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(3.dp)
                    .graphicsLayer { scaleX = escalaLinea.value }
                    .background(Dorado, RoundedCornerShape(2.dp))
            )
        }
    }
}
