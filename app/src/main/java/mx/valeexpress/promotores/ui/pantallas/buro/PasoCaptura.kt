package mx.valeexpress.promotores.ui.pantallas.buro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.PasoBuro
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.theme.LocalAcentos
import mx.valeexpress.promotores.ui.theme.LocalVisor

/** Proporcion de una credencial para votar. */
private const val PROPORCION_INE = 1.585f

/**
 * Captura de una cara de la INE.
 *
 * El mismo paso sirve para el frente y para el reverso: lo unico que cambia
 * es la instruccion y el lado que se pide. Dos pantallas casi iguales serian
 * dos sitios donde corregir el mismo fallo.
 */
@Composable
fun PasoCaptura(
    cara: PasoBuro,
    tomada: Boolean,
    alDisparar: () -> Unit,
    alRepetir: () -> Unit,
    alConfirmar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val instruccion = when (cara) {
        PasoBuro.INE_FRENTE -> "Centra el frente de la INE en el marco"
        else -> "Se tiene que ver el codigo de barras completo"
    }
    val pista = when (cara) {
        PasoBuro.INE_FRENTE -> "Lado con la fotografia"
        else -> "Lado con el codigo de barras"
    }

    val visor = LocalVisor.current
    Surface(modifier = modifier.fillMaxSize(), color = visor.fondo) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(Espacio.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = if (tomada) "Se ve bien?" else instruccion,
                style = MaterialTheme.typography.titleMedium,
                color = visor.contenido,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.size(Espacio.xl))
            Encuadre(tomada, visor.contenido)
            Spacer(Modifier.size(Espacio.xl))

            if (tomada) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Espacio.m),
                ) {
                    OutlinedButton(onClick = alRepetir) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null)
                        Text(text = "Repetir", modifier = Modifier.padding(start = Espacio.s))
                    }
                    Button(onClick = alConfirmar, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Text(text = "Usar esta foto", modifier = Modifier.padding(start = Espacio.s))
                    }
                }
            } else {
                Pista(pista, visor.contenido)
                Spacer(Modifier.size(Espacio.xl))
                Obturador(alDisparar, visor.contenido)
            }
        }
    }
}

@Composable
private fun Encuadre(tomada: Boolean, contorno: Color) {
    val acentos = LocalAcentos.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(PROPORCION_INE)
            .border(
                width = 3.dp,
                color = if (tomada) acentos.esmeralda else contorno,
                shape = MaterialTheme.shapes.medium,
            )
            .then(
                if (tomada) {
                    Modifier.background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.shapes.medium,
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (tomada) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Foto tomada",
                tint = acentos.esmeralda,
                modifier = Modifier.size(48.dp),
            )
        }
    }
}

@Composable
private fun Pista(texto: String, fondo: Color) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = fondo,
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = Espacio.l, vertical = Espacio.s),
        )
    }
}

@Composable
private fun Obturador(alDisparar: () -> Unit, fondo: Color) {
    Surface(
        onClick = alDisparar,
        shape = CircleShape,
        color = fondo,
        modifier = Modifier.size(72.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = "Tomar la foto",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}
