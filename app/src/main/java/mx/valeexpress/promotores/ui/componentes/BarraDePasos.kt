package mx.valeexpress.promotores.ui.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.ui.Espacio

private val GROSOR = 4.dp

/**
 * Barra de pasos de un asistente: un segmento por paso, los recorridos en
 * color. Los segmentos se reparten el ancho con weight, asi que cambiar el
 * numero de pasos no obliga a recalcular nada.
 */
@Composable
fun BarraDePasos(
    actual: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Paso $actual de $total" },
        horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
    ) {
        repeat(total) { indice ->
            val recorrido = indice < actual
            val color by animateColorAsState(
                targetValue = if (recorrido) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                },
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "paso",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(GROSOR)
                    .background(color, RoundedCornerShape(percent = 50)),
            )
        }
    }
}
