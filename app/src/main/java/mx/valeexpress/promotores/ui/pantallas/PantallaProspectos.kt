package mx.valeexpress.promotores.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.outlined.Group
import mx.valeexpress.promotores.datos.EstadoDeCarga
import mx.valeexpress.promotores.datos.PasoEmbudo
import mx.valeexpress.promotores.ui.componentes.ContenidoConCarga
import mx.valeexpress.promotores.ui.componentes.PantallaVacia
import mx.valeexpress.promotores.datos.Prospecto
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.Avatar
import mx.valeexpress.promotores.ui.componentes.ChipEstado
import mx.valeexpress.promotores.ui.componentes.Tarjeta
import mx.valeexpress.promotores.ui.componentes.contenidoDeLista

/** Identifica la lista para que las pruebas puedan desplazarla. */
const val TAG_LISTA_PROSPECTOS = "lista-prospectos"

/**
 * A quien le toca seguimiento hoy.
 *
 * Responde una sola pregunta, asi que el orden lo decide quien espera al
 * promotor y no el alfabeto ni la fecha de alta.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProspectos(
    prospectos: List<Prospecto>,
    alAbrirProspecto: (Prospecto) -> Unit,
    alAbrirChat: (Prospecto) -> Unit,
    modifier: Modifier = Modifier,
    carga: EstadoDeCarga = EstadoDeCarga.Listo,
    alRecargar: () -> Unit = {},
    espacioInferior: PaddingValues = PaddingValues(),
) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Prospectos") },
            actions = {
                IconButton(onClick = { }) {
                    Icon(Icons.Outlined.FilterList, contentDescription = "Filtrar")
                }
            },
        )
        ContenidoConCarga(
            carga = carga,
            hayDatos = prospectos.isNotEmpty(),
            alRecargar = alRecargar,
            vacio = {
                PantallaVacia(
                    icono = Icons.Outlined.Group,
                    mensaje = "Cuando des de alta a un prospecto, aqui vas a ver que le falta para ser distribuidor.",
                )
            },
        ) {
            LazyColumn(
                // La prueba de recorrido necesita desplazar la lista: en un
                // telefono de 360dp solo caben dos tarjetas y media.
                modifier = Modifier.testTag(TAG_LISTA_PROSPECTOS),
                contentPadding = contenidoDeLista(espacioInferior.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(Espacio.m),
            ) {
                items(prospectos, key = { it.id }) { prospecto ->
                    TarjetaDeProspecto(
                        prospecto = prospecto,
                        alAbrir = { alAbrirProspecto(prospecto) },
                        alAbrirChat = { alAbrirChat(prospecto) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaDeProspecto(
    prospecto: Prospecto,
    alAbrir: () -> Unit,
    alAbrirChat: () -> Unit,
) {
    Tarjeta(modifier = Modifier.clickable(onClick = alAbrir)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Espacio.m),
            verticalAlignment = Alignment.Top,
        ) {
            Avatar(iniciales = prospecto.iniciales)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Espacio.xs),
            ) {
                Text(
                    text = prospecto.nombreCorto,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = prospecto.queSigue,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "${prospecto.paso.numero} de ${PasoEmbudo.total}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChipEstado(etiqueta = prospecto.etapa, seguimiento = prospecto.seguimiento)
            Row(
                modifier = Modifier.clickable(onClick = alAbrirChat),
                horizontalArrangement = Arrangement.spacedBy(Espacio.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Chat,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Abrir chat",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
