package mx.valeexpress.promotores.ui.pantallas.buro

import android.net.Uri
import androidx.camera.compose.CameraXViewfinder
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import mx.valeexpress.promotores.datos.PasoBuro
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.camara.ControlDeCamara
import mx.valeexpress.promotores.ui.camara.EstadoDelPermiso
import mx.valeexpress.promotores.ui.camara.recordarControlDeCamara
import mx.valeexpress.promotores.ui.camara.recordarPermisoDeCamara
import mx.valeexpress.promotores.ui.theme.LocalAcentos
import mx.valeexpress.promotores.ui.theme.LocalVisor

/** Proporcion de una credencial para votar. */
private const val PROPORCION_INE = 1.585f

/**
 * Captura de una cara de la INE con la camara del telefono.
 *
 * El mismo paso sirve para el frente y para el reverso: lo unico que cambia
 * es la instruccion y el lado que se pide. Dos pantallas casi iguales serian
 * dos sitios donde corregir el mismo fallo.
 */
@Composable
fun PasoCaptura(
    cara: PasoBuro,
    foto: Uri?,
    alTomarFoto: (Uri?) -> Unit,
    alRepetir: () -> Unit,
    alConfirmar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visor = LocalVisor.current
    val permiso = recordarPermisoDeCamara()
    // La camara vive mientras dura este paso, no solo mientras se ve el visor:
    // al revisar la foto, al repetirla y al pasar del frente al reverso ya
    // esta abierta (reabrirla eran ~0,4 s en el Z2353). Se cierra al salir
    // del paso, hacia los datos o fuera del flujo.
    val control = if (permiso == EstadoDelPermiso.CONCEDIDO) recordarControlDeCamara() else null

    Surface(modifier = modifier.fillMaxSize(), color = visor.fondo) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(Espacio.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when {
                foto != null -> Revision(
                    foto = foto,
                    contorno = visor.contenido,
                    alRepetir = alRepetir,
                    alConfirmar = alConfirmar,
                )

                control != null -> Camara(
                    control = control,
                    cara = cara,
                    contorno = visor.contenido,
                    alTomarFoto = alTomarFoto,
                )

                permiso == EstadoDelPermiso.NEGADO -> SinPermiso(visor.contenido)

                else -> Text(
                    text = "Pidiendo permiso para usar la camara...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = visor.contenido,
                )
            }
        }
    }
}

@Composable
private fun Camara(
    control: ControlDeCamara,
    cara: PasoBuro,
    contorno: Color,
    alTomarFoto: (Uri?) -> Unit,
) {
    val instruccion = when (cara) {
        PasoBuro.INE_FRENTE -> "Centra el frente de la INE en el marco"
        else -> "Se tiene que ver el codigo de barras completo"
    }
    val pista = when (cara) {
        PasoBuro.INE_FRENTE -> "Lado con la fotografia"
        else -> "Lado con el codigo de barras"
    }

    Text(
        text = instruccion,
        style = MaterialTheme.typography.titleMedium,
        color = contorno,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.size(Espacio.xl))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(PROPORCION_INE)
            .clip(MaterialTheme.shapes.medium)
            .border(3.dp, contorno, MaterialTheme.shapes.medium),
    ) {
        // El visor solo aparece cuando CameraX ya pidio superficie; antes de
        // eso el marco se queda vacio en vez de parpadear en negro.
        control.peticion?.let { peticion ->
            CameraXViewfinder(
                surfaceRequest = peticion,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    Spacer(Modifier.size(Espacio.xl))
    Pista(pista, contorno)
    Spacer(Modifier.size(Espacio.xl))
    Obturador(contorno, control.listo) { control.disparar(alTomarFoto) }
}

@Composable
private fun Revision(
    foto: Uri,
    contorno: Color,
    alRepetir: () -> Unit,
    alConfirmar: () -> Unit,
) {
    val acentos = LocalAcentos.current
    Text(
        text = "Se ve bien?",
        style = MaterialTheme.typography.titleMedium,
        color = contorno,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.size(Espacio.xl))

    Image(
        painter = rememberAsyncImagePainter(foto),
        contentDescription = "Foto tomada de la INE",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(PROPORCION_INE)
            .clip(MaterialTheme.shapes.medium)
            .border(3.dp, acentos.esmeralda, MaterialTheme.shapes.medium),
    )

    Spacer(Modifier.size(Espacio.xl))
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
}

@Composable
private fun SinPermiso(contorno: Color) {
    Text(
        text = "Sin permiso de camara no se puede fotografiar la INE. " +
            "Actívalo en los ajustes del telefono.",
        style = MaterialTheme.typography.bodyMedium,
        color = contorno,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Pista(texto: String, fondo: Color) {
    Surface(shape = MaterialTheme.shapes.extraLarge, color = fondo) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = Espacio.l, vertical = Espacio.s),
        )
    }
}

@Composable
private fun Obturador(fondo: Color, habilitado: Boolean, alDisparar: () -> Unit) {
    Surface(
        onClick = alDisparar,
        enabled = habilitado,
        shape = CircleShape,
        // Apagado mientras la camara enlaza: un boton que se ve igual pero
        // no hace nada es peor que uno que se ve apagado.
        color = if (habilitado) fondo else fondo.copy(alpha = 0.4f),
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
