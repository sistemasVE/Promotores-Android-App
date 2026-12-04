package mx.valeexpress.promotores.datos.remoto

import kotlinx.serialization.json.JsonElement
import mx.valeexpress.promotores.datos.remoto.dto.DetalleDeSolicitudDto
import mx.valeexpress.promotores.datos.remoto.dto.HiloDto
import mx.valeexpress.promotores.datos.remoto.dto.ListaDeConversacionesDto
import mx.valeexpress.promotores.datos.remoto.dto.ListaDeVisitasDto
import mx.valeexpress.promotores.datos.remoto.dto.PeticionLogin
import mx.valeexpress.promotores.datos.remoto.dto.PeticionMensaje
import mx.valeexpress.promotores.datos.remoto.dto.PeticionValidar2fa
import mx.valeexpress.promotores.datos.remoto.dto.RespuestaLogin
import mx.valeexpress.promotores.datos.remoto.dto.SolicitudDto
import mx.valeexpress.promotores.datos.remoto.dto.UsuarioDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Lo que la app le pide a la API de ValeExpress. Son los mismos endpoints que
 * usa el portal web de promotores (`apps/promotores`); ninguno es exclusivo
 * de la app.
 *
 * Las rutas van sin `/` inicial: la base termina en `/` y Retrofit resuelve
 * relativo a ella.
 *
 * `Response<T>` y no `T` directo: un 4xx no es una excepcion, es un caso que
 * la pantalla atiende, y lo traduce `llamar`.
 */
interface ApiPromotores {

    @POST("api/login")
    suspend fun entrar(@Body peticion: PeticionLogin): Response<RespuestaLogin>

    @POST("api/2fa/validate")
    suspend fun validar2fa(@Body peticion: PeticionValidar2fa): Response<RespuestaLogin>

    @GET("api/usuario/me")
    suspend fun yo(): Response<UsuarioDto>

    @GET("api/whatsapp/conversaciones")
    suspend fun conversaciones(@Query("limit") limite: Int = 30): Response<ListaDeConversacionesDto>

    @GET("api/whatsapp/conversaciones/{id}")
    suspend fun conversacion(
        @Path("id") id: String,
        @Query("limit") limite: Int = 100,
    ): Response<HiloDto>

    /** Responde `{ success, actualizados }`; a la app solo le importa que fue 2xx. */
    @PATCH("api/whatsapp/conversaciones/{id}/leido")
    suspend fun marcarLeido(@Path("id") id: String): Response<JsonElement>

    /** 201 `{ success, providerMessageId }`; 409 ventana cerrada, 403 ARCO, 404 ajeno. */
    @POST("api/whatsapp/conversaciones/{id}/mensajes")
    suspend fun enviarMensaje(
        @Path("id") id: String,
        @Body peticion: PeticionMensaje,
    ): Response<JsonElement>

    /** `TODOS` es una columna del pipeline de promotoria, no un estado. */
    @GET("api/applications/status/TODOS")
    suspend fun prospectos(): Response<List<SolicitudDto>>

    @GET("api/solicitud/{id}/detalle-completo")
    suspend fun detalle(@Path("id") id: String): Response<DetalleDeSolicitudDto>

    /** `from` y `to` en ISO; `scope=mias` porque al promotor solo le tocan las suyas. */
    @GET("api/coordinacion/visitas")
    suspend fun visitas(
        @Query("from") desde: String,
        @Query("to") hasta: String,
        @Query("scope") alcance: String = "mias",
    ): Response<ListaDeVisitasDto>
}
