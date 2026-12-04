package mx.valeexpress.promotores.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Mide si el perfil sirve: el mismo arranque y la misma jornada SIN perfil
 * (como queda un APK instalado por cable) y CON el perfil.
 *
 * Lo que hay que comparar:
 *  - `timeToInitialDisplayMs` del arranque en frio.
 *  - `frameDurationCpuMs` y `frameOverrunMs` de la jornada: los cuadros que se
 *    pasan de su tiempo son lo que se siente como "se traba".
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class MedicionDeRendimiento {

    @get:Rule
    val regla = MacrobenchmarkRule()

    @Test
    fun arranqueSinPerfil() = arranque(CompilationMode.None())

    @Test
    fun arranqueConPerfil() = arranque(CompilationMode.Partial(BaselineProfileMode.Require))

    @Test
    fun jornadaSinPerfil() = jornada(CompilationMode.None())

    @Test
    fun jornadaConPerfil() = jornada(CompilationMode.Partial(BaselineProfileMode.Require))

    private fun arranque(modo: CompilationMode) = regla.measureRepeated(
        packageName = PAQUETE,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = modo,
        startupMode = StartupMode.COLD,
        iterations = 10,
    ) {
        abrirYEsperarPrimeraPantalla()
    }

    private fun jornada(modo: CompilationMode) = regla.measureRepeated(
        packageName = PAQUETE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = modo,
        startupMode = StartupMode.COLD,
        iterations = 5,
    ) {
        jornadaTipica()
    }
}
