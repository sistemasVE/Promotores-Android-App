package mx.valeexpress.promotores.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Tema de la app.
 *
 * Decisiones fijas, explicadas en DESIGN.md:
 *  - Sin color dinámico: el azul de ValeExpress identifica la app frente a las
 *    otras que el promotor trae abiertas, y los colores de estado dejarían de
 *    significar lo mismo en cada teléfono.
 *  - Sin `typography` ni `shapes` propios: los valores por defecto de
 *    MaterialExpressiveTheme ya son la escala M3 Expressive. Pasar copias
 *    idénticas solo añadiría un punto donde desviarse.
 *  - `MotionScheme.expressive()` como esquema de movimiento de toda la app.
 */
@Composable
fun PromotoresTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = if (oscuro) EsquemaOscuro else EsquemaClaro,
        motionScheme = MotionScheme.expressive(),
    ) {
        CompositionLocalProvider(
            LocalEstadoColors provides if (oscuro) EstadoOscuro else EstadoClaro,
            LocalAcentos provides if (oscuro) AcentosOscuro else AcentosClaro,
            LocalVisor provides Visor,
            content = content,
        )
    }
}

/**
 * Colores de los estados del expediente.
 *
 * Viven fuera de [ColorScheme] porque son vocabulario del negocio, no roles de
 * Material: un promotor lee "me toca a mí" o "ya cerró", no "tertiary
 * container". El contenedor neutro y el apagado salen del propio esquema
 * (`secondaryContainer` y `surfaceContainerHighest`), así que no se duplican.
 */
@Immutable
data class EstadoColors(
    /** El expediente espera algo del promotor. */
    val accion: Color,
    val onAccion: Color,
    /** El expediente cerró con resultado favorable. */
    val completo: Color,
    val onCompleto: Color,
)

internal val EstadoClaro = EstadoColors(
    accion = AccionClaro,
    onAccion = OnAccionClaro,
    completo = CompletoClaro,
    onCompleto = OnCompletoClaro,
)

internal val EstadoOscuro = EstadoColors(
    accion = AccionOscuro,
    onAccion = OnAccionOscuro,
    completo = CompletoOscuro,
    onCompleto = OnCompletoOscuro,
)

val LocalEstadoColors = staticCompositionLocalOf { EstadoClaro }

/**
 * Los colores vivos de la marca, sin diluir.
 *
 * Para trazos, iconos y superficies grandes. Debajo de texto pequeño ninguno
 * llega a 4.5:1, así que ahí se usa el contenedor claro del estado.
 */
@Immutable
data class AcentoColors(
    val esmeralda: Color,
    val ambar: Color,
    val terracota: Color,
)

internal val AcentosClaro = AcentoColors(
    esmeralda = EsmeraldaClaro,
    ambar = AmbarClaro,
    terracota = TerracotaClaro,
)

internal val AcentosOscuro = AcentoColors(
    esmeralda = EsmeraldaOscuro,
    ambar = AmbarOscuro,
    terracota = TerracotaOscuro,
)

val LocalAcentos = staticCompositionLocalOf { AcentosClaro }

/**
 * La superficie del visor de camara.
 *
 * No es un rol invertido: es oscura en los dos modos. Con `inverseSurface`
 * el visor salia blanco en modo oscuro, y un encuadre claro ni se parece a
 * lo que vera el promotor cuando la camara este de verdad detras. Por eso
 * toma siempre el par inverso del esquema claro.
 */
@Immutable
data class SuperficieDeVisor(val fondo: Color, val contenido: Color)

internal val Visor = SuperficieDeVisor(
    fondo = InverseSurfaceClaro,
    contenido = InverseOnSurfaceClaro,
)

val LocalVisor = staticCompositionLocalOf { Visor }

