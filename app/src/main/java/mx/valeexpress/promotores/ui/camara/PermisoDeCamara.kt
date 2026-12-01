package mx.valeexpress.promotores.ui.camara

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/** Si el permiso de camara esta concedido en este momento. */
fun hayPermisoDeCamara(contexto: Context): Boolean =
    ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

/** Lo que sabe la pantalla sobre el permiso de camara. */
enum class EstadoDelPermiso {
    /** Todavia no se ha preguntado. */
    PREGUNTANDO,

    /** Concedido: se puede abrir la camara. */
    CONCEDIDO,

    /** Negado: hay que explicar por que hace falta. */
    NEGADO,
}

/**
 * Pide el permiso de camara una sola vez al entrar y devuelve en que quedo.
 *
 * El permiso se pide aqui y no en el arranque de la app: pedirlo antes de
 * que haga falta es la forma mas rapida de que lo nieguen.
 */
@Composable
fun recordarPermisoDeCamara(): EstadoDelPermiso {
    val contexto = LocalContext.current
    var estado by remember {
        mutableStateOf(
            if (hayPermisoDeCamara(contexto)) EstadoDelPermiso.CONCEDIDO else EstadoDelPermiso.PREGUNTANDO,
        )
    }

    val lanzador = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { concedido ->
        estado = if (concedido) EstadoDelPermiso.CONCEDIDO else EstadoDelPermiso.NEGADO
    }

    LaunchedEffect(Unit) {
        if (estado == EstadoDelPermiso.PREGUNTANDO) lanzador.launch(Manifest.permission.CAMERA)
    }

    return estado
}
