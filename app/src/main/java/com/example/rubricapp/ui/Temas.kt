package com.example.rubricapp.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val VerdeInstitucional = Color(0xFF1F4D2B)
val VerdeOscuro = Color(0xFF123220)
val VerdeClaro = Color(0xFFE3EEE5)
val Dorado = Color(0xFFC9A227)
val FondoApp = Color(0xFFF5F7F4)
val TextoPrincipal = Color(0xFF1A1D1B)
val TextoSecundario = Color(0xFF5B635D)
val NotaAprobada = Color(0xFF2E7D32)
val NotaReprobada = Color(0xFFB3261E)

private val EsquemaInstitucional = lightColorScheme(
    primary = VerdeInstitucional,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = VerdeOscuro,
    secondary = Dorado,
    onSecondary = TextoPrincipal,
    background = FondoApp,
    onBackground = TextoPrincipal,
    surface = Color.White,
    onSurface = TextoPrincipal,
    surfaceVariant = VerdeClaro,
    onSurfaceVariant = TextoSecundario,
    error = NotaReprobada,
    onError = Color.White,
    outline = Color(0xFFC4CBC6)
)

private val TipografiaApp = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
    )
)

private val FormasApp = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun RubricAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaInstitucional,
        typography = TipografiaApp,
        shapes = FormasApp,
        content = content
    )
}
