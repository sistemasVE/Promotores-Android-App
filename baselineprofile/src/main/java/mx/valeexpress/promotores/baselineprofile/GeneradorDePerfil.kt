package mx.valeexpress.promotores.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Genera el perfil base de la app y su perfil de arranque.
 *
 * `includeInStartupProfile`: R8 acomoda al principio del dex lo que se ejecuta
 * al abrir, y eso acelera la primera apertura.
 *
 * Se corre con `./gradlew :app:generateReleaseBaselineProfile`.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class GeneradorDePerfil {

    @get:Rule
    val regla = BaselineProfileRule()

    @Test
    fun generar() = regla.collect(
        packageName = PAQUETE,
        includeInStartupProfile = true,
    ) {
        jornadaTipica()
    }
}
