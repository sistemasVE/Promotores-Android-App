package mx.valeexpress.promotores.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.Avatar
import mx.valeexpress.promotores.ui.componentes.TamanoAvatar
import mx.valeexpress.promotores.ui.componentes.Tarjeta
import mx.valeexpress.promotores.ui.theme.LocalAcentos

/**
 * La cuenta del promotor: como va el mes y como esta configurado esto.
 *
 * Las cifras del mes van arriba porque son lo unico que el promotor viene a
 * mirar por gusto; lo demas se toca una vez y no se vuelve.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCuenta(
    nombre: String,
    telefonoVinculado: String?,
    cerradosDelMes: Int,
    enProceso: Int,
    modifier: Modifier = Modifier,
) {
    var notificaciones by remember { mutableStateOf(true) }

    Column(modifier = modifier) {
        TopAppBar(title = { Text("Perfil") })
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(
                    start = Espacio.l,
                    end = Espacio.l,
                    // La pildora flota encima y la barra del sistema debajo:
                    // el ultimo ajuste tiene que quedar por encima de ambas.
                    bottom = Espacio.xxlPlus +
                        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(Espacio.l),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Espacio.s),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Espacio.s),
            ) {
                Avatar(
                    iniciales = nombre.split(' ').mapNotNull { it.firstOrNull() }.take(2)
                        .joinToString("") { it.uppercase() },
                    tamano = TamanoAvatar.PERFIL,
                )
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Promotor",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Tarjeta(titulo = "Este mes") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Espacio.l),
                ) {
                    Cifra("Cerrados", cerradosDelMes, Modifier.weight(1f), destacada = true)
                    Cifra("En proceso", enProceso, Modifier.weight(1f), destacada = false)
                }
            }

            Tarjeta(titulo = "WhatsApp") {
                FilaDeAjuste(
                    icono = Icons.Outlined.Link,
                    titulo = telefonoVinculado ?: "Sin vincular",
                    detalle = if (telefonoVinculado != null) "Numero vinculado" else "Vincula tu numero para recibir los chats",
                )
            }

            Tarjeta(titulo = "Ajustes") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Espacio.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Avisarme de mensajes nuevos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = notificaciones, onCheckedChange = { notificaciones = it })
                }
                FilaDeAjuste(
                    icono = Icons.AutoMirrored.Outlined.Logout,
                    titulo = "Cerrar sesion",
                    detalle = null,
                    alPulsar = { },
                )
            }
        }
    }
}

@Composable
private fun Cifra(
    etiqueta: String,
    valor: Int,
    modifier: Modifier = Modifier,
    destacada: Boolean,
) {
    val acentos = LocalAcentos.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Espacio.xs),
    ) {
        Text(
            text = valor.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = if (destacada) acentos.esmeralda else MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FilaDeAjuste(
    icono: ImageVector,
    titulo: String,
    detalle: String?,
    alPulsar: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (alPulsar != null) Modifier.clickable(onClick = alPulsar) else Modifier),
        horizontalArrangement = Arrangement.spacedBy(Espacio.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            detalle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
