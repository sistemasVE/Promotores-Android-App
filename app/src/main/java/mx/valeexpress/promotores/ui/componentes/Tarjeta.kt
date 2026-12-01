package mx.valeexpress.promotores.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import mx.valeexpress.promotores.ui.Espacio

/**
 * Bloque de contenido del perfil y de las listas.
 *
 * Una sola definicion para todas: en Figma las tarjetas comparten relleno,
 * radio y ritmo interno, y aqui tambien. Nunca una tarjeta dentro de otra.
 */
@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    titulo: String? = null,
    alDerecha: @Composable (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(Espacio.l),
            verticalArrangement = Arrangement.spacedBy(Espacio.l),
        ) {
            if (titulo != null || alDerecha != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = titulo.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    alDerecha?.invoke()
                }
            }
            contenido()
        }
    }
}

/** Par etiqueta y dato, como se leen los campos de la ficha. */
@Composable
fun CampoDeFicha(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Espacio.xs),
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Fila de dos campos del mismo ancho. */
@Composable
fun ParDeCampos(
    izquierda: Pair<String, String>,
    derecha: Pair<String, String>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Espacio.m),
    ) {
        CampoDeFicha(izquierda.first, izquierda.second, Modifier.weight(1f))
        CampoDeFicha(derecha.first, derecha.second, Modifier.weight(1f))
    }
}

/** Relleno estandar de una lista con la pildora flotando encima. */
fun contenidoDeLista(extraInferior: androidx.compose.ui.unit.Dp = Espacio.xxlPlus) = PaddingValues(
    start = Espacio.l,
    end = Espacio.l,
    top = Espacio.s,
    bottom = extraInferior,
)
