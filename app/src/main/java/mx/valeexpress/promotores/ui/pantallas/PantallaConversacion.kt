package mx.valeexpress.promotores.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
import mx.valeexpress.promotores.datos.EstadoDeCarga
import mx.valeexpress.promotores.datos.ResultadoDeEnvio
import mx.valeexpress.promotores.ui.componentes.FranjaAccion
import mx.valeexpress.promotores.ui.componentes.PantallaDeError
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.Mensaje
import mx.valeexpress.promotores.datos.PasoEmbudo
import mx.valeexpress.promotores.datos.Plantilla
import mx.valeexpress.promotores.datos.Prospecto
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.Avatar
import mx.valeexpress.promotores.ui.componentes.Burbuja
import mx.valeexpress.promotores.ui.componentes.ChipEstado
import mx.valeexpress.promotores.ui.componentes.TamanoAvatar

/**
 * La conversacion con un prospecto.
 *
 * Bajo la barra superior va una franja con el estado del expediente: el
 * promotor contesta sabiendo en que paso va, sin salir del chat.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConversacion(
    nombre: String,
    prospecto: Prospecto?,
    mensajes: List<Mensaje>,
    plantillas: List<Plantilla>,
    alVolver: () -> Unit,
    alVerFicha: () -> Unit,
    modifier: Modifier = Modifier,
    carga: EstadoDeCarga = EstadoDeCarga.Listo,
    ventanaAbierta: Boolean = true,
    alReintentar: () -> Unit = {},
    alEnviar: suspend (String) -> ResultadoDeEnvio = { ResultadoDeEnvio.Enviado },
) {
    var borrador by rememberSaveable { mutableStateOf("") }
    var errorDeEnvio by remember { mutableStateOf<String?>(null) }
    val alcance = rememberCoroutineScope()
    val lista = rememberLazyListState()

    // Al abrir y con cada mensaje nuevo, lo ultimo a la vista: es lo que se
    // contesta. Al abrir, de un salto (no hay nada que contar); despues, el
    // mensaje nuevo se desliza para que se vea que llego.
    val yaSeMostro = remember { booleanArrayOf(false) }
    LaunchedEffect(mensajes.size) {
        if (mensajes.isEmpty()) return@LaunchedEffect
        if (yaSeMostro[0]) {
            lista.animateScrollToItem(mensajes.lastIndex)
        } else {
            lista.scrollToItem(mensajes.lastIndex)
            yaSeMostro[0] = true
        }
    }

    fun enviar(texto: String) {
        if (texto.isBlank()) return
        borrador = ""
        errorDeEnvio = null
        alcance.launch {
            val resultado = alEnviar(texto)
            if (resultado is ResultadoDeEnvio.NoSalio) {
                // Lo escrito no se pierde: vuelve al campo para reintentar.
                if (borrador.isEmpty()) borrador = texto
                errorDeEnvio = resultado.mensaje
            }
        }
    }

    Column(modifier = modifier) {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = alVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            title = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Espacio.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(
                        iniciales = prospecto?.iniciales ?: nombre.take(2).uppercase(),
                        tamano = TamanoAvatar.LISTA,
                    )
                    Text(text = nombre, style = MaterialTheme.typography.titleMedium)
                }
            },
            actions = {
                IconButton(onClick = { }) {
                    Icon(Icons.Outlined.Call, contentDescription = "Llamar")
                }
            },
        )

        prospecto?.let { FranjaDeExpediente(it, alVerFicha) }

        Box(modifier = Modifier.weight(1f)) {
            when {
                mensajes.isNotEmpty() -> Column {
                    if (carga is EstadoDeCarga.ConError) {
                        FranjaAccion(
                            mensaje = carga.mensaje,
                            accion = "Reintentar",
                            alPulsar = alReintentar,
                            modifier = Modifier.padding(horizontal = Espacio.l, vertical = Espacio.xs),
                        )
                    }
                    LazyColumn(
                        state = lista,
                        contentPadding = PaddingValues(Espacio.l),
                        verticalArrangement = Arrangement.spacedBy(Espacio.s),
                    ) {
                        items(mensajes, key = { it.id }) { mensaje -> Burbuja(mensaje) }
                    }
                }
                // Un solo dato que esperar: indicador circular, no esqueletos.
                carga is EstadoDeCarga.Cargando ->
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                carga is EstadoDeCarga.ConError -> PantallaDeError(carga.mensaje, alReintentar)
                else -> Text(
                    text = "Todavia no hay mensajes con $nombre.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Espacio.xl),
                )
            }
        }

        // Las plantillas se esconden si no hay (el backend no tiene para el
        // promotor) y cuando ya se esta escribiendo, como pide DESIGN.md.
        // Se pliegan en vez de desaparecer de golpe: la lista de arriba no
        // brinca al teclear la primera letra.
        val movimiento = MaterialTheme.motionScheme
        AnimatedVisibility(
            visible = plantillas.isNotEmpty() && borrador.isEmpty() && ventanaAbierta,
            enter = expandVertically(movimiento.defaultEffectsSpec()) + fadeIn(movimiento.fastEffectsSpec()),
            exit = shrinkVertically(movimiento.defaultEffectsSpec()) + fadeOut(movimiento.fastEffectsSpec()),
        ) {
            PlantillasRapidas(plantillas) { borrador = it.texto }
        }

        errorDeEnvio?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = Espacio.l, vertical = Espacio.xs),
            )
        }

        if (!ventanaAbierta) {
            // Fuera de la ventana de 24 h de WhatsApp el texto libre rebota, y
            // las plantillas oficiales todavia no se mandan desde la app.
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Text(
                    text = "Pasaron mas de 24 horas desde su ultimo mensaje. WhatsApp no deja escribirle " +
                        "hasta que el prospecto vuelva a escribir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = Espacio.l, vertical = Espacio.m),
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = Espacio.l, vertical = Espacio.s),
                horizontalArrangement = Arrangement.spacedBy(Espacio.s),
                verticalAlignment = Alignment.Bottom,
            ) {
                OutlinedTextField(
                    value = borrador,
                    onValueChange = {
                        borrador = it
                        errorDeEnvio = null
                    },
                    placeholder = { Text("Mensaje") },
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier.weight(1f),
                    maxLines = 4,
                )
                Surface(
                    onClick = { enviar(borrador) },
                    enabled = borrador.isNotBlank(),
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Enviar",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FranjaDeExpediente(prospecto: Prospecto, alVerFicha: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Espacio.l, vertical = Espacio.s),
            horizontalArrangement = Arrangement.spacedBy(Espacio.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChipEstado(etiqueta = prospecto.etapa, seguimiento = prospecto.seguimiento)
            Text(
                text = "Paso ${prospecto.paso.numero} de ${PasoEmbudo.total}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Ver ficha",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = alVerFicha),
            )
        }
    }
}

@Composable
private fun PlantillasRapidas(plantillas: List<Plantilla>, alElegir: (Plantilla) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Espacio.l, vertical = Espacio.xs),
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
    ) {
        plantillas.forEach { plantilla ->
            Surface(
                onClick = { alElegir(plantilla) },
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = Espacio.m, vertical = Espacio.s),
                    horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = plantilla.etiqueta,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
