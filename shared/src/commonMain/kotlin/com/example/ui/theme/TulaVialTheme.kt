package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Tema visual de TulaVial.
 * Índigo como color de marca, ámbar "línea de carretera" como acento
 * y una paleta fija por estatus (rojo, naranja, azul, verde) que coincide con los pines del mapa.
 *
 * Uso: envolver el contenido raíz de la app (App()) en TulaVialTheme { ... }.
 */

// ---------- Esquemas de color ----------

private val EsquemaClaro = lightColorScheme(
    primary = Color(0xFF4338CA),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFFB45309),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = Color(0xFF0F766E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF042F2E),
    background = Color(0xFFF5F6FB),
    onBackground = Color(0xFF151826),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF151826),
    surfaceVariant = Color(0xFFEEF0F7),
    onSurfaceVariant = Color(0xFF4A4F63),
    outline = Color(0xFFB8BCCC),
    outlineVariant = Color(0xFFE1E4EE),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = Color(0xFF5F1212)
)

private val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFFA5B4FC),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF3730A3),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFFCD34D),
    onSecondary = Color(0xFF3B2600),
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF115E59),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0F111A),
    onBackground = Color(0xFFE6E8F2),
    surface = Color(0xFF181B27),
    onSurface = Color(0xFFE6E8F2),
    surfaceVariant = Color(0xFF242838),
    onSurfaceVariant = Color(0xFFB4B9CC),
    outline = Color(0xFF5A6075),
    outlineVariant = Color(0xFF2F3345),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF5F1212),
    errorContainer = Color(0xFF5F1212),
    onErrorContainer = Color(0xFFFDECEA)
)

// ---------- Tipografía y formas ----------

private val base = Typography()

private val TipografiaTulaVial = Typography(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

private val FormasTulaVial = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// ---------- Colores por estatus ----------

@Immutable
data class ColorEstatus(
    /** Color fuerte: punto, pin del mapa, borde. */
    val principal: Color,
    /** Fondo suave del chip. */
    val fondo: Color,
    /** Texto sobre el fondo suave. */
    val texto: Color
)

@Immutable
class PaletaEstatus(private val colores: Map<String, ColorEstatus>, private val neutro: ColorEstatus) {
    operator fun get(estatus: String): ColorEstatus = colores[estatus] ?: neutro
}

private val PaletaEstatusClara = PaletaEstatus(
    mapOf(
        "PENDIENTE" to ColorEstatus(Color(0xFFD32F2F), Color(0xFFFDECEA), Color(0xFFB71C1C)),
        "EN_REVISION" to ColorEstatus(Color(0xFFF57C00), Color(0xFFFFF3E0), Color(0xFFB45309)),
        "EN_REPARACION" to ColorEstatus(Color(0xFF1976D2), Color(0xFFE3F2FD), Color(0xFF0D47A1)),
        "RESUELTO" to ColorEstatus(Color(0xFF2E7D32), Color(0xFFE8F5E9), Color(0xFF1B5E20))
    ),
    neutro = ColorEstatus(Color(0xFF607D8B), Color(0xFFECEFF1), Color(0xFF37474F))
)

private val PaletaEstatusOscura = PaletaEstatus(
    mapOf(
        "PENDIENTE" to ColorEstatus(Color(0xFFEF5350), Color(0x33EF5350), Color(0xFFFFCDD2)),
        "EN_REVISION" to ColorEstatus(Color(0xFFFFA726), Color(0x33FFA726), Color(0xFFFFE0B2)),
        "EN_REPARACION" to ColorEstatus(Color(0xFF42A5F5), Color(0x3342A5F5), Color(0xFFBBDEFB)),
        "RESUELTO" to ColorEstatus(Color(0xFF66BB6A), Color(0x3366BB6A), Color(0xFFC8E6C9))
    ),
    neutro = ColorEstatus(Color(0xFF90A4AE), Color(0x3390A4AE), Color(0xFFCFD8DC))
)

private val LocalPaletaEstatus = staticCompositionLocalOf { PaletaEstatusClara }

/** Colores del estatus ("PENDIENTE", "EN_REVISION", ...) según el tema activo. */
@Composable
@ReadOnlyComposable
fun colorEstatus(estatus: String): ColorEstatus = LocalPaletaEstatus.current[estatus]

/** Orden en que se muestran los estatus en leyendas y filtros. */
val OrdenEstatus = listOf("PENDIENTE", "EN_REVISION", "EN_REPARACION", "RESUELTO")

// ---------- Degradado de marca ----------

/** Degradado índigo (claro → oscuro) para cabeceras y la tarjeta destacada. Texto encima: blanco. */
val DegradadoMarca: Brush = Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF3730A3)))

// ---------- Tema ----------

@Composable
fun TulaVialTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalPaletaEstatus provides if (oscuro) PaletaEstatusOscura else PaletaEstatusClara
    ) {
        MaterialTheme(
            colorScheme = if (oscuro) EsquemaOscuro else EsquemaClaro,
            typography = TipografiaTulaVial,
            shapes = FormasTulaVial,
            content = content
        )
    }
}
