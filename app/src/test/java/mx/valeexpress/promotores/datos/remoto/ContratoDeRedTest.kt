package mx.valeexpress.promotores.datos.remoto

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import mx.valeexpress.promotores.datos.EstadoDeCarga
import mx.valeexpress.promotores.datos.ResultadoDeEnvio
import mx.valeexpress.promotores.datos.red.ClienteDeApi
import mx.valeexpress.promotores.datos.sesion.SesionEnMemoria
import mx.valeexpress.promotores.datos.sesion.UsuarioDeSesion
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * La app contra un servidor de mentira que contesta como el backend: el token
 * en cada peticion, el 401 que cierra la sesion, los errores con su texto y la
 * falta de red. Ningun dato ni credencial es real.
 */
class ContratoDeRedTest {

    private lateinit var servidor: MockWebServer
    private lateinit var sesion: SesionEnMemoria
    private lateinit var api: ApiPromotores

    private val reloj = Clock.fixed(Instant.parse("2026-12-03T18:00:00Z"), ZoneId.of("America/Mazatlan"))

    @Before
    fun levantar() {
        servidor = MockWebServer()
        servidor.start()
        sesion = SesionEnMemoria("token-de-prueba", UsuarioDeSesion("Promotora", "Promotor", "promotora@example.com"))
        // Unconfined: el cierre de sesion del 401 corre en el acto, sin esperar a otro hilo.
        api = ClienteDeApi.crear(servidor.url("/").toString(), sesion, CoroutineScope(Dispatchers.Unconfined), bitacora = false)
    }

    @After
    fun apagar() {
        servidor.shutdown()
    }

    private fun responder(codigo: Int, cuerpo: String = "") {
        servidor.enqueue(
            MockResponse().setResponseCode(codigo).setHeader("Content-Type", "application/json").setBody(cuerpo),
        )
    }

    @Test
    fun `cada peticion lleva el token y el login no`() = runTest {
        // Por ruta y no en fila: chats y prospectos se piden a la vez y su orden no es fijo.
        servidor.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when {
                request.path == "/api/login" -> MockResponse().setResponseCode(401)
                    .setBody("""{ "error": "Credenciales inválidas" }""")
                request.path!!.startsWith("/api/whatsapp") -> MockResponse().setBody("""{ "items": [] }""")
                else -> MockResponse().setBody("[]")
            }
        }
        val repo = RepositorioRemoto(api, sesion, reloj)

        repo.refrescarChats()
        assertEquals(ResultadoAcceso.CredencialesMal, RepositorioAcceso(api, sesion).entrar("x@example.com", "clave-de-prueba"))

