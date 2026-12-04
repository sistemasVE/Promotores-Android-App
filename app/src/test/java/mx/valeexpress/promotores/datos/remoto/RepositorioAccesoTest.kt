package mx.valeexpress.promotores.datos.remoto

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import mx.valeexpress.promotores.datos.red.ClienteDeApi
import mx.valeexpress.promotores.datos.sesion.SesionEnMemoria
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * El login contra respuestas con la forma de `auth.controller.ts`. Las
 * credenciales son de mentira: ninguna prueba toca un servidor real.
 */
class RepositorioAccesoTest {

    private lateinit var servidor: MockWebServer
    private lateinit var sesion: SesionEnMemoria
    private lateinit var acceso: RepositorioAcceso

    @Before
    fun levantar() {
        servidor = MockWebServer()
        servidor.start()
        sesion = SesionEnMemoria()
        val api = ClienteDeApi.crear(servidor.url("/").toString(), sesion, CoroutineScope(Dispatchers.Unconfined), bitacora = false)
        acceso = RepositorioAcceso(api, sesion)
    }

    @After
    fun apagar() {
        servidor.shutdown()
    }

    private fun responder(codigo: Int, cuerpo: String) {
        servidor.enqueue(MockResponse().setResponseCode(codigo).setHeader("Content-Type", "application/json").setBody(cuerpo))
    }

    private fun loginExitoso(rol: String) = """
        { "mensaje": "Login Exitoso", "token": "jwt-de-prueba",
          "usuario": { "id": "u-1", "name": "Promotora", "nombre": "Promotora", "rol": "$rol", "role_id": 5, "fotoPerfil": null } }
    """.trimIndent()

    @Test
    fun `un promotor entra y queda guardada su sesion`() = runTest {
        responder(200, loginExitoso("Promotor"))

        assertEquals(ResultadoAcceso.Entro, acceso.entrar(" promotora@example.com ", "clave-de-prueba"))

        assertEquals("jwt-de-prueba", sesion.tokenActual())
        val usuario = sesion.usuario.first()!!
        assertEquals("Promotora", usuario.nombre)
        assertEquals("promotora@example.com", usuario.correo)
        assertEquals("""{"email":"promotora@example.com","password":"clave-de-prueba"}""", servidor.takeRequest().body.readUtf8())
    }

    @Test
    fun `un rol de mesa no entra y no se guarda su token`() = runTest {
        responder(200, loginExitoso("Analista_Mesa"))

        assertEquals(ResultadoAcceso.RolSinAcceso("Analista_Mesa"), acceso.entrar("x@example.com", "clave"))

        assertNull(sesion.tokenActual())
    }

    @Test
    fun `los roles son los de la seccion de promotoria del portal`() {
        listOf("Promotor", "PROMOTOR", "Gerente_Promotor", "SUPER_ADMIN", "Coordinador", "Tesoreria", "Director")
            .forEach { assertTrue(it, rolEntraAPromotoria(it)) }
        listOf("Analista_Mesa", "Gerente_Mesa", "SIN_ROL_ASIGNADO", "", null)
            .forEach { assertFalse("$it", rolEntraAPromotoria(it)) }
    }

    @Test
    fun `credenciales malas, cuenta bloqueada y desactivada son casos distintos`() = runTest {
        responder(401, """{ "error": "Credenciales inválidas", "codigo": "AUTH_NO_AUTENTICADO", "reintentable": false }""")
        responder(423, """{ "error": "Cuenta bloqueada temporalmente por múltiples intentos fallidos. Intenta más tarde.", "codigo": "BLOQUEADO" }""")
        responder(403, """{ "error": "Tu cuenta está desactivada. Contacta al administrador.", "codigo": "AUTH_SIN_PERMISO" }""")

        assertEquals(ResultadoAcceso.CredencialesMal, acceso.entrar("x@example.com", "mala"))
        val bloqueada = acceso.entrar("x@example.com", "mala")
        assertTrue(bloqueada is ResultadoAcceso.CuentaBloqueada && bloqueada.mensaje.startsWith("Cuenta bloqueada"))
        val desactivada = acceso.entrar("x@example.com", "buena")
        assertTrue(desactivada is ResultadoAcceso.CuentaDesactivada && desactivada.mensaje.contains("desactivada"))
        assertNull(sesion.tokenActual())
    }

    @Test
    fun `con 2FA pide el codigo y lo valida con el token temporal`() = runTest {
        responder(200, """{ "mensaje": "Requiere 2FA", "require_2fa": true, "temp_token": "temporal-de-prueba" }""")
        responder(200, loginExitoso("Promotor").replace("Login Exitoso", "Login 2FA Exitoso"))

        val primero = acceso.entrar("x@example.com", "clave")
        assertEquals(ResultadoAcceso.PideCodigo("temporal-de-prueba"), primero)
        assertNull(sesion.tokenActual())

        assertEquals(ResultadoAcceso.Entro, acceso.validarCodigo("temporal-de-prueba", "123456", "x@example.com"))
        servidor.takeRequest()
        assertEquals("""{"temp_token":"temporal-de-prueba","token":"123456"}""", servidor.takeRequest().body.readUtf8())
        assertEquals("jwt-de-prueba", sesion.tokenActual())
    }

    @Test
    fun `un codigo malo y un token temporal vencido se distinguen`() = runTest {
        responder(401, """{ "error": "Código 2FA inválido", "codigo": "AUTH_NO_AUTENTICADO" }""")
        responder(401, """{ "error": "jwt expired", "codigo": "AUTH_SESION_INVALIDA", "reintentable": false }""")

        assertEquals(ResultadoAcceso.CodigoMal, acceso.validarCodigo("t", "000000", "x@example.com"))
        assertEquals(ResultadoAcceso.CodigoVencido, acceso.validarCodigo("t", "000000", "x@example.com"))
    }

    @Test
    fun `sin red lo dice`() = runTest {
        servidor.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        servidor.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

        assertEquals(ResultadoAcceso.SinRed, acceso.entrar("x@example.com", "clave"))
    }
}
