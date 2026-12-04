package mx.valeexpress.promotores.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import mx.valeexpress.promotores.datos.Chat
import mx.valeexpress.promotores.datos.EstadoDeCarga
import mx.valeexpress.promotores.ui.componentes.ContenidoConCarga
import mx.valeexpress.promotores.ui.componentes.PantallaVacia
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.Avatar
import mx.valeexpress.promotores.ui.componentes.ChipEstado

/**
 * Lista de conversaciones.
 *
 * Es la pantalla de entrada: el trabajo del promotor empieza en un mensaje de
 * WhatsApp, no en un formulario.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaChats(
    chats: List<Chat>,
    alAbrirChat: (Chat) -> Unit,
    modifier: Modifier = Modifier,
    carga: EstadoDeCarga = EstadoDeCarga.Listo,
    alRecargar: () -> Unit = {},
    espacioInferior: PaddingValues = PaddingValues(),
) {
    Column(modifier = modifier) {
        TopAppBar(title = { Text("Chats") })
        ContenidoConCarga(
            carga = carga,
            hayDatos = chats.isNotEmpty(),
            alRecargar = alRecargar,
            vacio = {
                PantallaVacia(
                    icono = Icons.AutoMirrored.Outlined.Chat,
                    mensaje = "Aqui van a aparecer las conversaciones de WhatsApp de tus prospectos.",
                )
            },
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = Espacio.l,
                    end = Espacio.l,
                    top = Espacio.s,
                    bottom = espacioInferior.calculateBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(Espacio.xs),
            ) {
                items(chats, key = { it.id }) { chat ->
                    FilaDeChat(chat = chat, alAbrir = { alAbrirChat(chat) })
                }
            }
        }
    }
}

@Composable
private fun FilaDeChat(chat: Chat, alAbrir: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val sinLeer = chat.sinLeer > 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = alAbrir)
            .padding(PaddingValues(vertical = Espacio.m)),
        horizontalArrangement = Arrangement.spacedBy(Espacio.m),
        verticalAlignment = Alignment.Top,
    ) {
        Avatar(iniciales = chat.iniciales)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Espacio.xs),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Espacio.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = chat.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = esquema.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = chat.hora,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (sinLeer) esquema.primary else esquema.onSurfaceVariant,
                )
            }

            Text(
                text = chat.ultimoMensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = esquema.onSurfaceVariant,
                fontWeight = if (sinLeer) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // La etapa solo aparece cuando el expediente espera al promotor.
            // En las demas filas seria ruido: no hay nada que hacer con ella.
            chat.etapa?.let { etapa ->
                ChipEstado(etiqueta = etapa, seguimiento = chat.seguimiento)
            }
        }

        if (sinLeer) {
            Box(
                modifier = Modifier
                    .size(Espacio.lPlus)
                    .background(esquema.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = chat.sinLeer.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = esquema.onPrimary,
                )
            }
        }
    }
}
