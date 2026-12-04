package mx.valeexpress.promotores.datos

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Como va la carga de una lista. Lo que ya se descargo se sigue viendo
 * durante la carga y despues de un error: la app trabaja con lo ultimo que
 * tiene, como pide DESIGN.md para el caso sin conexion.
 */
sealed interface EstadoDeCarga {
    data object Cargando : EstadoDeCarga

    data object Listo : EstadoDeCarga

    /** [mensaje] ya esta en palabras del promotor. */
    data class ConError(val mensaje: String) : EstadoDeCarga
}

/** El hilo de una conversacion y como va su carga. */
data class Conversacion(
    val mensajes: List<Mensaje> = emptyList(),
    val carga: EstadoDeCarga = EstadoDeCarga.Cargando,
)

/** Lo que paso al mandar un mensaje. */
sealed interface ResultadoDeEnvio {
    data object Enviado : ResultadoDeEnvio

    /** No salio, y por que: ventana cerrada, ARCO, sin red... */
    data class NoSalio(val mensaje: String) : ResultadoDeEnvio
}

/**
 * De donde salen los datos de la app.
 *
 * Dos implementaciones: [RepositorioEnMemoria], con los datos de Figma, para
 * las vistas previas y las pruebas de recorrido; y `RepositorioRemoto`, con la
 * API de ValeExpress. Las pantallas no saben cual les toco.
 *
 * Las listas son StateFlow: siempre tienen un valor, asi que la pantalla pinta
 * desde el primer cuadro. `refrescar*` las vuelve a pedir; lo llaman las
 * pantallas al entrar y al tirar para recargar (el backend no avisa de
 * cambios al promotor: no hay socket para el).
 */
interface RepositorioCrm {
    val prospectos: StateFlow<List<Prospecto>>
    val chats: StateFlow<List<Chat>>
    val visitas: StateFlow<List<Visita>>
    val cuenta: StateFlow<Cuenta?>

    val cargaDeProspectos: StateFlow<EstadoDeCarga>
    val cargaDeChats: StateFlow<EstadoDeCarga>
    val cargaDeVisitas: StateFlow<EstadoDeCarga>

    /**
     * Respuestas de un toque. Vacia si no hay: el backend no tiene plantillas
     * para el promotor, y la fila se oculta en vez de inventarlas.
     */
    val plantillas: List<Plantilla>

    /** Cada cuanto se vuelve a pedir la conversacion abierta, o null si no hace falta. */
    val sondeoDeConversacionMs: Long?

    fun prospecto(id: String): Prospecto? = prospectos.value.find { it.id == id }
    fun chat(id: String): Chat? = chats.value.find { it.id == id }

    /** El hilo de una conversacion. Se llena con [refrescarConversacion]. */
    fun conversacion(chatId: String): StateFlow<Conversacion>

    suspend fun refrescarChats()
    suspend fun refrescarProspectos()
    suspend fun refrescarVisitas()
    suspend fun refrescarCuenta()
    suspend fun refrescarConversacion(chatId: String)

    /** Trae lo que la lista no trae (CURP, nacimiento, sexo) y lo agrega al prospecto. */
    suspend fun completarProspecto(id: String)

    suspend fun marcarLeido(chatId: String)
    suspend fun enviarMensaje(chatId: String, texto: String): ResultadoDeEnvio

    /** Borra todo lo descargado. Al cerrar sesion: el telefono se presta. */
    fun olvidar()
}

/**
 * Datos en memoria, los mismos que estan dibujados en Figma.
 *
 * Sirve para las vistas previas y para las pruebas de recorrido, que no
 * tocan la red. No persiste nada: al cerrar la app vuelve al estado de
 * origen, que es exactamente lo que se quiere de un repositorio de prueba.
 */
class RepositorioEnMemoria(
    prospectosIniciales: List<Prospecto> = ProspectosDeEjemplo.todos,
    chatsIniciales: List<Chat> = ChatsDeEjemplo.todos,
    visitasIniciales: List<Visita> = VisitasDeEjemplo.todas,
    cuentaInicial: Cuenta? = Cuenta(nombre = "Laura Beltran", telefono = "+52 667 100 0001"),
) : RepositorioCrm {

    private val _prospectos = MutableStateFlow(prospectosIniciales)
    private val _chats = MutableStateFlow(chatsIniciales)
    private val _visitas = MutableStateFlow(visitasIniciales)
    private val _cuenta = MutableStateFlow(cuentaInicial)
    private val listo = MutableStateFlow<EstadoDeCarga>(EstadoDeCarga.Listo).asStateFlow()
    private val conversaciones = mutableMapOf<String, MutableStateFlow<Conversacion>>()

    override val prospectos = _prospectos.asStateFlow()
    override val chats = _chats.asStateFlow()
    override val visitas = _visitas.asStateFlow()
    override val cuenta = _cuenta.asStateFlow()

    override val cargaDeProspectos = listo
    override val cargaDeChats = listo
    override val cargaDeVisitas = listo

    override val plantillas: List<Plantilla> = ConversacionDeEjemplo.plantillas

    /** Nada cambia solo en memoria: no hay que sondear. */
    override val sondeoDeConversacionMs: Long? = null

    /**
     * Solo el hilo de Maria esta escrito. Los demas abren vacios, que es
     * mejor que ensenar los mensajes de otra persona.
     */
    override fun conversacion(chatId: String): StateFlow<Conversacion> =
        conversaciones.getOrPut(chatId) {
            val hilo = if (chatId == CHAT_DE_MARIA) ConversacionDeEjemplo.deMaria else emptyList()
            MutableStateFlow(Conversacion(hilo, EstadoDeCarga.Listo))
        }

    override suspend fun refrescarChats() = Unit
    override suspend fun refrescarProspectos() = Unit
    override suspend fun refrescarVisitas() = Unit
    override suspend fun refrescarCuenta() = Unit
    override suspend fun refrescarConversacion(chatId: String) = Unit
    override suspend fun completarProspecto(id: String) = Unit

    override suspend fun marcarLeido(chatId: String) {
        _chats.update { lista -> lista.map { if (it.id == chatId) it.copy(sinLeer = 0) else it } }
    }

    override suspend fun enviarMensaje(chatId: String, texto: String): ResultadoDeEnvio {
        (conversacion(chatId) as MutableStateFlow).update {
            it.copy(mensajes = it.mensajes + Mensaje("local-${it.mensajes.size}", Autor.PROMOTOR, texto, "Ahora"))
        }
        return ResultadoDeEnvio.Enviado
    }

    override fun olvidar() = Unit
}

private const val CHAT_DE_MARIA = "c-001"
