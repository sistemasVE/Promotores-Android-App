package mx.valeexpress.promotores.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import mx.valeexpress.promotores.datos.RepositorioCrm
import mx.valeexpress.promotores.datos.RepositorioEnMemoria
import mx.valeexpress.promotores.ui.componentes.NavbarFlotante
import mx.valeexpress.promotores.ui.navegacion.Destino
import mx.valeexpress.promotores.ui.pantallas.PantallaChats

/**
 * Raiz de la app: el grafo de navegacion y la pildora que flota encima.
 *
 * La pildora vive fuera del NavHost y no dentro de cada pantalla, asi que no
 * se redibuja al cambiar de destino y su animacion es continua.
 */
@Composable
fun AppPromotores(
    repositorio: RepositorioCrm = remember { RepositorioEnMemoria() },
) {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val activo = Destino.entries.firstOrNull { it.ruta == rutaActual }

    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Destino.CHATS.ruta,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                composable(Destino.CHATS.ruta) {
                    val chats by repositorio.chats.collectAsState(initial = emptyList())
                    PantallaChats(
                        chats = chats,
                        alAbrirChat = { },
                        espacioInferior = PaddingValues(bottom = Espacio.xxlPlus),
                    )
                }
                composable(Destino.PROSPECTOS.ruta) { EnConstruccion(Destino.PROSPECTOS.etiqueta) }
                composable(Destino.VISITAS.ruta) { EnConstruccion(Destino.VISITAS.etiqueta) }
                composable(Destino.PERFIL.ruta) { EnConstruccion(Destino.PERFIL.etiqueta) }
            }

            // La pildora solo aparece en los destinos que lleva: en una
            // conversacion o en una ficha estorbaria.
            if (activo != null) {
                NavbarFlotante(
                    activo = activo,
                    alElegir = { destino ->
                        if (destino != activo) {
                            navController.navigate(destino.ruta) {
                                popUpTo(Destino.CHATS.ruta) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = Espacio.l),
                )
            }
        }
    }
}

/** Marcador de las pantallas que todavia no estan escritas. */
@Composable
private fun EnConstruccion(nombre: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = nombre,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
