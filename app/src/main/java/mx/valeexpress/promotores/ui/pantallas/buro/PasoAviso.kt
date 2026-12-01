package mx.valeexpress.promotores.ui.pantallas.buro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.Casilla
import mx.valeexpress.promotores.ui.componentes.Tarjeta

/**
 * El aviso de privacidad vigente, en bloques.
 *
 * Cada entrada es un encabezado y su parrafo. Vive como dato y no como una
 * cadena larga para que el dia que lo publique el oficial de privacidad se
 * sustituya la lista entera sin tocar el dibujo.
 */
private val AVISO = listOf(
    "QUIEN LOS TRATA" to
        "ValeExpress S.A. de C.V., con domicilio en Culiacan, Sinaloa, es " +
        "responsable del tratamiento de tus datos personales.",
    "QUE DATOS RECABAMOS" to
        "Nombre, CURP, domicilio, telefono y las imagenes de tu credencial para " +
        "votar. Tambien tu historial crediticio, que consultamos solo con tu " +
        "autorizacion expresa.",
    "PARA QUE LOS USAMOS" to
        "Para evaluar tu solicitud como distribuidor, integrar tu expediente y " +
        "darte de alta si resultas aprobado.",
    "TUS DERECHOS" to
        "Puedes acceder, rectificar, cancelar u oponerte al tratamiento " +
        "escribiendo a privacidad@valeexpress.mx. Tambien puedes revocar esta " +
        "autorizacion.",
)

private const val VERSION_DEL_AVISO = 3

/**
 * Primer paso: el aviso completo y su aceptacion.
 *
 * Los botones van al final del texto y no en una barra fija, igual que en el
 * portal: para llegar a Continuar hay que recorrer el aviso entero.
 */
@Composable
fun PasoAviso(
    alVolver: () -> Unit,
    alContinuar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var aceptado by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Espacio.xl)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(Espacio.xl),
    ) {
        Tarjeta {
            Text(
                text = "ValeExpress S.A. de C.V. protege tus datos",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            AVISO.forEach { (encabezado, cuerpo) ->
                Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                    Text(
                        text = encabezado,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = cuerpo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Casilla(
            marcada = aceptado,
            alCambiar = { aceptado = it },
            etiqueta = "He leido y acepto el Aviso de Privacidad (version $VERSION_DEL_AVISO).",
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Espacio.xl),
            horizontalArrangement = Arrangement.spacedBy(Espacio.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = alVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Text(text = "Atras", modifier = Modifier.padding(start = Espacio.s))
            }
            Button(
                onClick = alContinuar,
                enabled = aceptado,
                modifier = Modifier.weight(1f),
            ) {
                Text("Continuar")
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.padding(start = Espacio.s),
                )
            }
        }
    }
}
