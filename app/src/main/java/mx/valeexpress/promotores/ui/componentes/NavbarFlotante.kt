package mx.valeexpress.promotores.ui.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.navegacion.Destino

/**
 * Pildora flotante de navegacion.
 *
 * Solo el destino activo lleva etiqueta. Los otros tres son icono: el
 * promotor ya sabe donde esta, y la pildora ocupa menos ancho que una barra
 * completa sobre una lista que sigue debajo.
 */
@Composable
fun NavbarFlotante(
    activo: Destino,
    alElegir: (Destino) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.padding(PaddingValues(horizontal = Espacio.s, vertical = Espacio.s)),
            horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Destino.entries.forEach { destino ->
                BotonDeDestino(
                    destino = destino,
                    activo = destino == activo,
                    alElegir = { alElegir(destino) },
                )
            }
        }
    }
}

@Composable
private fun BotonDeDestino(
    destino: Destino,
    activo: Boolean,
    alElegir: () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    val movimiento = MaterialTheme.motionScheme
    val pildora = RoundedCornerShape(percent = 50)
    // El fondo y el icono cambian con un fundido corto y no de golpe: el toque
    // se ve contestado desde el primer cuadro y la etiqueta llega detras.
    val fondo by animateColorAsState(
        targetValue = if (activo) esquema.primaryContainer else esquema.surfaceContainer,
        animationSpec = movimiento.fastEffectsSpec(),
        label = "fondo",
    )
    val tinte by animateColorAsState(
        targetValue = if (activo) esquema.onPrimaryContainer else esquema.onSurfaceVariant,
        animationSpec = movimiento.fastEffectsSpec(),
        label = "tinte",
    )
    Row(
        modifier = Modifier
            // El clip va antes del clickable para que el ripple siga la
            // forma de la pildora en vez de pintar un rectangulo.
            .clip(pildora)
            .background(fondo)
            .clickable(onClick = alElegir)
            .padding(PaddingValues(horizontal = Espacio.l, vertical = Espacio.m))
            .semantics {
                selected = activo
                contentDescription = destino.etiqueta
            },
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (activo) destino.iconoActivo else destino.iconoInactivo,
            contentDescription = null,
            tint = tinte,
            modifier = Modifier.size(24.dp),
        )
        AnimatedVisibility(
            visible = activo,
            // Sin spec, expandHorizontally usa un resorte mas blando que el
            // rapido del tema y la etiqueta llegaba tarde.
            enter = fadeIn(movimiento.fastEffectsSpec()) + expandHorizontally(movimiento.fastSpatialSpec()),
            exit = fadeOut(movimiento.fastEffectsSpec()) + shrinkHorizontally(movimiento.fastSpatialSpec()),
        ) {
            Text(
                text = destino.etiqueta,
                style = MaterialTheme.typography.labelLarge,
                color = esquema.onPrimaryContainer,
            )
        }
    }
}
