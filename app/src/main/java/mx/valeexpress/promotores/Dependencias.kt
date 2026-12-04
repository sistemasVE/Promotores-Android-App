package mx.valeexpress.promotores

import android.app.Application
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import mx.valeexpress.promotores.datos.red.ClienteDeApi
import mx.valeexpress.promotores.datos.remoto.ApiPromotores
import mx.valeexpress.promotores.datos.remoto.RepositorioAcceso
import mx.valeexpress.promotores.datos.remoto.RepositorioRemoto
import mx.valeexpress.promotores.datos.sesion.Sesion
import mx.valeexpress.promotores.datos.sesion.SesionEnDataStore

/**
 * Las piezas de la app, armadas a mano y una sola vez.
 *
 * Sin Hilt: son una sesion, un cliente de red y dos repositorios. Un marco de
 * inyeccion para eso pesa mas en el arranque y en el build que lo que ahorra.
 * Las pruebas de recorrido no pasan por aqui: montan [ui.AppPromotores] con el
 * repositorio en memoria.
 */
class Dependencias(contexto: Context) {

    /** Vive lo que vive el proceso: aqui corre el cierre de sesion de un 401. */
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val sesion: Sesion = SesionEnDataStore(contexto)

    // Perezoso: el cliente de red (su pool, su TLS) se arma la primera vez que
    // se pide algo, no al abrir la app sin sesion.
    private val api: ApiPromotores by lazy {
        ClienteDeApi.crear(
            urlBase = BuildConfig.API_BASE_URL,
            sesion = sesion,
            alcance = alcance,
            bitacora = BuildConfig.DEBUG,
        )
    }

    val acceso: RepositorioAcceso by lazy { RepositorioAcceso(api, sesion) }

    val repositorio: RepositorioRemoto by lazy { RepositorioRemoto(api, sesion) }
}

/** La aplicacion: solo guarda las [Dependencias]. */
class AplicacionPromotores : Application() {
    val dependencias: Dependencias by lazy { Dependencias(this) }
}
