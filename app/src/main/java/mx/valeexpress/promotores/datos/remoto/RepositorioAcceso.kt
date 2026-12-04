package mx.valeexpress.promotores.datos.remoto

import java.io.IOException
import kotlinx.serialization.SerializationException
import mx.valeexpress.promotores.datos.red.falloDe
import mx.valeexpress.promotores.datos.remoto.dto.PeticionLogin
import mx.valeexpress.promotores.datos.remoto.dto.PeticionValidar2fa
import mx.valeexpress.promotores.datos.remoto.dto.RespuestaLogin
import mx.valeexpress.promotores.datos.sesion.Sesion
import mx.valeexpress.promotores.datos.sesion.UsuarioDeSesion

/** Lo que paso al intentar entrar. Cada caso es una frase distinta en la pantalla. */
sealed interface ResultadoAcceso {
    data object Entro : ResultadoAcceso

    /** La cuenta tiene 2FA: hay que pedir el codigo y validarlo con [tempToken]. */
    data class PideCodigo(val tempToken: String) : ResultadoAcceso

    data object CredencialesMal : ResultadoAcceso

    /** 423: cinco intentos fallidos. [mensaje] es el del backend. */
    data class CuentaBloqueada(val mensaje: String) : ResultadoAcceso

    /** 403 del login: la cuenta esta desactivada. */
    data class CuentaDesactivada(val mensaje: String) : ResultadoAcceso

    data object CodigoMal : ResultadoAcceso

    /** El `temp_token` dura 5 minutos: hay que volver a escribir la contrasena. */
    data object CodigoVencido : ResultadoAcceso

    /** Entro bien, pero su rol no es de promotoria. No se guarda la sesion. */
    data class RolSinAcceso(val rol: String) : ResultadoAcceso

    data object SinRed : ResultadoAcceso

    data class Fallo(val mensaje: String) : ResultadoAcceso
}

/**
 * La entrada a la app: login, segundo factor y salida.
 *
 * Los codigos son los de `auth.controller.ts`: 401 credenciales, 423 cuenta
 * bloqueada, 403 desactivada. En `/2fa/validate` el 401 es codigo incorrecto,
 * salvo que el codigo del error sea `AUTH_SESION_INVALIDA`: ahi lo que vencio
 * es el token temporal de 5 minutos.
 */
class RepositorioAcceso(
    private val api: ApiPromotores,
    private val sesion: Sesion,
) {

    suspend fun entrar(correo: String, contrasena: String): ResultadoAcceso = conRed {
        val r = api.entrar(PeticionLogin(correo.trim(), contrasena))
        when {
            r.isSuccessful -> {
                val cuerpo = r.body() ?: return@conRed ResultadoAcceso.Fallo("El servidor respondio vacio.")
                if (cuerpo.require2fa) {
                    cuerpo.tempToken?.let { ResultadoAcceso.PideCodigo(it) }
                        ?: ResultadoAcceso.Fallo("El servidor pidio un codigo pero no mando con que validarlo.")
                } else {
                    guardarSiPuedeEntrar(cuerpo, correo.trim())
                }
            }
            r.code() == 401 -> ResultadoAcceso.CredencialesMal
            r.code() == 423 -> ResultadoAcceso.CuentaBloqueada(
                falloDe(r).mensaje ?: "Tu cuenta esta bloqueada por intentos fallidos. Intenta mas tarde.",
            )
            r.code() == 403 -> ResultadoAcceso.CuentaDesactivada(
                falloDe(r).mensaje ?: "Tu cuenta esta desactivada. Habla con tu gerente.",
            )
            r.code() == 429 -> ResultadoAcceso.Fallo("Demasiados intentos seguidos. Espera unos minutos.")
            r.code() >= 500 -> ResultadoAcceso.Fallo("El servidor tuvo un problema. Intenta en un momento.")
            else -> ResultadoAcceso.Fallo(falloDe(r).mensaje ?: "No se pudo entrar (${r.code()}).")
        }
    }

    suspend fun validarCodigo(tempToken: String, codigo: String, correo: String): ResultadoAcceso = conRed {
        val r = api.validar2fa(PeticionValidar2fa(tempToken, codigo.trim()))
        when {
            r.isSuccessful -> {
                val cuerpo = r.body() ?: return@conRed ResultadoAcceso.Fallo("El servidor respondio vacio.")
                guardarSiPuedeEntrar(cuerpo, correo.trim())
            }
            r.code() == 401 ->
                if (falloDe(r).clave == "AUTH_SESION_INVALIDA") ResultadoAcceso.CodigoVencido else ResultadoAcceso.CodigoMal
            r.code() >= 500 -> ResultadoAcceso.Fallo("El servidor tuvo un problema. Intenta en un momento.")
            else -> ResultadoAcceso.Fallo(falloDe(r).mensaje ?: "No se pudo validar el codigo (${r.code()}).")
        }
    }

    /** Cerrar sesion: la raiz de la app, que observa la sesion, regresa al login. */
    suspend fun salir() = sesion.cerrar()

    /**
     * Se comprueba el rol aqui y no tres pantallas despues: un analista de
     * mesa que entre a esta app ve "esta app es de promotoria" y no una lista
     * vacia que parece falla de red. El backend protege cada endpoint igual.
     *
     * Si no puede entrar NO se guarda el token: la app quedaria "dentro" con
     * un usuario que no puede ver nada.
     */
    private suspend fun guardarSiPuedeEntrar(cuerpo: RespuestaLogin, correo: String): ResultadoAcceso {
        val token = cuerpo.token ?: return ResultadoAcceso.Fallo("El servidor no mando la sesion.")
        val usuario = cuerpo.usuario
        val rol = usuario?.rol.orEmpty()
        if (!rolEntraAPromotoria(rol)) return ResultadoAcceso.RolSinAcceso(rol.ifBlank { "sin rol" })
        sesion.guardar(
            token,
            UsuarioDeSesion(
                nombre = (usuario?.nombre ?: usuario?.name).orEmpty(),
                rol = rol,
                correo = correo,
            ),
        )
        return ResultadoAcceso.Entro
    }

    private inline fun conRed(bloque: () -> ResultadoAcceso): ResultadoAcceso = try {
        bloque()
    } catch (e: IOException) {
        ResultadoAcceso.SinRed
    } catch (e: SerializationException) {
        ResultadoAcceso.Fallo("La respuesta del servidor no se pudo leer. Actualiza la app o avisa a sistemas.")
    }
}

/**
 * Los roles que ven la seccion de promotoria en el portal web: el mismo
 * criterio que `ROLES_POR_SECCION.promotoria` en
 * `apps/promotores/src/shared/lib/portalSecciones.ts` (gerencia y direccion,
 * Promotor, y Coordinador y Tesoreria mientras dure el corte de COOR-502).
 *
 * Por nombre y no por `role_id`, como el portal: el token trae el nombre. Sin
 * distinguir mayusculas, porque el catalogo ha tenido "Promotor" y "PROMOTOR"
 * segun el ambiente.
 */
internal val ROLES_DE_PROMOTORIA = setOf(
    "super_admin",
    "director",
    "operativo_corporativo",
    "gerente_coordinacion",
    "gerente_promotor",
    "promotor",
    "coordinador",
    "tesoreria",
)

internal fun rolEntraAPromotoria(rol: String?): Boolean =
    rol != null && rol.trim().lowercase() in ROLES_DE_PROMOTORIA
