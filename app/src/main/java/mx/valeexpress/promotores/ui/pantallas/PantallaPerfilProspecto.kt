package mx.valeexpress.promotores.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.Buro
import mx.valeexpress.promotores.datos.Documento
import mx.valeexpress.promotores.datos.oSinCapturar
import mx.valeexpress.promotores.datos.PasoEmbudo
import mx.valeexpress.promotores.datos.Prospecto
import mx.valeexpress.promotores.datos.Seguimiento
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.Avatar
import mx.valeexpress.promotores.ui.componentes.CampoDeFicha
import mx.valeexpress.promotores.ui.componentes.ChipEstado
import mx.valeexpress.promotores.ui.componentes.FranjaAccion
import mx.valeexpress.promotores.ui.componentes.ParDeCampos
import mx.valeexpress.promotores.ui.componentes.Pipeline
import mx.valeexpress.promotores.ui.componentes.Tarjeta
import mx.valeexpress.promotores.ui.componentes.TamanoAvatar
import mx.valeexpress.promotores.ui.theme.LocalAcentos

/**
 * La ficha completa de un prospecto.
 *
 * El orden es el de Figma y no es casual: primero por donde va, luego quien
 * es, luego el expediente. Lo que exige accion sube.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfilProspecto(
    prospecto: Prospecto,
    alVolver: () -> Unit,
    /** Null mientras la consulta de buro no este conectada (fuera de debug). */
    alConsultarBuro: (() -> Unit)?,
    alAbrirChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Perfil del prospecto") },
            navigationIcon = {
                IconButton(onClick = alVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
        )
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espacio.l),
            verticalArrangement = Arrangement.spacedBy(Espacio.l),
        ) {
            Encabezado(prospecto)
            Acciones(alAbrirChat = alAbrirChat)
            BloqueAvance(prospecto, alConsultarBuro)
            BloqueDatos(prospecto)
            BloqueDocumentos(prospecto)
            BloqueBuro(prospecto, alConsultarBuro)
            prospecto.proximaVisita?.let { BloqueVisita(it) }
            prospecto.notas?.let { BloqueNotas(it) }
            // El ultimo bloque tiene que quedar por encima de la barra de
            // navegacion del sistema, que en este telefono son 48dp de
            // botones. Medido: sin esto, "Notas" sale debajo de ellos.
            Spacer(
                Modifier.height(
                    Espacio.l + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                ),
            )
        }
    }
}

@Composable
private fun Encabezado(prospecto: Prospecto) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Espacio.s),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Espacio.s),
    ) {
        Avatar(iniciales = prospecto.iniciales, tamano = TamanoAvatar.PERFIL)
        Text(
            text = prospecto.nombreCorto,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = prospecto.telefono.ifBlank { "Sin telefono" },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ChipEstado(etiqueta = prospecto.etapa, seguimiento = prospecto.seguimiento)
    }
}

