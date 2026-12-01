package mx.valeexpress.promotores.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import mx.valeexpress.promotores.datos.Seguimiento
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.theme.LocalEstadoColors

@Immutable
private data class ParDeColor(val fondo: Color, val texto: Color)

/**
 * Chip de estado.
 *
 * El color sale de [Seguimiento] y no de la etapa: lo que el promotor tiene
 * que distinguir de un vistazo es si la pelota es suya, no en que casilla del
 * embudo esta el expediente. La etapa va en el texto.
 */
@Composable
fun ChipEstado(
    etiqueta: String,
    seguimiento: Seguimiento,
    modifier: Modifier = Modifier,
) {
    val estado = LocalEstadoColors.current
    val esquema = MaterialTheme.colorScheme
    val color = when (seguimiento) {
        Seguimiento.ME_TOCA -> ParDeColor(estado.accion, estado.onAccion)
        Seguimiento.ESPERA_A_OTRO -> ParDeColor(esquema.secondaryContainer, esquema.onSecondaryContainer)
        Seguimiento.CERRADO -> ParDeColor(estado.completo, estado.onCompleto)
        Seguimiento.SIN_AVANCE -> ParDeColor(esquema.surfaceContainerHighest, esquema.onSurfaceVariant)
    }

    Text(
        text = etiqueta,
        style = MaterialTheme.typography.labelMedium,
        color = color.texto,
        modifier = modifier
            .background(color.fondo, RoundedCornerShape(percent = 50))
            .padding(PaddingValues(horizontal = Espacio.m, vertical = Espacio.xs)),
    )
}
