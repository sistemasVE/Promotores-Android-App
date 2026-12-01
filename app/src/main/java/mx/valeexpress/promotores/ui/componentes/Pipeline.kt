package mx.valeexpress.promotores.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.PasoEmbudo
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.theme.LocalAcentos

private val LADO_CIRCULO = 28.dp
private val GROSOR_CONECTOR = 2.dp

/**
 * El avance a distribuidor en horizontal.
 *
 * Cada paso es una columna del mismo ancho, asi que los circulos quedan
 * equidistantes y los conectores se estiran solos: anadir o quitar un paso
 * del embudo no obliga a recalcular ninguna posicion.
 */
@Composable
fun Pipeline(
    actual: PasoEmbudo,
    modifier: Modifier = Modifier,
) {
    val pasos = PasoEmbudo.entries
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Paso ${actual.numero} de ${PasoEmbudo.total}, ${actual.etiqueta}"
            },
    ) {
        pasos.forEach { paso ->
            PasoDelPipeline(
                paso = paso,
                actual = actual,
                esPrimero = paso == pasos.first(),
                esUltimo = paso == pasos.last(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PasoDelPipeline(
    paso: PasoEmbudo,
    actual: PasoEmbudo,
    esPrimero: Boolean,
    esUltimo: Boolean,
    modifier: Modifier = Modifier,
) {
    val acentos = LocalAcentos.current
    val esquema = MaterialTheme.colorScheme
    val cumplido = paso.numero < actual.numero
    val esActual = paso == actual

    // Un conector se pinta recorrido cuando el tramo ya se anduvo. El de la
    // izquierda del paso actual tambien: para estar aqui hubo que pasar.
    val colorIzquierdo = if (paso.numero <= actual.numero) acentos.esmeralda else esquema.outlineVariant
    val colorDerecho = if (cumplido) acentos.esmeralda else esquema.outlineVariant

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Espacio.s),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Conector(if (esPrimero) Color.Transparent else colorIzquierdo, Modifier.weight(1f))
            Marca(paso = paso, cumplido = cumplido, esActual = esActual)
            Conector(if (esUltimo) Color.Transparent else colorDerecho, Modifier.weight(1f))
        }
        Text(
            text = paso.etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = if (cumplido || esActual) esquema.onSurface else esquema.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Conector(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(GROSOR_CONECTOR)
            .background(color),
    )
}

@Composable
private fun Marca(paso: PasoEmbudo, cumplido: Boolean, esActual: Boolean) {
    val acentos = LocalAcentos.current
    val esquema = MaterialTheme.colorScheme
    val fondo = when {
        cumplido -> acentos.esmeralda
        esActual -> esquema.primary
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .size(LADO_CIRCULO)
            .background(fondo, CircleShape)
            .then(
                if (cumplido || esActual) Modifier
                else Modifier.border(2.dp, esquema.outlineVariant, CircleShape),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (cumplido) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = esquema.surface,
                modifier = Modifier.size(16.dp),
            )
        } else {
            Text(
                text = paso.numero.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = if (esActual) esquema.onPrimary else esquema.onSurfaceVariant,
            )
        }
    }
}
