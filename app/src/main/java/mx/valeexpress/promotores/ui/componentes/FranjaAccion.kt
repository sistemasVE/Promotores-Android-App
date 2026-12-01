package mx.valeexpress.promotores.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.theme.LocalEstadoColors

/**
 * La franja que dice que falta y ofrece hacerlo.
 *
 * El ambar significa "te toca a ti". Lleva la accion dentro porque el aviso
 * sin salida obliga a buscar donde se hace lo que acaba de pedir.
 */
@Composable
fun FranjaAccion(
    mensaje: String,
    accion: String,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val estado = LocalEstadoColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(estado.accion)
            .clickable(onClick = alPulsar)
            .padding(horizontal = Espacio.m, vertical = Espacio.s),
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = estado.onAccion,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = estado.onAccion,
            modifier = Modifier.weight(1f),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = estado.onAccion,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = accion,
                style = MaterialTheme.typography.labelLarge,
                color = estado.onAccion,
            )
        }
    }
}
