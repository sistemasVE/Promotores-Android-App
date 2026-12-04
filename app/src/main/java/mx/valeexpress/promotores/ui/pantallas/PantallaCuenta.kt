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
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.inicialesDe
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
    telefono: String?,
    cerradosDelMes: Int,
    enProceso: Int,
    modifier: Modifier = Modifier,
    correo: String? = null,
    alCerrarSesion: () -> Unit = {},
) {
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
                    iniciales = inicialesDe(nombre),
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

            // El telefono y el correo de la cuenta en ValeExpress. No es un
            // WhatsApp vinculado: el backend no tiene vinculacion para el
            // promotor, y lo que no hay no se pinta.
            if (telefono != null || correo != null) {
                Tarjeta(titulo = "Tu cuenta") {
                    telefono?.let {
                        FilaDeAjuste(icono = Icons.Outlined.Phone, titulo = it, detalle = "Telefono de tu cuenta")
                    }
                    correo?.let {
                        FilaDeAjuste(icono = Icons.Outlined.Email, titulo = it, detalle = "Correo con el que entras")
                    }
                }
            }

            // Sin el interruptor de "avisarme de mensajes nuevos": el backend
            // no manda avisos al promotor y un interruptor que no hace nada
            // es peor que no tenerlo.
            Tarjeta(titulo = "Ajustes") {
                FilaDeAjuste(
                    icono = Icons.AutoMirrored.Outlined.Logout,
                    titulo = "Cerrar sesion",
                    detalle = null,
                    alPulsar = alCerrarSesion,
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
