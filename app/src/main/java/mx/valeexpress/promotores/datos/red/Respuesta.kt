package mx.valeexpress.promotores.datos.red

import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import mx.valeexpress.promotores.datos.remoto.dto.ErrorDto
import retrofit2.Response

/** El codigo de un [Respuesta.Fallo] cuando el servidor contesto algo que la app no sabe leer. */
const val RESPUESTA_ILEGIBLE = -1

/**
 * El resultado de pedirle algo al backend.
 *
 * No es `Result<T>` de Kotlin porque su fallo es un `Throwable`, y aqui los
 * fallos que importan no son excepciones: sin red se reintenta, un 401 manda
 * al login y un 409 de la ventana de WhatsApp se explica. Con `Throwable` los
 * tres serian "algo fallo". Mismo enfoque que Coordinadores.
 */
sealed interface Respuesta<out T> {
    data class Exito<T>(val dato: T) : Respuesta<T>

    /** El token vencio o lo revocaron. El interceptor ya borro la sesion. */
    data object SesionVencida : Respuesta<Nothing>

    /** Sin cobertura, en avion o el servidor no contesta. */
    data object SinRed : Respuesta<Nothing>

    /**
     * El backend respondio un error.
     *
     * [clave] es el `codigo` estable del contrato de errores
     * (`VALID_DATOS_INVALIDOS`, `AUTH_SESION_INVALIDA`...), y [mensaje] el
     * texto para personas que manda el backend, si lo mando.
     */
    data class Fallo(
        val codigoHttp: Int,
        val mensaje: String?,
        val clave: String? = null,
    ) : Respuesta<Nothing>
}

private val jsonDeErrores = Json { ignoreUnknownKeys = true }

/**
 * Convierte una respuesta de Retrofit en [Respuesta].
 *
 * Atrapa `IOException` y no `Exception`: sin red es esperable, pero un
 * NullPointerException del propio codigo es un bug y tiene que verse. La
 * excepcion de serializacion si se atrapa: un contrato que cambio no debe
 * cerrar la app (Coordinadores se cerraba a una pantalla en blanco por eso).
 */
inline fun <T, R> llamar(
    respuesta: () -> Response<T>,
    transformar: (T) -> R,
): Respuesta<R> = try {
    val r = respuesta()
    when {
        r.isSuccessful -> {
            val cuerpo = r.body()
            if (cuerpo == null) Respuesta.Fallo(r.code(), "El servidor respondio vacio") else Respuesta.Exito(transformar(cuerpo))
        }
        r.code() == 401 -> Respuesta.SesionVencida
        else -> falloDe(r)
    }
} catch (e: IOException) {
    Respuesta.SinRed
} catch (e: SerializationException) {
    Respuesta.Fallo(RESPUESTA_ILEGIBLE, null)
}

/** El fallo con lo que traiga el cuerpo de error. El cuerpo se lee una sola vez. */
fun falloDe(respuesta: Response<*>): Respuesta.Fallo {
    val error = errorDe(respuesta)
    return Respuesta.Fallo(respuesta.code(), error?.texto, error?.clave)
}

private fun errorDe(respuesta: Response<*>): ErrorDto? = try {
    respuesta.errorBody()?.string()?.takeIf { it.isNotBlank() }?.let {
        jsonDeErrores.decodeFromString<ErrorDto>(it)
    }
} catch (e: Exception) {
    // Un cuerpo de error ilegible (el 401 no trae cuerpo, un proxy manda HTML)
    // no debe tapar el error de verdad, que es el codigo HTTP.
    null
}

/**
 * La frase que lee el promotor cuando algo falla. Sin tecnicismos y diciendo
 * que hacer, como pide DESIGN.md.
 *
 * El mensaje del backend se usa en los 4xx porque ahi suele decir algo util
 * ("La ventana de 24 horas esta cerrada..."). En los 5xx no: ahi trae detalle
 * interno que al promotor no le sirve.
 */
fun Respuesta<*>.textoDeError(): String = when (this) {
    is Respuesta.Exito -> ""
    Respuesta.SinRed -> "Sin conexion. Revisa tus datos o el wifi y vuelve a intentar."
    Respuesta.SesionVencida -> "Tu sesion vencio. Vuelve a entrar."
    is Respuesta.Fallo -> when {
        codigoHttp == RESPUESTA_ILEGIBLE ->
            "La respuesta del servidor no se pudo leer. Actualiza la app o avisa a sistemas."
        codigoHttp >= 500 -> "El servidor tuvo un problema. Intenta en un momento."
        codigoHttp == 403 -> mensaje ?: "Tu cuenta no tiene permiso para ver esto."
        codigoHttp == 404 -> mensaje ?: "Esto ya no esta disponible."
        codigoHttp == 429 -> "Demasiados intentos seguidos. Espera un momento."
        else -> mensaje ?: "No se pudo completar ($codigoHttp)."
    }
}
