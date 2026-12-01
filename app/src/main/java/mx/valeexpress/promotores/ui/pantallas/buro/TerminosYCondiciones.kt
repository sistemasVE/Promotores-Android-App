package mx.valeexpress.promotores.ui.pantallas.buro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import mx.valeexpress.promotores.ui.Espacio

/**
 * Una clausula de los terminos: su numero, su titulo y su texto.
 *
 * El contenido vive como dato porque es juridico: cuando legal publique una
 * version nueva se sustituye la lista entera y el dibujo no se toca.
 */
private data class Clausula(val numero: Int, val titulo: String, val texto: String)

private const val RAZON_SOCIAL = "ValeExpress S.A. de C.V."

private val CLAUSULAS = listOf(
    Clausula(
        1,
        "Objeto",
        "Los presentes Terminos y Condiciones regulan el proceso mediante el cual el " +
            "Prospecto solicita a $RAZON_SOCIAL (el Otorgante) la evaluacion de su " +
            "solicitud como distribuidor, incluyendo la consulta de su historial " +
            "crediticio ante las Sociedades de Informacion Crediticia (SIC).",
    ),
    Clausula(
        2,
        "Identificacion del Prospecto",
        "Para la prestacion del servicio, el Prospecto proporciona sus datos generales " +
            "(nombre completo, CURP, fecha de nacimiento, domicilio y datos de contacto) " +
            "y exhibe su credencial para votar (INE), cuyas imagenes se conservan en su " +
            "expediente digital como evidencia de identidad.",
    ),
    Clausula(
        3,
        "Clausula de medios electronicos",
        "Las partes acuerdan que el Prospecto podra expresar su consentimiento respecto " +
            "a los presentes Terminos y Condiciones, asi como tener acceso a los " +
            "servicios ofrecidos por $RAZON_SOCIAL, mediante medios electronicos tales " +
            "como NIP (codigo de un solo uso enviado al telefono movil proporcionado por " +
            "el Prospecto). El NIP utilizado en sustitucion de la firma autografa " +
            "producira los mismos efectos que las leyes otorgan a los documentos firmados " +
            "de manera autografa y, en consecuencia, tendra el mismo valor probatorio.",
    ),
    Clausula(
        4,
        "Consulta ante las SIC",
        "La consulta del historial crediticio del Prospecto se realizara unicamente " +
            "despues de que este manifieste su autorizacion expresa mediante el NIP, en " +
            "terminos del articulo 28 de la Ley para Regular las Sociedades de " +
            "Informacion Crediticia. La evidencia de cada autorizacion se conserva de " +
            "forma integra mediante constancia de conservacion NOM-151.",
    ),
    Clausula(
        5,
        "Datos personales",
        "Los datos personales del Prospecto seran tratados conforme al Aviso de " +
            "Privacidad del Otorgante, disponible a solicitud del Prospecto y en los " +
            "medios oficiales del Otorgante.",
    ),
)

/**
 * Los terminos y condiciones de la consulta a buro.
 *
 * Se abre desde la leyenda del paso de datos y tapa la pantalla entera: lo
 * que el prospecto acepta no puede quedar detras de un formulario a medio
 * llenar. Las referencias legales (articulo 28 de la LRSIC y la constancia
 * NOM-151) son las del contrato real y no se tocan al traducir el tono.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminosYCondiciones(
    alCerrar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Terminos y Condiciones") },
                navigationIcon = {
                    IconButton(onClick = alCerrar) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                    }
                },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Espacio.l),
                verticalArrangement = Arrangement.spacedBy(Espacio.l),
            ) {
                CLAUSULAS.forEach { clausula ->
                    Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                        Text(
                            text = "${clausula.numero}. ${clausula.titulo}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = clausula.texto,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Button(
                onClick = alCerrar,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Espacio.l, vertical = Espacio.m),
            ) {
                Text("Cerrar")
            }
        }
    }
}