        val peticiones = List(3) { servidor.takeRequest() }
        val chats = peticiones.first { it.path!!.startsWith("/api/whatsapp/conversaciones") }
        val prospectos = peticiones.first { it.path == "/api/applications/status/TODOS" }
        val login = peticiones.first { it.path == "/api/login" }
        assertEquals("Bearer token-de-prueba", chats.getHeader("Authorization"))
        assertEquals("Bearer token-de-prueba", prospectos.getHeader("Authorization"))
        assertNull(login.getHeader("Authorization"))
        assertEquals("/api/whatsapp/conversaciones?limit=50", chats.path)
        // El 401 del login es "credenciales", no "sesion vencida": no cierra nada.
        assertEquals("token-de-prueba", sesion.tokenActual())
    }

    @Test
    fun `un 401 sin cuerpo cierra la sesion y la lista dice que vencio`() = runTest {
        responder(401) // conversaciones
        responder(401) // prospectos
        val repo = RepositorioRemoto(api, sesion, reloj)

        repo.refrescarChats()

        assertNull(sesion.tokenActual())
        assertEquals(EstadoDeCarga.ConError("Tu sesion vencio. Vuelve a entrar."), repo.cargaDeChats.value)
    }

    @Test
    fun `sin red se dice sin conexion y no se cierra la sesion`() = runTest {
        servidor.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        servidor.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        val repo = RepositorioRemoto(api, sesion, reloj)

        repo.refrescarVisitas()

        val carga = repo.cargaDeVisitas.value
        assertTrue(carga is EstadoDeCarga.ConError && carga.mensaje.startsWith("Sin conexion"))
        assertEquals("token-de-prueba", sesion.tokenActual())
    }

    @Test
    fun `un 500 no ensena el detalle interno`() = runTest {
        responder(500, """{ "error": "PrismaClientKnownRequestError: ...", "codigo": "INTERNO", "reintentable": true }""")
        val repo = RepositorioRemoto(api, sesion, reloj)

        repo.refrescarProspectos()

        assertEquals(
            EstadoDeCarga.ConError("El servidor tuvo un problema. Intenta en un momento."),
            repo.cargaDeProspectos.value,
        )
    }

    @Test
    fun `un JSON que no tiene la forma esperada no tumba la app`() = runTest {
        responder(200, """{ "no": "es un arreglo" }""")
        val repo = RepositorioRemoto(api, sesion, reloj)

        repo.refrescarProspectos()

        val carga = repo.cargaDeProspectos.value
        assertTrue(carga is EstadoDeCarga.ConError && carga.mensaje.contains("no se pudo leer"))
    }

    @Test
    fun `con la ventana cerrada el envio dice por que y no deja el mensaje`() = runTest {
        responder(
            409,
            """{ "error": "La ventana de 24 horas está cerrada: el prospecto debe escribir primero o se debe usar una plantilla oficial.",
                 "codigo": "CONFLICTO", "reintentable": false, "requestId": "r-1" }""",
        )
        val repo = RepositorioRemoto(api, sesion, reloj)

        val resultado = repo.enviarMensaje("b2222222-0000-4000-8000-000000000001", "Hola")

        assertTrue(resultado is ResultadoDeEnvio.NoSalio)
        assertTrue((resultado as ResultadoDeEnvio.NoSalio).mensaje.startsWith("La ventana de 24 horas"))
        assertTrue(repo.conversacion("b2222222-0000-4000-8000-000000000001").value.mensajes.isEmpty())
        val peticion = servidor.takeRequest()
        assertEquals("POST", peticion.method)
        assertEquals("/api/whatsapp/conversaciones/b2222222-0000-4000-8000-000000000001/mensajes", peticion.path)
        assertEquals("""{"mensaje":"Hola"}""", peticion.body.readUtf8())
    }

    @Test
    fun `al enviar bien se recarga el hilo con el mensaje real`() = runTest {
        responder(201, """{ "success": true, "providerMessageId": "wamid.1" }""")
        responder(
            200,
            """{ "conversacion": { "id": "c1", "phone": "6670000001", "ventanaAbierta": true },
                 "mensajes": [ { "id": "m1", "direction": "OUTBOUND", "type": "text", "body": "Hola",
                                 "status": "sent", "createdAt": "2026-12-03T17:59:00.000Z" } ] }""",
        )
        val repo = RepositorioRemoto(api, sesion, reloj)

        assertEquals(ResultadoDeEnvio.Enviado, repo.enviarMensaje("c1", "Hola"))

        val mensajes = repo.conversacion("c1").value.mensajes
        assertEquals(listOf("Hoy", "Hola"), mensajes.map { it.texto })
        assertTrue(mensajes.none { it.pendiente })
    }

    @Test
    fun `las visitas se piden de hoy a 30 dias y solo las mias`() = runTest {
        responder(200, """{ "visits": [] }""")
        val repo = RepositorioRemoto(api, sesion, reloj)

        repo.refrescarVisitas()

        val url = servidor.takeRequest().requestUrl!!
        assertEquals("/api/coordinacion/visitas", url.encodedPath)
        // Medianoche del 3 de diciembre en Culiacan es 07:00 UTC; Express decodifica el %3A.
        assertEquals("2026-12-03T07:00:00Z", url.queryParameter("from"))
        assertEquals("2027-01-02T07:00:00Z", url.queryParameter("to"))
        assertEquals("mias", url.queryParameter("scope"))
        assertEquals(EstadoDeCarga.Listo, repo.cargaDeVisitas.value)
    }

    @Test
    fun `la cuenta se queda con lo del login si usuario me falla`() = runTest {
        responder(500)
        val repo = RepositorioRemoto(api, sesion, reloj)

        repo.refrescarCuenta()

        assertEquals("Promotora", repo.cuenta.value?.nombre)
        assertNull(repo.cuenta.value?.telefono)
    }
}
