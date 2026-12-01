package mx.valeexpress.promotores.datos

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * De donde salen los datos de la app.
 *
 * Es una interfaz desde el primer dia aunque solo haya una implementacion:
 * cuando llegue el backend, las pantallas no se enteran. Ninguna conoce
 * [ProspectosDeEjemplo].
 */
interface RepositorioCrm {
    val prospectos: Flow<List<Prospecto>>
    val chats: Flow<List<Chat>>
    val visitas: Flow<List<Visita>>
    fun prospecto(id: String): Prospecto?
    fun chat(id: String): Chat?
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
}
