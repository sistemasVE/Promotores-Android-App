package mx.valeexpress.promotores.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import mx.valeexpress.promotores.BuildConfig
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mx.valeexpress.promotores.datos.EstadoDeCarga
import mx.valeexpress.promotores.datos.RepositorioCrm
import mx.valeexpress.promotores.datos.RepositorioEnMemoria
import mx.valeexpress.promotores.datos.cifrasDelMes
import mx.valeexpress.promotores.ui.componentes.NavbarFlotante
import mx.valeexpress.promotores.ui.navegacion.Destino
import mx.valeexpress.promotores.ui.navegacion.Rutas
import mx.valeexpress.promotores.ui.navegacion.rememberTransiciones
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
 * La app con sesion: el grafo de navegacion y la pildora que flota encima.
 *
 * La pildora vive fuera del NavHost y no dentro de cada pantalla, asi que no
 * se redibuja al cambiar de destino y su animacion es continua.
 *
 * Por defecto usa el repositorio en memoria: asi la montan las vistas previas
 * y las pruebas de recorrido, sin login ni red. La app real la monta
 * [RaizPromotores] con el remoto.
 *
 * Cada pantalla pide lo suyo al entrar; tirar hacia abajo lo vuelve a pedir.
 */
@Composable
fun AppPromotores(
    repositorio: RepositorioCrm = remember { RepositorioEnMemoria() },
    alCerrarSesion: () -> Unit = {},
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
    // Mientras la pildora se va (al abrir una ficha) sigue ensenando la
    // pestana de la que se salio, no se vacia a media animacion.
    val ultimoActivo = remember { arrayOf(Destino.CHATS) }
    if (activo != null) ultimoActivo[0] = activo
    val transiciones = rememberTransiciones()
    val movimiento = MaterialTheme.motionScheme
    val alcance = rememberCoroutineScope()
    fun recargar(accion: suspend RepositorioCrm.() -> Unit) {
        alcance.launch { repositorio.accion() }
    }

    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Destino.CHATS.ruta,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                enterTransition = transiciones.entrar,
                exitTransition = transiciones.salir,
                popEnterTransition = transiciones.volverEntrar,
                popExitTransition = transiciones.volverSalir,
            ) {
                composable(Destino.CHATS.ruta) {
                    val chats by repositorio.chats.collectAsStateWithLifecycle()
                    val carga by repositorio.cargaDeChats.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) { repositorio.refrescarChats() }
                    PantallaChats(
                        chats = chats,
                        alAbrirChat = { chat -> navController.navigate(Rutas.conversacion(chat.id)) },
                        carga = carga,
                        alRecargar = { recargar { refrescarChats() } },
                        espacioInferior = huecoBajoLaLista,
                    )
                }
                composable(Destino.PROSPECTOS.ruta) {
                    val prospectos by repositorio.prospectos.collectAsStateWithLifecycle()
                    val carga by repositorio.cargaDeProspectos.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) { repositorio.refrescarProspectos() }
                    PantallaProspectos(
                        prospectos = prospectos,
                        alAbrirProspecto = { navController.navigate(Rutas.perfilProspecto(it.id)) },
                        alAbrirChat = { abrirChatDe(it.id, repositorio, navController) },
                        carga = carga,
                        alRecargar = { recargar { refrescarProspectos() } },
                        espacioInferior = huecoBajoLaLista,
                    )
                }
                composable(Destino.VISITAS.ruta) {
                    val visitas by repositorio.visitas.collectAsStateWithLifecycle()
                    val carga by repositorio.cargaDeVisitas.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) { repositorio.refrescarVisitas() }
                    PantallaVisitas(
                        visitas = visitas,
                        alAbrirVisita = { visita ->
                            visita.prospectoId?.let { navController.navigate(Rutas.perfilProspecto(it)) }
                        },
                        carga = carga,
                        alRecargar = { recargar { refrescarVisitas() } },
                        espacioInferior = huecoBajoLaLista,
                    )
                }
                composable(Destino.PERFIL.ruta) {
                    val cuenta by repositorio.cuenta.collectAsStateWithLifecycle()
                    val prospectos by repositorio.prospectos.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) {
                        launch { repositorio.refrescarCuenta() }
                        // Las cifras del mes salen de la lista de prospectos.
                        repositorio.refrescarProspectos()
                    }
                    val cifras = remember(prospectos) { cifrasDelMes(prospectos) }
                    PantallaCuenta(
                        nombre = cuenta?.nombre.orEmpty(),
                        telefono = cuenta?.telefono,
                        correo = cuenta?.correo,
                        cerradosDelMes = cifras.cerrados,
                        enProceso = cifras.enProceso,
                        alCerrarSesion = alCerrarSesion,
                    )
                }

                composable(
                    route = Rutas.PERFIL_PROSPECTO,
                    arguments = listOf(navArgument("prospectoId") { type = NavType.StringType }),
                ) { entrada ->
                    val id = entrada.arguments?.getString("prospectoId").orEmpty()
                    val prospectos by repositorio.prospectos.collectAsStateWithLifecycle()
                    val carga by repositorio.cargaDeProspectos.collectAsStateWithLifecycle()
                    val prospecto = remember(prospectos, id) { prospectos.find { it.id == id } }
                    LaunchedEffect(id) {
                        // Desde una visita se puede llegar sin haber bajado la lista.
                        if (repositorio.prospecto(id) == null) repositorio.refrescarProspectos()
                        repositorio.completarProspecto(id)
                    }
                    when {
                        prospecto != null -> PantallaPerfilProspecto(
                            prospecto = prospecto,
                            alVolver = { navController.popBackStack() },
                            // Sin conectar todavia: fuera de debug no se ofrece,
                            // para no ensenar un resultado de buro inventado.
                            alConsultarBuro = if (BuildConfig.BURO_SIMULADO) {
                                { navController.navigate(Rutas.buro(prospecto.id)) }
                            } else {
                                null
                            },
                            alAbrirChat = { abrirChatDe(prospecto.id, repositorio, navController) },
                        )
                        carga is EstadoDeCarga.Cargando -> Cargando()
                        // Un id que ya no existe no debe dejar la pantalla en blanco.
                        else -> Aviso("Ese prospecto ya no esta")
                    }
                }

                composable(
                    route = Rutas.CONVERSACION,
                    arguments = listOf(navArgument("chatId") { type = NavType.StringType }),
                ) { entrada ->
                    val chatId = entrada.arguments?.getString("chatId").orEmpty()
                    val chats by repositorio.chats.collectAsStateWithLifecycle()
                    val prospectos by repositorio.prospectos.collectAsStateWithLifecycle()
                    val conversacion by remember(chatId) { repositorio.conversacion(chatId) }
                        .collectAsStateWithLifecycle()
                    // El sondeo trae mensajes cada tanto y recompone esto: las
                    // busquedas solo se repiten si cambio la lista que recorren.
                    val chat = remember(chats, chatId) { chats.find { it.id == chatId } }
                    val prospectoDelChat = remember(prospectos, chat?.prospectoId) {
                        chat?.prospectoId?.let { pid -> prospectos.find { it.id == pid } }
                    }
                    SondeoDeConversacion(chatId, repositorio)
                    if (chat == null) {
                        Aviso("Esa conversacion ya no esta")
                    } else {
                        PantallaConversacion(
                            nombre = chat.nombre,
                            prospecto = prospectoDelChat,
                            mensajes = conversacion.mensajes,
                            plantillas = repositorio.plantillas,
                            alVolver = { navController.popBackStack() },
                            alVerFicha = {
                                chat.prospectoId?.let { navController.navigate(Rutas.perfilProspecto(it)) }
                            },
                            carga = conversacion.carga,
                            ventanaAbierta = chat.ventanaAbierta,
                            alReintentar = { recargar { refrescarConversacion(chatId) } },
                            alEnviar = { texto -> repositorio.enviarMensaje(chatId, texto) },
                        )
                    }
                }

                composable(
                    route = Rutas.BURO,
                    arguments = listOf(navArgument("prospectoId") { type = NavType.StringType }),
                ) { entrada ->
                    val prospecto = entrada.arguments?.getString("prospectoId")?.let(repositorio::prospecto)
                    if (prospecto == null) {
                        Aviso("Ese prospecto ya no esta")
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
            // conversacion o en una ficha estorbaria. Baja y sube con la
            // pantalla en vez de desaparecer de golpe.
            AnimatedVisibility(
                visible = activo != null,
                enter = slideInVertically(movimiento.defaultEffectsSpec()) { it } +
                    fadeIn(movimiento.fastEffectsSpec()),
                exit = slideOutVertically(movimiento.defaultEffectsSpec()) { it } +
                    fadeOut(movimiento.fastEffectsSpec()),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = Espacio.l),
            ) {
                val mostrado = activo ?: ultimoActivo[0]
                NavbarFlotante(
                    activo = mostrado,
                    alElegir = { destino ->
                        // Mientras se va (activo == null) ya no navega.
                        if (activo != null && destino != activo) {
                            navController.navigate(destino.ruta) {
                                popUpTo(Destino.CHATS.ruta) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                )
            }
        }
    }
}

/**
 * La conversacion abierta se vuelve a pedir cada tanto mientras esta a la
 * vista (el backend no avisa de mensajes nuevos al promotor), y al abrirla se
 * marca como leida. Al salir de la pantalla o mandar la app al fondo, el
 * sondeo para: `repeatOnLifecycle` lo corta en STARTED.
 */
@Composable
private fun SondeoDeConversacion(chatId: String, repositorio: RepositorioCrm) {
    val ciclo = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(chatId) {
        launch { repositorio.marcarLeido(chatId) }
        val cada = repositorio.sondeoDeConversacionMs
        if (cada == null) {
            repositorio.refrescarConversacion(chatId)
            return@LaunchedEffect
        }
        ciclo.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                repositorio.refrescarConversacion(chatId)
                delay(cada)
            }
        }
    }
}

/** "Abrir chat" de un prospecto: su conversacion si la hay, si no la lista de chats. */
private fun abrirChatDe(prospectoId: String, repositorio: RepositorioCrm, navController: NavHostController) {
    val chat = repositorio.chats.value.firstOrNull { it.prospectoId == prospectoId }
    if (chat != null) {
        navController.navigate(Rutas.conversacion(chat.id))
    } else {
        navController.navigate(Destino.CHATS.ruta)
    }
}

@Composable
private fun Cargando() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/** Lo que se ve cuando lo que se buscaba ya no existe. */
@Composable
private fun Aviso(texto: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = texto,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