@Composable
private fun Acciones(alAbrirChat: () -> Unit) {
    val acciones = listOf(
        Triple("Mensaje", Icons.AutoMirrored.Outlined.Chat, alAbrirChat),
        Triple("Llamar", Icons.Outlined.Call) { },
        Triple("Agendar", Icons.Outlined.CalendarMonth) { },
        Triple("Documentos", Icons.Outlined.Description) { },
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
    ) {
        acciones.forEach { (etiqueta, icono, alPulsar) ->
            AccionRapida(etiqueta, icono, alPulsar, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AccionRapida(
    etiqueta: String,
    icono: ImageVector,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Espacio.s),
    ) {
        Surface(
            onClick = alPulsar,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(vertical = Espacio.l),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BloqueAvance(prospecto: Prospecto, alConsultarBuro: (() -> Unit)?) {
    Tarjeta(
        titulo = "Avance a distribuidor",
        alDerecha = {
            Text(
                text = "${prospecto.paso.numero} de ${PasoEmbudo.total}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    ) {
        Pipeline(actual = prospecto.paso)
        prospecto.queFalta?.let { falta ->
            if (alConsultarBuro != null) {
                FranjaAccion(
                    mensaje = falta,
                    accion = if (prospecto.documentosEntregados == prospecto.documentos.size) "Consultar" else "Pedir",
                    alPulsar = alConsultarBuro,
                )
            } else {
                TextoDeApoyo(falta)
            }
        }
    }
}

@Composable
private fun BloqueDatos(prospecto: Prospecto) {
    Tarjeta(
        titulo = "Datos personales",
        alDerecha = {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Editar datos",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        },
    ) {
        ParDeCampos(
            "Nombre(s)" to prospecto.nombres,
            "Apellido paterno" to prospecto.apellidoPaterno,
        )
        ParDeCampos(
            "Apellido materno" to prospecto.apellidoMaterno.oSinCapturar(),
            "Fecha de nacimiento" to prospecto.fechaNacimiento.oSinCapturar(),
        )
        ParDeCampos(
            "Sexo" to prospecto.sexo.oSinCapturar(),
            "CURP" to prospecto.curp.oSinCapturar(),
        )
        CampoDeFicha("Domicilio", prospecto.domicilio?.toString().oSinCapturar())
    }
}

@Composable
private fun BloqueDocumentos(prospecto: Prospecto) {
    Tarjeta(
        titulo = "Documentos",
        alDerecha = {
            Text(
                text = "${prospecto.documentosEntregados} de ${prospecto.documentos.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    ) {
        prospecto.documentos.forEach { documento -> FilaDeDocumento(documento) }
    }
}

@Composable
private fun FilaDeDocumento(documento: Documento) {
    val acentos = LocalAcentos.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Espacio.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (documento.entregado) Icons.Filled.CheckCircle else Icons.Outlined.Schedule,
            contentDescription = null,
            tint = if (documento.entregado) acentos.esmeralda else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = documento.tipo.etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = if (documento.entregado) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.weight(1f),
        )
        if (!documento.entregado) {
            Row(
                modifier = Modifier.clickable { },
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
                    text = "Pedir",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun BloqueBuro(prospecto: Prospecto, alConsultar: (() -> Unit)?) {
    val buro = prospecto.buro
    Tarjeta(
        titulo = "Buro de credito",
        alDerecha = {
            val (etiqueta, seguimiento) = when (buro) {
                is Buro.SinConsultar -> "Sin consultar" to Seguimiento.SIN_AVANCE
                is Buro.EnConsulta -> "En consulta" to Seguimiento.ESPERA_A_OTRO
                is Buro.Aprobado -> "Aprobado" to Seguimiento.CERRADO
                is Buro.Rechazado -> "Rechazado" to Seguimiento.SIN_AVANCE
            }
            ChipEstado(etiqueta = etiqueta, seguimiento = seguimiento)
        },
    ) {
        when (buro) {
            is Buro.SinConsultar -> {
                Text(
                    text = "Se consulta con la INE y la autorizacion del prospecto, " +
                        "que llega por un NIP a su telefono.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // FALTA CONECTARLO: el flujo de buro sigue siendo la simulacion
                // de la fase de diseno (no sube la INE ni consulta de verdad).
                // Por eso solo debug lo ofrece; en pruebas y produccion se
                // dice donde hacerlo mientras tanto.
                if (alConsultar != null) {
                    Button(onClick = alConsultar, modifier = Modifier.fillMaxWidth()) {
                        Text("Consultar buro de credito")
                    }
                } else {
                    TextoDeApoyo("La consulta desde la app llega en la siguiente version. Por ahora se hace en el portal de promotores.")
                }
            }
            is Buro.EnConsulta -> TextoDeApoyo("Mesa de credito esta revisando el buro. El resultado aparece aqui.")
            is Buro.Aprobado -> FolioYFecha(buro.folio, buro.fecha)
            is Buro.Rechazado -> {
                FolioYFecha(buro.folio, buro.fecha)
                TextoDeApoyo(
                    buro.mesesParaReintentar
                        ?.let { "Se puede volver a consultar dentro de $it meses." }
                        ?: "El historial no alcanzo esta vez.",
                )
            }
        }
    }
}

/** Folio y fecha solo si se conocen: la lista del backend no los trae. */
@Composable
private fun FolioYFecha(folio: String?, fecha: String?) {
    if (folio != null || fecha != null) {
        ParDeCampos("Folio" to folio.oSinCapturar(), "Fecha" to fecha.oSinCapturar())
    }
}

@Composable
private fun TextoDeApoyo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun BloqueVisita(cuando: String) {
    Tarjeta {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Espacio.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Proxima visita",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = cuando,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BloqueNotas(notas: String) {
    Tarjeta(titulo = "Notas") {
        Text(
            text = notas,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
