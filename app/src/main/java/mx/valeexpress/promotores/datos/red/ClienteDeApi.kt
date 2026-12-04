package mx.valeexpress.promotores.datos.red

import android.util.Log
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import mx.valeexpress.promotores.datos.remoto.ApiPromotores
import mx.valeexpress.promotores.datos.sesion.Sesion
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okio.Buffer
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * La plomeria de red, armada a mano: la app no usa Hilt y para un cliente y
 * una API no hace falta.
 *
 * Tres decisiones, las mismas que Coordinadores:
 *
 * 1. Lectura tolerante. El backend agrega campos sin avisar y omite los nulos
 *    en unas respuestas y no en otras; ninguna de las dos cosas debe tumbar
 *    una pantalla.
 * 2. Tiempos de 30 s y no los 10 s por defecto: en la calle con datos
 *    moviles, 10 s cancela peticiones que habrian llegado.
 * 3. El 401 cierra la sesion desde el interceptor. El token dura un dia y no
 *    hay refresh: vence a media jornada, y si cada pantalla tuviera que
 *    detectarlo, la que se olvidara dejaria al promotor ante una lista vacia.
 */
object ClienteDeApi {

    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    /** Rutas que no llevan token y cuyo 401 significa otra cosa (credenciales, codigo). */
    internal fun esRutaDeAcceso(ruta: String): Boolean =
        ruta.endsWith("/api/login") || ruta.contains("/api/2fa/")

    /**
     * @param alcance donde corre el cierre de sesion que dispara un 401; vive
     *   lo que vive la app.
     * @param bitacora escribe peticiones y respuestas en logcat. Solo en debug.
     */
    fun crear(
        urlBase: String,
        sesion: Sesion,
        alcance: CoroutineScope,
        bitacora: Boolean,
    ): ApiPromotores {
        val cliente = OkHttpClient.Builder()
            .addInterceptor(interceptorDeToken(sesion))
            .addInterceptor(interceptorDeCaducidad(sesion, alcance))
            .apply { if (bitacora) addInterceptor(interceptorDeBitacora()) }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            // Reintenta al cambiar de red (wifi a datos), que en campo pasa
            // varias veces al dia.
            .retryOnConnectionFailure(true)
            .build()
        return Retrofit.Builder()
            // Sin la barra final, Retrofit descarta el ultimo segmento de la base.
            .baseUrl(urlBase.trimEnd('/') + "/")
            .client(cliente)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiPromotores::class.java)
    }

    /**
     * Pone el `Authorization: Bearer` en cada peticion menos en las de acceso:
     * ahi no hay token todavia, y mandar uno vencido al login no ayuda.
     *
     * `runBlocking` es correcto aqui: el interceptor corre en un hilo de
     * OkHttp, nunca en el principal.
     */
    internal fun interceptorDeToken(sesion: Sesion) = Interceptor { cadena ->
        val original = cadena.request()
        if (esRutaDeAcceso(original.url.encodedPath)) return@Interceptor cadena.proceed(original)
        val token = runBlocking { sesion.tokenActual() }
        val peticion = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        }
        cadena.proceed(peticion)
    }

    /**
     * Un 401 fuera del acceso borra la sesion, y la raiz de la app, que la
     * observa, regresa al login. No se reintenta: no hay refresh token.
     */
    internal fun interceptorDeCaducidad(sesion: Sesion, alcance: CoroutineScope) = Interceptor { cadena ->
        val respuesta = cadena.proceed(cadena.request())
        if (respuesta.code == 401 && !esRutaDeAcceso(cadena.request().url.encodedPath)) {
            alcance.launch { sesion.cerrar() }
        }
        respuesta
    }

    /**
     * La bitacora de depuracion: metodo, ruta, codigo, tiempo y los cuerpos.
     *
     * Nunca escribe cabeceras (ahi va el token) ni los cuerpos de las rutas de
     * acceso (la contrasena va en la peticion y el token en la respuesta). Lo
     * que si escribe trae datos de prospectos: por eso solo existe en debug.
     */
    private fun interceptorDeBitacora() = Interceptor { cadena ->
        val peticion = cadena.request()
        val ruta = peticion.url.encodedPath
        val acceso = esRutaDeAcceso(ruta)
        val cuerpoEnviado = if (acceso) {
            "(oculto)"
        } else {
            peticion.body?.let { b -> Buffer().also { b.writeTo(it) }.readUtf8().take(MAXIMO_EN_BITACORA) }.orEmpty()
        }
        Log.d(ETIQUETA, "--> ${peticion.method} ${peticion.url.encodedPath}?${peticion.url.encodedQuery.orEmpty()} $cuerpoEnviado")
        val inicio = System.nanoTime()
        val respuesta = cadena.proceed(peticion)
        val ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio)
        val cuerpoRecibido = if (acceso) "(oculto)" else respuesta.peekBody(MAXIMO_EN_BITACORA.toLong()).string()
        Log.d(ETIQUETA, "<-- ${respuesta.code} $ruta (${ms} ms) $cuerpoRecibido")
        respuesta
    }

    private const val ETIQUETA = "PromotoresRed"
    private const val MAXIMO_EN_BITACORA = 4_000
}
