package mx.valeexpress.promotores.datos

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * De donde salen los datos de la app.
 *
 * Es una interfaz desde el primer dia aunque solo haya una implementacion:
 * cuando llegue el backend, las pantallas no se enteran. Ninguna conoce
 * [ProspectosDeEjemplo].
 */
interface RepositorioCrm {
    // StateFlow y no Flow: siempre tiene un valor actual, asi que la pantalla
    // pinta la lista desde el primer cuadro en vez de pintarla vacia y volver
    // a componerla un cuadro despues.
    val prospectos: StateFlow<List<Prospecto>>
    val chats: StateFlow<List<Chat>>
    val visitas: StateFlow<List<Visita>>

    /** Respuestas de un toque, iguales para todas las conversaciones. */
    val plantillas: List<Plantilla>

    fun prospecto(id: String): Prospecto?
    fun chat(id: String): Chat?

    /** El hilo de una conversacion. */
    fun mensajes(chatId: String): List<Mensaje>
}

/**
 * Datos en memoria, los mismos que estan dibujados en Figma.
 *
 * Sirve para desarrollar y para las vistas previas. No persiste nada: al
 * cerrar la app vuelve al estado de origen, que es exactamente lo que se
 * quiere de un repositorio de prueba.
 */
class RepositorioEnMemoria(
    prospectosIniciales: List<Prospecto> = ProspectosDeEjemplo.todos,
    chatsIniciales: List<Chat> = ChatsDeEjemplo.todos,
    visitasIniciales: List<Visita> = VisitasDeEjemplo.todas,
) : RepositorioCrm {

    private val _prospectos = MutableStateFlow(prospectosIniciales)
    private val _chats = MutableStateFlow(chatsIniciales)
    private val _visitas = MutableStateFlow(visitasIniciales)

    override val prospectos = _prospectos.asStateFlow()
    override val chats = _chats.asStateFlow()
    override val visitas = _visitas.asStateFlow()

    override fun prospecto(id: String): Prospecto? = _prospectos.value.find { it.id == id }

    override fun chat(id: String): Chat? = _chats.value.find { it.id == id }

    override val plantillas: List<Plantilla> = ConversacionDeEjemplo.plantillas

    /**
     * Solo el hilo de Maria esta escrito. Los demas abren vacios, que es
     * mejor que ensenar los mensajes de otra persona.
     */
    override fun mensajes(chatId: String): List<Mensaje> =
        if (chatId == CHAT_DE_MARIA) ConversacionDeEjemplo.deMaria else emptyList()
}

private const val CHAT_DE_MARIA = "c-001"
