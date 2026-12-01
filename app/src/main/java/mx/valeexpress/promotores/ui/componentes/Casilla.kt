package mx.valeexpress.promotores.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.style.TextDecoration
import mx.valeexpress.promotores.ui.Espacio

/**
 * Casilla con su leyenda al lado.
 *
 * Toda la fila es el area tactil, no solo el cuadro de 20dp: el prospecto
 * marca esto de pie en la puerta de su negocio, con el telefono en una mano.
 * Por eso el `toggleable` va en la fila y el `Checkbox` no lleva su propio
 * `onCheckedChange`: dos areas tactiles encima la una de la otra darian dos
 * nodos de accesibilidad para la misma decision.
 */
@Composable
fun Casilla(
    marcada: Boolean,
    alCambiar: (Boolean) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = marcada,
                onValueChange = alCambiar,
                role = Role.Checkbox,
            )
            .padding(vertical = Espacio.xs),
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        verticalAlignment = Alignment.Top,
    ) {
        Checkbox(checked = marcada, onCheckedChange = null)
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Casilla cuya leyenda lleva dentro un enlace a un documento.
 *
 * El enlace no puede ser otro `clickable` encima de la fila: marcar la
 * casilla y abrir el documento son dos decisiones distintas, y acertarle a
 * la equivocada hace que el prospecto acepte algo sin leerlo. Por eso el
 * enlace vive dentro del texto con `withLink`, que el sistema trata como un
 * nodo aparte y los lectores de pantalla anuncian como enlace.
 */
@Composable
fun CasillaConEnlace(
    marcada: Boolean,
    alCambiar: (Boolean) -> Unit,
    antesDelEnlace: String,
    textoDelEnlace: String,
    despuesDelEnlace: String,
    alAbrirEnlace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val esquema = MaterialTheme.colorScheme
    val leyenda = buildAnnotatedString {
        append(antesDelEnlace)
        withLink(
            LinkAnnotation.Clickable(
                tag = textoDelEnlace,
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = esquema.primary,
                        textDecoration = TextDecoration.Underline,
                    ),
                ),
            ) { alAbrirEnlace() },
        ) {
            append(textoDelEnlace)
        }
        append(despuesDelEnlace)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Espacio.xs),
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        verticalAlignment = Alignment.Top,
    ) {
        Checkbox(checked = marcada, onCheckedChange = alCambiar)
        Text(
            text = leyenda,
            style = MaterialTheme.typography.bodySmall,
            color = esquema.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}
