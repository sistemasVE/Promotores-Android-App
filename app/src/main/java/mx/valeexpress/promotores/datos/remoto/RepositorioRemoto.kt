package mx.valeexpress.promotores.datos.remoto

import java.time.Clock
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.valeexpress.promotores.datos.Autor
import mx.valeexpress.promotores.datos.Chat
import mx.valeexpress.promotores.datos.Conversacion
import mx.valeexpress.promotores.datos.Cuenta
import mx.valeexpress.promotores.datos.EstadoDeCarga
import mx.valeexpress.promotores.datos.Mensaje
import mx.valeexpress.promotores.datos.Plantilla
import mx.valeexpress.promotores.datos.Prospecto
import mx.valeexpress.promotores.datos.RepositorioCrm
import mx.valeexpress.promotores.datos.ResultadoDeEnvio
import mx.valeexpress.promotores.datos.Seguimiento
import mx.valeexpress.promotores.datos.Visita
import mx.valeexpress.promotores.datos.horaDe
import mx.valeexpress.promotores.datos.red.Respuesta
import mx.valeexpress.promotores.datos.red.llamar
import mx.valeexpress.promotores.datos.red.textoDeError
import mx.valeexpress.promotores.datos.remoto.dto.ConversacionDto
import mx.valeexpress.promotores.datos.remoto.dto.PeticionMensaje
import mx.valeexpress.promotores.datos.sesion.Sesion

/**
 * Los datos de la API de ValeExpress.
 *
 * Guarda en memoria lo ultimo que bajo y lo sirve mientras pide lo nuevo: con
 * mala cobertura, la lista de ayer es mas util que una pantalla de error. No
 * escribe nada en disco: los datos son de prospectos y el telefono se presta.
 *
 * Lo que el backend NO tiene para el promotor y por eso aqui no existe:
 * plantillas de respuesta rapida, notas del prospecto, aviso de mensajes
 * nuevos (no hay socket para el promotor: la conversacion abierta se sondea)
 * y vinculacion de su WhatsApp.
 */