internal val EsquemaClaro: ColorScheme = lightColorScheme(
    primary = PrimaryClaro,
    onPrimary = OnPrimaryClaro,
    primaryContainer = PrimaryContainerClaro,
    onPrimaryContainer = OnPrimaryContainerClaro,
    inversePrimary = InversePrimaryClaro,
    secondary = SecondaryClaro,
    onSecondary = OnSecondaryClaro,
    secondaryContainer = SecondaryContainerClaro,
    onSecondaryContainer = OnSecondaryContainerClaro,
    tertiary = TertiaryClaro,
    onTertiary = OnTertiaryClaro,
    tertiaryContainer = TertiaryContainerClaro,
    onTertiaryContainer = OnTertiaryContainerClaro,
    background = BackgroundClaro,
    onBackground = OnBackgroundClaro,
    surface = SurfaceClaro,
    onSurface = OnSurfaceClaro,
    surfaceVariant = SurfaceVariantClaro,
    onSurfaceVariant = OnSurfaceVariantClaro,
    surfaceTint = SurfaceTintClaro,
    inverseSurface = InverseSurfaceClaro,
    inverseOnSurface = InverseOnSurfaceClaro,
    error = ErrorClaro,
    onError = OnErrorClaro,
    errorContainer = ErrorContainerClaro,
    onErrorContainer = OnErrorContainerClaro,
    outline = OutlineClaro,
    outlineVariant = OutlineVariantClaro,
    scrim = ScrimClaro,
    surfaceBright = SurfaceBrightClaro,
    surfaceDim = SurfaceDimClaro,
    surfaceContainer = SurfaceContainerClaro,
    surfaceContainerHigh = SurfaceContainerHighClaro,
    surfaceContainerHighest = SurfaceContainerHighestClaro,
    surfaceContainerLow = SurfaceContainerLowClaro,
    surfaceContainerLowest = SurfaceContainerLowestClaro,
    primaryFixed = PrimaryFixedClaro,
    primaryFixedDim = PrimaryFixedDimClaro,
    onPrimaryFixed = OnPrimaryFixedClaro,
    onPrimaryFixedVariant = OnPrimaryFixedVariantClaro,
    secondaryFixed = SecondaryFixedClaro,
    secondaryFixedDim = SecondaryFixedDimClaro,
    onSecondaryFixed = OnSecondaryFixedClaro,
    onSecondaryFixedVariant = OnSecondaryFixedVariantClaro,
    tertiaryFixed = TertiaryFixedClaro,
    tertiaryFixedDim = TertiaryFixedDimClaro,
    onTertiaryFixed = OnTertiaryFixedClaro,
    onTertiaryFixedVariant = OnTertiaryFixedVariantClaro,
)

internal val EsquemaOscuro: ColorScheme = darkColorScheme(
    primary = PrimaryOscuro,
    onPrimary = OnPrimaryOscuro,
    primaryContainer = PrimaryContainerOscuro,
    onPrimaryContainer = OnPrimaryContainerOscuro,
    inversePrimary = InversePrimaryOscuro,
    secondary = SecondaryOscuro,
    onSecondary = OnSecondaryOscuro,
    secondaryContainer = SecondaryContainerOscuro,
    onSecondaryContainer = OnSecondaryContainerOscuro,
    tertiary = TertiaryOscuro,
    onTertiary = OnTertiaryOscuro,
    tertiaryContainer = TertiaryContainerOscuro,
    onTertiaryContainer = OnTertiaryContainerOscuro,
    background = BackgroundOscuro,
    onBackground = OnBackgroundOscuro,
    surface = SurfaceOscuro,
    onSurface = OnSurfaceOscuro,
    surfaceVariant = SurfaceVariantOscuro,
    onSurfaceVariant = OnSurfaceVariantOscuro,
    surfaceTint = SurfaceTintOscuro,
    inverseSurface = InverseSurfaceOscuro,
    inverseOnSurface = InverseOnSurfaceOscuro,
    error = ErrorOscuro,
    onError = OnErrorOscuro,
    errorContainer = ErrorContainerOscuro,
    onErrorContainer = OnErrorContainerOscuro,
    outline = OutlineOscuro,
    outlineVariant = OutlineVariantOscuro,
    scrim = ScrimOscuro,
    surfaceBright = SurfaceBrightOscuro,
    surfaceDim = SurfaceDimOscuro,
    surfaceContainer = SurfaceContainerOscuro,
    surfaceContainerHigh = SurfaceContainerHighOscuro,
    surfaceContainerHighest = SurfaceContainerHighestOscuro,
    surfaceContainerLow = SurfaceContainerLowOscuro,
    surfaceContainerLowest = SurfaceContainerLowestOscuro,
    primaryFixed = PrimaryFixedOscuro,
    primaryFixedDim = PrimaryFixedDimOscuro,
    onPrimaryFixed = OnPrimaryFixedOscuro,
    onPrimaryFixedVariant = OnPrimaryFixedVariantOscuro,
    secondaryFixed = SecondaryFixedOscuro,
    secondaryFixedDim = SecondaryFixedDimOscuro,
    onSecondaryFixed = OnSecondaryFixedOscuro,
    onSecondaryFixedVariant = OnSecondaryFixedVariantOscuro,
    tertiaryFixed = TertiaryFixedOscuro,
    tertiaryFixedDim = TertiaryFixedDimOscuro,
    onTertiaryFixed = OnTertiaryFixedOscuro,
    onTertiaryFixedVariant = OnTertiaryFixedVariantOscuro,
)
