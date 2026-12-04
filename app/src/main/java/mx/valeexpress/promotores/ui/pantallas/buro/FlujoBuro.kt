package mx.valeexpress.promotores.ui.pantallas.buro

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.net.Uri
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import java.io.File
import mx.valeexpress.promotores.datos.Buro
import mx.valeexpress.promotores.datos.EstadoBuro
import mx.valeexpress.promotores.datos.FaseDeEspera
import mx.valeexpress.promotores.datos.PasoBuro
import mx.valeexpress.promotores.datos.Prospecto
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.BarraDePasos

/** Lo que tarda cada fase de la espera simulada. */
private const val MS_POR_FASE = 900L

/** NIP de ejemplo mientras no hay backend que lo mande por mensaje. */
private const val NIP_DE_EJEMPLO = "481902"

/**
 * El flujo completo de consulta de buro.
 *
 * Un solo sitio decide en que paso esta y que viene despues. Cada pantalla
 * solo sabe dibujar lo suyo y avisar de que el usuario toco algo: asi el
 * orden legal de los pasos se lee de un vistazo aqui, en vez de estar
 * repartido en ocho archivos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlujoBuro(
    prospecto: Prospecto,
    alSalir: () -> Unit,
    alTerminar: (Buro) -> Unit,
    modifier: Modifier = Modifier,
) {
    var estado by remember { mutableStateOf<EstadoBuro>(EstadoBuro.Capturando(PasoBuro.AVISO)) }
    var foto by remember { mutableStateOf<Uri?>(null) }
    var fase by remember { mutableStateOf(FaseDeEspera.ENVIANDO) }
    var viendoTerminos by remember { mutableStateOf(false) }

    // SIMULACION, TODAVIA SIN CONECTAR AL BACKEND (fase 1 de la conexion):
    // la INE no se sube, el NIP no se manda y el dictamen de abajo es fijo.
    // La espera avanza sola. Cuando se conecte, lo que cambia es de donde sale
    // el resultado, no la forma de esta pantalla.
    LaunchedEffect(estado) {
        if (estado !is EstadoBuro.Consultando) return@LaunchedEffect
        FaseDeEspera.entries.forEach { siguiente ->
            fase = siguiente
            delay(MS_POR_FASE)
        }
        estado = EstadoBuro.Termino(
            Buro.Aprobado(folio = "VE-2026-0418", fecha = "1 de diciembre de 2026"),
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        val capturando = estado as? EstadoBuro.Capturando
        if (capturando != null || estado is EstadoBuro.Autorizando) {
            TopAppBar(
                title = { Text(capturando?.paso?.titulo ?: "Autorizacion") },
                navigationIcon = {
                    IconButton(onClick = alSalir) {
                        Icon(Icons.Filled.Close, contentDescription = "Salir del flujo")
                    }
                },
            )
        }
        capturando?.let {
            BarraDePasos(
                actual = it.paso.numero,
                total = PasoBuro.total,
                modifier = Modifier.padding(horizontal = Espacio.l, vertical = Espacio.s),
            )
        }

        when (val actual = estado) {
            is EstadoBuro.Capturando -> when (actual.paso) {
                PasoBuro.AVISO -> PasoAviso(
                    alVolver = alSalir,
                    alContinuar = { estado = EstadoBuro.Capturando(PasoBuro.INE_FRENTE) },
                )

                PasoBuro.INE_FRENTE, PasoBuro.INE_REVERSO -> PasoCaptura(
                    cara = actual.paso,
                    foto = foto,
                    alTomarFoto = { foto = it },
                    alRepetir = {
                        // La foto descartada no se queda en la cache: cada
                        // intento eran megas que nadie iba a usar.
                        foto?.path?.let { File(it).delete() }
                        foto = null
                    },
                    alConfirmar = {
                        foto = null
                        estado = EstadoBuro.Capturando(
                            if (actual.paso == PasoBuro.INE_FRENTE) PasoBuro.INE_REVERSO else PasoBuro.DATOS,
                        )
                    },
                )

                PasoBuro.DATOS -> PasoDatos(
                    prospecto = prospecto,
                    alVerTerminos = { viendoTerminos = true },
                    alEnviarNip = {
                        estado = EstadoBuro.Autorizando(prospecto.telefono, NIP_DE_EJEMPLO.take(3))
                    },
                )
            }

            is EstadoBuro.Autorizando -> PasoNip(
                telefono = actual.telefono,
                digitos = actual.digitos,
                segundosParaReenviar = 45,
                alCambiarNumero = { estado = EstadoBuro.Capturando(PasoBuro.DATOS) },
                alConfirmar = { estado = EstadoBuro.Consultando },
            )

            is EstadoBuro.Consultando -> PasoEspera(fase = fase)

            is EstadoBuro.Termino -> PasoResultado(
                resultado = actual.resultado,
                nombre = prospecto.nombres.substringBefore(' '),
                alAgendarVisita = { alTerminar(actual.resultado) },
                alVolverAlPerfil = { alTerminar(actual.resultado) },
            )
        }
    }

    // Los terminos tapan la pantalla entera: lo que el prospecto acepta no
    // puede quedar detras de un formulario a medio llenar.
    if (viendoTerminos) {
        TerminosYCondiciones(alCerrar = { viendoTerminos = false })
    }
}
