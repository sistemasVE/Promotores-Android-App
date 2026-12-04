package mx.valeexpress.promotores.ui.acceso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.valeexpress.promotores.datos.remoto.RepositorioAcceso
import mx.valeexpress.promotores.datos.remoto.ResultadoAcceso

/** Cuantos digitos tiene el codigo de la app de autenticacion. */
const val DIGITOS_DEL_CODIGO = 6

/**
 * Lo que la pantalla de acceso muestra.
 *
 * [tempToken] no nulo es el paso del codigo. La contrasena vive aqui solo
 * mientras se escribe: no se guarda en disco ni se manda a ninguna otra parte.
 */
data class EstadoAcceso(
    val correo: String = "",
    val contrasena: String = "",
    val codigo: String = "",
    val tempToken: String? = null,
    val enviando: Boolean = false,
    val error: String? = null,
) {
    val puedeEntrar: Boolean get() = correo.isNotBlank() && contrasena.isNotEmpty() && !enviando
    val puedeValidar: Boolean get() = codigo.length == DIGITOS_DEL_CODIGO && !enviando
}

/**
 * El estado del login. ViewModel para que girar el telefono a mitad del
 * codigo no regrese al correo.
 *
 * Al entrar no navega: guarda la sesion, y la raiz de la app, que la observa,
 * cambia sola a los chats.
 */
class ModeloAcceso(private val acceso: RepositorioAcceso) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoAcceso())
    val estado: StateFlow<EstadoAcceso> = _estado.asStateFlow()

    fun alCambiarCorreo(valor: String) = _estado.update { it.copy(correo = valor, error = null) }

    // Solo un cambio de verdad borra el error: el campo seguro avisa su valor
    // al aparecer, y eso no debe tapar el "tardaste mas de 5 minutos".
    fun alCambiarContrasena(valor: String) = _estado.update {
        if (valor == it.contrasena) it else it.copy(contrasena = valor, error = null)
    }

    fun alCambiarCodigo(valor: String) =
        _estado.update { it.copy(codigo = valor.filter(Char::isDigit).take(DIGITOS_DEL_CODIGO), error = null) }

    fun entrar() {
        val actual = _estado.value
        if (!actual.puedeEntrar) return
        _estado.update { it.copy(enviando = true, error = null) }
        viewModelScope.launch {
            atender(acceso.entrar(actual.correo, actual.contrasena))
        }
    }

    fun validar() {
        val actual = _estado.value
        val temp = actual.tempToken ?: return
        if (!actual.puedeValidar) return
        _estado.update { it.copy(enviando = true, error = null) }
        viewModelScope.launch {
            atender(acceso.validarCodigo(temp, actual.codigo, actual.correo))
        }
    }

    /** Del codigo de regreso al correo y la contrasena. */
    fun volver() = _estado.update { it.copy(tempToken = null, codigo = "", error = null, enviando = false) }

    private fun atender(resultado: ResultadoAcceso) {
        _estado.update { e ->
            when (resultado) {
                // La raiz cambia de pantalla; se limpia la contrasena por si acaso.
                ResultadoAcceso.Entro -> EstadoAcceso(correo = e.correo)
                is ResultadoAcceso.PideCodigo ->
                    e.copy(tempToken = resultado.tempToken, codigo = "", enviando = false, error = null)
                else -> e.copy(
                    enviando = false,
                    error = textoDe(resultado),
                    // Un token temporal vencido ya no sirve: de vuelta a la contrasena.
                    tempToken = if (resultado == ResultadoAcceso.CodigoVencido) null else e.tempToken,
                    codigo = if (resultado == ResultadoAcceso.CodigoMal) "" else e.codigo,
                )
            }
        }
    }
}

/** La frase de cada fallo, en palabras del promotor y diciendo que hacer. */
internal fun textoDe(resultado: ResultadoAcceso): String? = when (resultado) {
    ResultadoAcceso.Entro, is ResultadoAcceso.PideCodigo -> null
    ResultadoAcceso.CredencialesMal -> "El correo o la contrasena no coinciden. Revisalos y vuelve a intentar."
    is ResultadoAcceso.CuentaBloqueada -> resultado.mensaje
    is ResultadoAcceso.CuentaDesactivada -> resultado.mensaje
    ResultadoAcceso.CodigoMal -> "Ese codigo no es. Escribe el que muestra ahora tu app de autenticacion."
    ResultadoAcceso.CodigoVencido -> "Tardaste mas de 5 minutos. Vuelve a escribir tu contrasena."
    is ResultadoAcceso.RolSinAcceso ->
        "Esta app es para promotoria y tu cuenta es de ${resultado.rol}. Usa el portal que te corresponde."
    ResultadoAcceso.SinRed -> "Sin conexion. Revisa tus datos o el wifi y vuelve a intentar."
    is ResultadoAcceso.Fallo -> resultado.mensaje
}
