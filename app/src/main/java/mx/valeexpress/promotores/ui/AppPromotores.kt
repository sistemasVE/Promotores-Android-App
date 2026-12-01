package mx.valeexpress.promotores.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import mx.valeexpress.promotores.datos.PasoEmbudo
import mx.valeexpress.promotores.datos.RepositorioCrm
import mx.valeexpress.promotores.datos.RepositorioEnMemoria
import mx.valeexpress.promotores.ui.componentes.NavbarFlotante
import mx.valeexpress.promotores.ui.navegacion.Destino
import mx.valeexpress.promotores.ui.navegacion.Rutas
import mx.valeexpress.promotores.ui.pantallas.PantallaChats
import mx.valeexpress.promotores.ui.pantallas.PantallaConversacion
import mx.valeexpress.promotores.ui.pantallas.PantallaCuenta
import mx.valeexpress.promotores.ui.pantallas.PantallaPerfilProspecto
import mx.valeexpress.promotores.ui.pantallas.PantallaProspectos
import mx.valeexpress.promotores.ui.pantallas.PantallaVisitas
import mx.valeexpress.promotores.ui.pantallas.buro.FlujoBuro

/** Alto que ocupa la pildora flotante con su margen inferior. */
private val ALTO_PILDORA = 72.dp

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
    // La pildora flota sobre las listas y debajo esta la barra del sistema.
    // El hueco se calcula una vez y lo reciben las tres listas: si manana la
    // pildora cambia de alto, cambia aqui y no en cada pantalla.
    val huecoBajoLaLista = PaddingValues(
        bottom = ALTO_PILDORA + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
    )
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
                        alAbrirChat = { chat -> navController.navigate(Rutas.conversacion(chat.id)) },
                        espacioInferior = huecoBajoLaLista,
                    )
                }
                composable(Destino.PROSPECTOS.ruta) {
                    val prospectos by repositorio.prospectos.collectAsState(initial = emptyList())
                    PantallaProspectos(
                        prospectos = prospectos,
                        alAbrirProspecto = { navController.navigate(Rutas.perfilProspecto(it.id)) },
                        alAbrirChat = { navController.navigate(Destino.CHATS.ruta) },
                        espacioInferior = huecoBajoLaLista,
                    )
                }
                composable(Destino.VISITAS.ruta) {
                    val visitas by repositorio.visitas.collectAsState(initial = emptyList())
                    PantallaVisitas(
                        visitas = visitas,
                        alAbrirVisita = { navController.navigate(Rutas.perfilProspecto(it.prospectoId)) },
                        espacioInferior = huecoBajoLaLista,
                    )
                }
                composable(Destino.PERFIL.ruta) {
                    val prospectos by repositorio.prospectos.collectAsState(initial = emptyList())
                    PantallaCuenta(
                        nombre = "Laura Beltran",
                        telefonoVinculado = "+52 667 100 0001",
                        cerradosDelMes = prospectos.count { it.paso == PasoEmbudo.PEDIDO },
                        enProceso = prospectos.count { it.paso != PasoEmbudo.PEDIDO },
                    )
                }

                composable(
                    route = Rutas.PERFIL_PROSPECTO,
                    arguments = listOf(navArgument("prospectoId") { type = NavType.StringType }),
                ) { entrada ->
                    val id = entrada.arguments?.getString("prospectoId")
                    val prospecto = id?.let(repositorio::prospecto)
                    if (prospecto == null) {
                        // Un id que ya no existe no debe dejar la pantalla en blanco.
                        EnConstruccion("Ese prospecto ya no esta")
                    } else {
                        PantallaPerfilProspecto(
                            prospecto = prospecto,
                            alVolver = { navController.popBackStack() },
                                alConsultarBuro = { navController.navigate(Rutas.buro(prospecto.id)) },
                            alAbrirChat = { navController.navigate(Destino.CHATS.ruta) },
                        )
                    }
                }

                composable(
                    route = Rutas.CONVERSACION,
                    arguments = listOf(navArgument("chatId") { type = NavType.StringType }),
                ) { entrada ->
                    val chat = entrada.arguments?.getString("chatId")?.let(repositorio::chat)
                    if (chat == null) {
                        EnConstruccion("Esa conversacion ya no esta")
                    } else {
                        PantallaConversacion(
                            nombre = chat.nombre,
                            prospecto = chat.prospectoId?.let(repositorio::prospecto),
                            mensajes = repositorio.mensajes(chat.id),
                            plantillas = repositorio.plantillas,
                            alVolver = { navController.popBackStack() },
                            alVerFicha = {
                                chat.prospectoId?.let { navController.navigate(Rutas.perfilProspecto(it)) }
                            },
                        )
                    }
                }

                composable(
                    route = Rutas.BURO,
                    arguments = listOf(navArgument("prospectoId") { type = NavType.StringType }),
                ) { entrada ->
                    val prospecto = entrada.arguments?.getString("prospectoId")?.let(repositorio::prospecto)
                    if (prospecto == null) {
                        EnConstruccion("Ese prospecto ya no esta")
                    } else {
                        FlujoBuro(
                            prospecto = prospecto,
                            alSalir = { navController.popBackStack() },
                            alTerminar = { navController.popBackStack() },
                        )
                    }
                }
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
