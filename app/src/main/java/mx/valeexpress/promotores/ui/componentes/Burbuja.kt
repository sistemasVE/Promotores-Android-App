package mx.valeexpress.promotores.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.Autor
import mx.valeexpress.promotores.datos.Mensaje
import mx.valeexpress.promotores.ui.Espacio

/** Ancho maximo de una burbuja, en proporcion del ancho util. */
private const val PROPORCION_BURBUJA = 0.82f

/**
 * Un mensaje de la conversacion.
 *
 * Las tres direcciones se distinguen por sitio y por color, no por un icono:
 * el promotor lee el hilo de reojo mientras camina.
 */
@Composable
fun Burbuja(mensaje: Mensaje, modifier: Modifier = Modifier) {
    when (mensaje.autor) {
        Autor.SISTEMA -> BurbujaDeSistema(mensaje.texto, modifier)
        Autor.PROMOTOR -> BurbujaDeLado(mensaje, Alignment.End, modifier)
        Autor.PROSPECTO -> BurbujaDeLado(mensaje, Alignment.Start, modifier)
    }
}

@Composable
private fun BurbujaDeSistema(texto: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .padding(horizontal = Espacio.m, vertical = Espacio.xs),
        )
    }
}

@Composable
private fun BurbujaDeLado(
    mensaje: Mensaje,
    lado: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    val esquema = MaterialTheme.colorScheme
    val saliente = lado == Alignment.End
    val fondo = if (saliente) esquema.primaryContainer else esquema.surfaceContainerHigh
    val tinta = if (saliente) esquema.onPrimaryContainer else esquema.onSurface

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = lado,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(PROPORCION_BURBUJA)
                .widthIn(max = 420.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = Espacio.l,
                        topEnd = Espacio.l,
                        bottomStart = if (saliente) Espacio.l else Espacio.xs,
                        bottomEnd = if (saliente) Espacio.xs else Espacio.l,
                    ),
                )
                .background(fondo)
                .padding(Espacio.m),
            verticalArrangement = Arrangement.spacedBy(Espacio.xs),
        ) {
            Text(text = mensaje.texto, style = MaterialTheme.typography.bodyLarge, color = tinta)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = mensaje.hora,
                    style = MaterialTheme.typography.labelSmall,
                    color = tinta.copy(alpha = 0.7f),
                )
                if (saliente) {
                    // El reloj mientras el servidor no confirma: con datos moviles malos
                    // el promotor tiene que saber que todavia no salio.
                    Icon(
                        imageVector = if (mensaje.pendiente) Icons.Outlined.Schedule else Icons.Filled.DoneAll,
                        contentDescription = when {
                            mensaje.pendiente -> "Enviando"
                            mensaje.leido -> "Leido"
                            else -> "Entregado"
                        },
                        tint = if (mensaje.leido) esquema.primary else tinta.copy(alpha = 0.6f),
                        modifier = Modifier
                            .padding(start = Espacio.xs)
                            .size(14.dp),
                    )
                }
            }
        }
    }
}