class RepositorioRemoto(
    private val api: ApiPromotores,
    private val sesion: Sesion,
    private val reloj: Clock = Clock.systemDefaultZone(),
) : RepositorioCrm {

    private val _prospectos = MutableStateFlow<List<Prospecto>>(emptyList())
    private val _conversaciones = MutableStateFlow<List<ConversacionDto>>(emptyList())
    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    private val _visitas = MutableStateFlow<List<Visita>>(emptyList())
    private val _cuenta = MutableStateFlow<Cuenta?>(null)

    private val _cargaDeProspectos = MutableStateFlow<EstadoDeCarga>(EstadoDeCarga.Cargando)
    private val _cargaDeChats = MutableStateFlow<EstadoDeCarga>(EstadoDeCarga.Cargando)
    private val _cargaDeVisitas = MutableStateFlow<EstadoDeCarga>(EstadoDeCarga.Cargando)

    private val hilos = ConcurrentHashMap<String, MutableStateFlow<Conversacion>>()

    override val prospectos: StateFlow<List<Prospecto>> = _prospectos.asStateFlow()
    override val chats: StateFlow<List<Chat>> = _chats.asStateFlow()
    override val visitas: StateFlow<List<Visita>> = _visitas.asStateFlow()
    override val cuenta: StateFlow<Cuenta?> = _cuenta.asStateFlow()

    override val cargaDeProspectos: StateFlow<EstadoDeCarga> = _cargaDeProspectos.asStateFlow()
    override val cargaDeChats: StateFlow<EstadoDeCarga> = _cargaDeChats.asStateFlow()
    override val cargaDeVisitas: StateFlow<EstadoDeCarga> = _cargaDeVisitas.asStateFlow()

    override val plantillas: List<Plantilla> = emptyList()

    /**
     * 15 s con la conversacion a la vista. Sin socket es la unica forma de ver
     * la respuesta del prospecto sin salir y volver a entrar; mas seguido
     * gastaria datos moviles del promotor por nada.
     */
    override val sondeoDeConversacionMs: Long = 15_000L

    private fun ahora(): ZonedDateTime = ZonedDateTime.now(reloj)

    override fun conversacion(chatId: String): StateFlow<Conversacion> = hiloDe(chatId).asStateFlow()

    private fun hiloDe(chatId: String) = hilos.getOrPut(chatId) { MutableStateFlow(Conversacion()) }

    /**
     * Pide prospectos y chats a la vez: la fila del chat necesita la etapa del
     * prospecto. Si los prospectos fallan, los chats igual se muestran, sin
     * etapa.
     */
    override suspend fun refrescarChats() {
        _cargaDeChats.value = EstadoDeCarga.Cargando
        coroutineScope {
            launch { refrescarProspectos() }
            val r = llamar({ api.conversaciones(LIMITE_DE_CHATS) }) { it.items }
            when (r) {
                is Respuesta.Exito -> {
                    _conversaciones.value = r.dato
                    _cargaDeChats.value = EstadoDeCarga.Listo
                }
                else -> _cargaDeChats.value = EstadoDeCarga.ConError(r.textoDeError())
            }
        }
        rearmarChats()
    }

    /** Los chats se vuelven a armar cuando cambia cualquiera de sus dos fuentes. */
    private fun rearmarChats() {
        val porSolicitud = _prospectos.value.associateBy { it.id }
        val momento = ahora()
        _chats.value = _conversaciones.value.map { it.aChat(porSolicitud, momento) }
    }

    override suspend fun refrescarProspectos() {
        _cargaDeProspectos.value = EstadoDeCarga.Cargando
        val r = llamar({ api.prospectos() }) { lista -> lista.map { it.aProspecto() } }
        when (r) {
            is Respuesta.Exito -> {
                // Lo que ya se completo con el detalle no se pierde al recargar la lista.
                val antes = _prospectos.value.associateBy { it.id }
                _prospectos.value = ordenarParaElPromotor(r.dato).map { nuevo ->
                    val previo = antes[nuevo.id] ?: return@map nuevo
                    nuevo.copy(
                        fechaNacimiento = nuevo.fechaNacimiento ?: previo.fechaNacimiento,
                        sexo = nuevo.sexo ?: previo.sexo,
                        curp = nuevo.curp ?: previo.curp,
                        domicilio = nuevo.domicilio ?: previo.domicilio,
                        apellidoMaterno = nuevo.apellidoMaterno.ifBlank { previo.apellidoMaterno },
                    )
                }
                _cargaDeProspectos.value = EstadoDeCarga.Listo
                rearmarChats()
            }
            else -> _cargaDeProspectos.value = EstadoDeCarga.ConError(r.textoDeError())
        }
    }

    override suspend fun completarProspecto(id: String) {
        val r = llamar({ api.detalle(id) }) { it.applicant }
        if (r is Respuesta.Exito) {
            _prospectos.update { lista -> lista.map { if (it.id == id) it.completadoCon(r.dato) else it } }
        }
        // Un fallo aqui no se anuncia: la ficha ya se ve con lo de la lista y
        // lo que falta dice "Sin capturar".
    }

    /** De hoy a 30 dias: la agenda responde "donde tengo que estar", no el historial. */
    override suspend fun refrescarVisitas() {
        _cargaDeVisitas.value = EstadoDeCarga.Cargando
        val momento = ahora()
        val desde = momento.toLocalDate().atStartOfDay(momento.zone)
        val hasta = desde.plus(Duration.ofDays(DIAS_DE_AGENDA))
        val r = llamar({ api.visitas(desde.toInstant().toString(), hasta.toInstant().toString()) }) { lista ->
            lista.visits.mapNotNull { it.aVisita(momento) }.sortedBy { it.momento }
        }
        when (r) {
            is Respuesta.Exito -> {
                _visitas.value = r.dato
                _cargaDeVisitas.value = EstadoDeCarga.Listo
            }
            else -> _cargaDeVisitas.value = EstadoDeCarga.ConError(r.textoDeError())
        }
    }

    /**
     * Primero lo que dijo el login (al instante, sin red), luego lo de
     * `usuario/me`. Si `usuario/me` falla, se queda lo del login.
     */
    override suspend fun refrescarCuenta() {
        val delLogin = sesion.usuario.first()
        if (_cuenta.value == null && delLogin != null) _cuenta.value = Cuenta(nombre = delLogin.nombre)
        val r = llamar({ api.yo() }) { it.aCuenta(delLogin?.nombre.orEmpty()) }
        if (r is Respuesta.Exito) _cuenta.value = r.dato
    }

    override suspend fun refrescarConversacion(chatId: String) {
        val hilo = hiloDe(chatId)
        // Los que el promotor acaba de mandar y el servidor todavia no
        // devuelve se conservan al final, con su reloj.
        val pendientes = hilo.value.mensajes.filter { it.pendiente }
        if (hilo.value.mensajes.isEmpty()) hilo.update { it.copy(carga = EstadoDeCarga.Cargando) }
        val r = llamar({ api.conversacion(chatId, LIMITE_DE_MENSAJES) }) { it }
        when (r) {
            is Respuesta.Exito -> {
                hilo.value = Conversacion(r.dato.aMensajes(ahora()) + pendientes, EstadoDeCarga.Listo)
                // La ventana de 24 h cambia sola con el tiempo: el hilo trae la de ahora.
                r.dato.conversacion?.let { c ->
                    _conversaciones.update { lista -> lista.map { if (it.id == c.id) c.copy(noLeidos = it.noLeidos) else it } }
                    rearmarChats()
                }
            }
            else -> hilo.update { it.copy(carga = EstadoDeCarga.ConError(r.textoDeError())) }
        }
    }

    override suspend fun marcarLeido(chatId: String) {
        val r = llamar({ api.marcarLeido(chatId) }) { }
        if (r is Respuesta.Exito) {
            _conversaciones.update { lista -> lista.map { if (it.id == chatId) it.copy(noLeidos = 0) else it } }
            rearmarChats()
        }
    }

    /**
     * Lo pinta de inmediato con su reloj y lo manda. Si sale, se recarga el
     * hilo (trae el mensaje real con su acuse); si no, se quita y se dice por
     * que, con el texto del backend: "La ventana de 24 horas esta cerrada...".
     */
    override suspend fun enviarMensaje(chatId: String, texto: String): ResultadoDeEnvio {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return ResultadoDeEnvio.NoSalio("Escribe un mensaje")
        val hilo = hiloDe(chatId)
        val provisional = Mensaje(
            id = "pendiente-${System.nanoTime()}",
            autor = Autor.PROMOTOR,
            texto = limpio,
            hora = horaDe(ahora()),
            pendiente = true,
        )
        hilo.update { it.copy(mensajes = it.mensajes + provisional) }
        val r = llamar({ api.enviarMensaje(chatId, PeticionMensaje(limpio)) }) { }
        hilo.update { it.copy(mensajes = it.mensajes - provisional) }
        return when (r) {
            is Respuesta.Exito -> {
                refrescarConversacion(chatId)
                ResultadoDeEnvio.Enviado
            }
            else -> ResultadoDeEnvio.NoSalio(r.textoDeError())
        }
    }

    override fun olvidar() {
        _prospectos.value = emptyList()
        _conversaciones.value = emptyList()
        _chats.value = emptyList()
        _visitas.value = emptyList()
        _cuenta.value = null
        _cargaDeProspectos.value = EstadoDeCarga.Cargando
        _cargaDeChats.value = EstadoDeCarga.Cargando
        _cargaDeVisitas.value = EstadoDeCarga.Cargando
        hilos.clear()
    }

    private companion object {
        const val LIMITE_DE_CHATS = 50
        const val LIMITE_DE_MENSAJES = 100
        const val DIAS_DE_AGENDA = 30L
    }
}

/**
 * El orden de la lista de prospectos: primero lo que espera al promotor,
 * luego lo que espera a otros, lo cerrado y al final lo que se cayo. Dentro
 * de cada grupo, lo que se movio mas reciente arriba.
 */
internal fun ordenarParaElPromotor(prospectos: List<Prospecto>): List<Prospecto> =
    prospectos.sortedWith(
        compareBy<Prospecto> {
            when (it.seguimiento) {
                Seguimiento.ME_TOCA -> 0
                Seguimiento.ESPERA_A_OTRO -> 1
                Seguimiento.CERRADO -> 2
                Seguimiento.SIN_AVANCE -> 3
            }
        }.thenByDescending { it.actualizado },
    )
