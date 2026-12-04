package mx.valeexpress.promotores.ui.pantallas.buro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.Buro
import mx.valeexpress.promotores.datos.FaseDeEspera
import mx.valeexpress.promotores.datos.oSinCapturar
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.ParDeCampos
import mx.valeexpress.promotores.ui.componentes.Tarjeta
import mx.valeexpress.promotores.ui.theme.LocalAcentos

/**
 * La espera del dictamen.
 *
 * Tres fases con la actual marcada, y no una barra sola: el dictamen tarda,
 * y una espera sin detalle se siente colgada.
 */
@Composable
fun PasoEspera(
    fase: FaseDeEspera,
    modifier: Modifier = Modifier,
) {
    val acentos = LocalAcentos.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = Espacio.l),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Consultando el buro",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Esto tarda menos de un minuto",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Espacio.s, bottom = Espacio.xl),
        )

        LinearProgressIndicator(
            progress = { (fase.ordinal + 1) / FaseDeEspera.entries.size.toFloat() },
            modifier = Modifier.fillMaxWidth(),
        )

        Tarjeta(modifier = Modifier.padding(top = Espacio.xl)) {
            FaseDeEspera.entries.forEach { paso ->
                val hecha = paso.ordinal < fase.ordinal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Espacio.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = when {
                            hecha -> Icons.Filled.CheckCircle
                            paso == fase -> Icons.Outlined.Sync
                            else -> Icons.Outlined.Schedule
                        },
                        contentDescription = null,
                        tint = when {
                            hecha -> acentos.esmeralda
                            paso == fase -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = paso.titulo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (paso.ordinal > fase.ordinal) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}

/**
 * El dictamen.
 *
 * Aprobado y rechazado comparten forma a proposito: el promotor lee el mismo
 * sitio en los dos casos y lo que cambia es el color y lo que sigue.
 */
@Composable
fun PasoResultado(
    resultado: Buro,
    nombre: String,
    alAgendarVisita: () -> Unit,
    alVolverAlPerfil: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val acentos = LocalAcentos.current
    val aprobado = resultado is Buro.Aprobado

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = Espacio.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (aprobado) Icons.Filled.CheckCircle else Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = if (aprobado) acentos.esmeralda else acentos.terracota,
            modifier = Modifier.size(72.dp),
        )
        Text(
            text = if (aprobado) "Aprobado" else "Rechazado",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(vertical = Espacio.l),
        )

        Tarjeta {
            when (resultado) {
                is Buro.Aprobado -> ParDeCampos("Folio" to resultado.folio.oSinCapturar(), "Fecha" to resultado.fecha.oSinCapturar())
                is Buro.Rechazado -> ParDeCampos("Folio" to resultado.folio.oSinCapturar(), "Fecha" to resultado.fecha.oSinCapturar())
                is Buro.SinConsultar, is Buro.EnConsulta -> Unit
            }
        }

        Text(
            text = when (resultado) {
                is Buro.Aprobado -> "$nombre pasa a contrato. Agenda la visita para firmarlo."
                is Buro.Rechazado ->
                    "El historial no alcanza por ahora." +
                        resultado.mesesParaReintentar?.let { " Se puede volver a consultar dentro de $it meses." }.orEmpty()
                is Buro.SinConsultar, is Buro.EnConsulta -> ""
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = Espacio.l),
        )

        if (aprobado) {
            Button(onClick = alAgendarVisita, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                Text(text = "Agendar visita", modifier = Modifier.padding(start = Espacio.s))
            }
            TextButton(onClick = alVolverAlPerfil, modifier = Modifier.padding(top = Espacio.s)) {
                Text("Volver al perfil")
            }
        } else {
            Button(onClick = alVolverAlPerfil, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Text(text = "Volver al perfil", modifier = Modifier.padding(start = Espacio.s))
            }
        }
    }
}
