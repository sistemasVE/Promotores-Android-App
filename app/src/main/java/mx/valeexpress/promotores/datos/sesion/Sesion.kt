package mx.valeexpress.promotores.datos.sesion

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Quien entro, tal como lo dijo el login. */
data class UsuarioDeSesion(
    val nombre: String,
    val rol: String,
    val correo: String,
)

/**
 * La sesion del promotor: el token y quien es.
 *
 * Es una interfaz para que las pruebas de la JVM usen [SesionEnMemoria] sin
 * DataStore ni Android.
 */
interface Sesion {
    /** Quien tiene la sesion, o null si no hay. */
    val usuario: Flow<UsuarioDeSesion?>

    suspend fun tokenActual(): String?

    suspend fun guardar(token: String, usuario: UsuarioDeSesion)

    /**
     * La llaman el boton de Cuenta y el interceptor al recibir un 401: un
     * token vencido y uno revocado son lo mismo para el promotor.
     */
    suspend fun cerrar()
}

private val Context.almacenDeSesion by preferencesDataStore(name = "sesion")

/**
 * La sesion en DataStore, como Coordinadores.
 *
 * El token no se cifra, y es a proposito: vive en el almacenamiento privado
 * de la app, dura un dia, y `EncryptedSharedPreferences` esta deprecado sin
 * sustituto estable. En un telefono rooteado la clave de cifrado viviria en
 * el mismo telefono. La contrasena nunca se guarda: se usa una vez y se
 * descarta.
 */
class SesionEnDataStore(contexto: Context) : Sesion {

    private val almacen = contexto.applicationContext.almacenDeSesion

    private val claveToken = stringPreferencesKey("token")
    private val claveNombre = stringPreferencesKey("nombre")
    private val claveRol = stringPreferencesKey("rol")
    private val claveCorreo = stringPreferencesKey("correo")

    // Una version del formato: si algun dia cambia lo que se guarda, se sabe
    // que leer sin adivinar por los campos presentes.
    private val claveVersion = intPreferencesKey("version")

    // Un disco ilegible se trata como "sin sesion": peor seria una app que no
    // arranca. El promotor vuelve a entrar y se reescribe.
    private val datos: Flow<Preferences> = almacen.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    override val usuario: Flow<UsuarioDeSesion?> = datos.map { p ->
        if (p[claveToken].isNullOrBlank()) {
            null
        } else {
            UsuarioDeSesion(
                nombre = p[claveNombre].orEmpty(),
                rol = p[claveRol].orEmpty(),
                correo = p[claveCorreo].orEmpty(),
            )
        }
    }

    // DataStore responde de memoria despues de la primera lectura: pedirlo en
    // cada peticion no toca el disco.
    override suspend fun tokenActual(): String? = datos.first()[claveToken]

    override suspend fun guardar(token: String, usuario: UsuarioDeSesion) {
        almacen.edit {
            it[claveToken] = token
            it[claveNombre] = usuario.nombre
            it[claveRol] = usuario.rol
            it[claveCorreo] = usuario.correo
            it[claveVersion] = 1
        }
    }

    override suspend fun cerrar() {
        almacen.edit { it.clear() }
    }
}

/** Sesion sin disco: para pruebas y para correr la app sin backend. */
class SesionEnMemoria(token: String? = null, usuario: UsuarioDeSesion? = null) : Sesion {
    private val estado = MutableStateFlow(token?.let { it to usuario })

    override val usuario: Flow<UsuarioDeSesion?> = estado.asStateFlow().map { it?.second }

    override suspend fun tokenActual(): String? = estado.value?.first

    override suspend fun guardar(token: String, usuario: UsuarioDeSesion) {
        estado.value = token to usuario
    }

    override suspend fun cerrar() {
        estado.value = null
    }
}
