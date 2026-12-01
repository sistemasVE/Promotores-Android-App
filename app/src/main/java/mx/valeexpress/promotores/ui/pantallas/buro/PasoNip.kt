package mx.valeexpress.promotores.ui.pantallas.buro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.DIGITOS_DEL_NIP
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.theme.LocalAcentos

/** Estado de un paso del indicador del NIP. */
private enum class EstadoPaso { HECHO, EN_CURSO, PENDIENTE }

/**
 * La autorizacion por NIP.
 *
 * El codigo llega al telefono del prospecto, no al del promotor: el que
 * autoriza la consulta tiene que ser el titular. Por eso la pantalla dice a
 * que numero se mando y ofrece corregirlo.
 */
@Composable
fun PasoNip(
    telefono: String,
    digitos: String,
    segundosParaReenviar: Int,
    alCambiarNumero: () -> Unit,
    alConfirmar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = Espacio.l),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Indicador()

        Column(
            modifier = Modifier.padding(vertical = Espacio.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Espacio.xs),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                Text(
                    text = "Mandamos el codigo al",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = telefono,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = "Ese no es mi numero",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = alCambiarNumero),
            )
        }

        CasillasDelNip(digitos)

        Row(
            modifier = Modifier.padding(top = Espacio.l),
            horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "Puedes pedir otro codigo en 0:%02d".format(segundosParaReenviar),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Button(
            onClick = alConfirmar,
            enabled = digitos.length == DIGITOS_DEL_NIP,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Espacio.xxl),
        ) {
            Icon(Icons.Filled.Check, contentDescription = null)
            Text(text = "Confirmar", modifier = Modifier.padding(start = Espacio.s))
        }
    }
}

@Composable
private fun Indicador() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PasoDelIndicador(EstadoPaso.HECHO, 1, "Enviado")
        Guion()
        PasoDelIndicador(EstadoPaso.EN_CURSO, 2, "Captura el NIP")
        Guion()
        PasoDelIndicador(EstadoPaso.PENDIENTE, 3, "Listo")
    }
}

@Composable
private fun Guion() {
    Box(
        modifier = Modifier
            .width(Espacio.l)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

@Composable
private fun PasoDelIndicador(estado: EstadoPaso, numero: Int, etiqueta: String) {
    val acentos = LocalAcentos.current
    val esquema = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .then(
                    when (estado) {
                        EstadoPaso.HECHO -> Modifier.background(acentos.esmeralda, CircleShape)
                        EstadoPaso.EN_CURSO -> Modifier.background(esquema.primary, CircleShape)
                        EstadoPaso.PENDIENTE -> Modifier.border(2.dp, esquema.outlineVariant, CircleShape)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (estado == EstadoPaso.HECHO) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = esquema.surface,
                    modifier = Modifier.size(14.dp),
                )
            } else {
                Text(
                    text = numero.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (estado == EstadoPaso.EN_CURSO) esquema.onPrimary else esquema.onSurfaceVariant,
                )
            }
        }
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = if (estado == EstadoPaso.PENDIENTE) esquema.onSurfaceVariant else esquema.onSurface,
        )
    }
}

@Composable
private fun CasillasDelNip(digitos: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
        repeat(DIGITOS_DEL_NIP) { indice ->
            val digito = digitos.getOrNull(indice)
            val activa = indice == digitos.length
            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 56.dp)
                    .then(
                        if (digito != null) {
                            Modifier.background(
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                MaterialTheme.shapes.medium,
                            )
                        } else {
                            Modifier.border(
                                width = if (activa) 2.dp else 1.dp,
                                color = if (activa) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = MaterialTheme.shapes.medium,
                            )
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = digito?.toString().orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
