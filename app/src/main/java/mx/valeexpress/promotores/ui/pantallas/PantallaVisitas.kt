package mx.valeexpress.promotores.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.outlined.CalendarMonth
import mx.valeexpress.promotores.datos.EstadoDeCarga
import mx.valeexpress.promotores.datos.Visita
import mx.valeexpress.promotores.ui.componentes.ContenidoConCarga
import mx.valeexpress.promotores.ui.componentes.PantallaVacia
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.Avatar
import mx.valeexpress.promotores.ui.componentes.ChipEstado
import mx.valeexpress.promotores.ui.componentes.Tarjeta
import mx.valeexpress.promotores.ui.componentes.contenidoDeLista

/**
 * Donde hay que estar y cuando.
 *
 * Agrupada por dia porque el promotor planea su ruta por jornadas, no por
 * prospecto.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaVisitas(
    visitas: List<Visita>,
    alAbrirVisita: (Visita) -> Unit,
    modifier: Modifier = Modifier,
    carga: EstadoDeCarga = EstadoDeCarga.Listo,
    alRecargar: () -> Unit = {},
    espacioInferior: PaddingValues = PaddingValues(),
) {
    // Se agrupa cuando cambian las visitas, no en cada recomposicion.
    val porDia = remember(visitas) { visitas.groupBy { it.dia } }

    Column(modifier = modifier) {
        TopAppBar(title = { Text("Visitas") })
        ContenidoConCarga(
            carga = carga,
            hayDatos = visitas.isNotEmpty(),
            alRecargar = alRecargar,
            vacio = {
                PantallaVacia(
                    icono = Icons.Outlined.CalendarMonth,
                    mensaje = "No tienes visitas en los proximos 30 dias. Las que se agenden apareceran aqui.",
                )
            },
        ) {
            LazyColumn(
                contentPadding = contenidoDeLista(espacioInferior.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(Espacio.m),
            ) {
                porDia.forEach { (dia, delDia) ->
                    // contentType: al desplazar, una fila se recicla con otra
                    // de su tipo y no un encabezado con una tarjeta.
                    item(key = "dia-$dia", contentType = "dia") {
                        Text(
                            text = dia,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(delDia, key = { it.id }, contentType = { "visita" }) { visita ->
                        TarjetaDeVisita(visita = visita, alAbrir = { alAbrirVisita(visita) })
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaDeVisita(visita: Visita, alAbrir: () -> Unit) {
    Tarjeta(modifier = Modifier.clickable(onClick = alAbrir)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Espacio.m),
            verticalAlignment = Alignment.Top,
        ) {
            Avatar(iniciales = visita.iniciales)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Espacio.xs),
            ) {
                Text(
                    text = visita.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = visita.direccion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = visita.hora,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        ChipEstado(etiqueta = visita.estado.etiqueta, seguimiento = visita.estado.seguimiento)
    }
}
