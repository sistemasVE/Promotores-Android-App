package mx.valeexpress.promotores.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import mx.valeexpress.promotores.Dependencias
import mx.valeexpress.promotores.ui.acceso.PantallaAcceso

/** Lo que la raiz sabe de la sesion. */
private enum class EstadoDeLaRaiz { LEYENDO, SIN_SESION, CON_SESION }

/**
 * La raiz: el login o la app, segun haya sesion.
 *
 * Observa la sesion y no un resultado del login: asi el 401 que borra el
 * token desde el interceptor regresa aqui solo, sin que ninguna pantalla
 * tenga que enterarse.
 */
@Composable
fun RaizPromotores(dependencias: Dependencias) {
    val estado by produceState(EstadoDeLaRaiz.LEYENDO, dependencias) {
        dependencias.sesion.usuario.collect {
            value = if (it == null) EstadoDeLaRaiz.SIN_SESION else EstadoDeLaRaiz.CON_SESION
        }
    }
    val alcance = rememberCoroutineScope()

    when (estado) {
        // DataStore contesta en milisegundos: un fondo liso, sin parpadeo de
        // login para quien ya tenia sesion.
        EstadoDeLaRaiz.LEYENDO ->
            Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {}

        EstadoDeLaRaiz.SIN_SESION -> {
            // Lo descargado es de quien salio: el telefono se presta.
            LaunchedEffect(Unit) { dependencias.repositorio.olvidar() }
            PantallaAcceso(acceso = dependencias.acceso)
        }

        EstadoDeLaRaiz.CON_SESION -> AppPromotores(
            repositorio = dependencias.repositorio,
            alCerrarSesion = { alcance.launch { dependencias.acceso.salir() } },
        )
    }
}
