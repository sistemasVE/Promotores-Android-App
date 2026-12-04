package mx.valeexpress.promotores.ui.acceso

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import mx.valeexpress.promotores.datos.remoto.RepositorioAcceso
import mx.valeexpress.promotores.ui.Espacio

/** Rotulo del boton de entrar. Lo busca tambien el recorrido del perfil base. */
const val TEXTO_ENTRAR = "Iniciar sesion"

/**
 * Entrar a la app con la cuenta de ValeExpress: correo y contrasena, y el
 * codigo de 6 digitos si la cuenta tiene segundo factor.
 *
 * Una columna, campos a ancho completo y el error debajo del campo, como
 * pide DESIGN.md para los formularios. Sin registro ni "olvide mi
 * contrasena": las cuentas las da de alta direccion y el restablecimiento
 * vive en el portal.
 */
@Composable
fun PantallaAcceso(acceso: RepositorioAcceso) {
    val modelo: ModeloAcceso = viewModel(factory = viewModelFactory { initializer { ModeloAcceso(acceso) } })
    val estado by modelo.estado.collectAsStateWithLifecycle()

    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Espacio.xl, vertical = Espacio.xxl),
                verticalArrangement = Arrangement.spacedBy(Espacio.l),
            ) {
                if (estado.tempToken == null) {
                    PasoCredenciales(estado, modelo)
                } else {
                    PasoCodigo(estado, modelo)
                }
            }
        }
    }
}

@Composable
private fun Encabezado(titulo: String, detalle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = detalle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PasoCredenciales(estado: EstadoAcceso, modelo: ModeloAcceso) {
    var verContrasena by rememberSaveable { mutableStateOf(false) }

    Encabezado("Promotores VE", "Entra con tu cuenta de ValeExpress.")

    OutlinedTextField(
        value = estado.correo,
        onValueChange = modelo::alCambiarCorreo,
        label = { Text("Correo") },
        singleLine = true,
        enabled = !estado.enviando,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.EmailAddress },
    )
    // El campo seguro de M3 (no OutlinedTextField con VisualTransformation, que
    // esta deprecado). Su estado vive aqui y se copia al modelo; arranca con lo
    // que ya tenia el modelo para sobrevivir al giro del telefono.
    val campoContrasena = remember { TextFieldState(estado.contrasena) }
    LaunchedEffect(campoContrasena) {
        snapshotFlow { campoContrasena.text.toString() }.collect(modelo::alCambiarContrasena)
    }
    OutlinedSecureTextField(
        state = campoContrasena,
        label = { Text("Contraseña") },
        enabled = !estado.enviando,
        isError = estado.error != null,
        supportingText = estado.error?.let { { Text(it) } },
        textObfuscationMode = if (verContrasena) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction = { modelo.entrar() },
        trailingIcon = {
            IconButton(onClick = { verContrasena = !verContrasena }) {
                Icon(
                    imageVector = if (verContrasena) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (verContrasena) "Ocultar contraseña" else "Ver contraseña",
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.Password },
    )
    BotonPrincipal(TEXTO_ENTRAR, habilitado = estado.puedeEntrar, cargando = estado.enviando, alPulsar = modelo::entrar)
}

@Composable
private fun PasoCodigo(estado: EstadoAcceso, modelo: ModeloAcceso) {
    Encabezado(
        "Codigo de verificacion",
        "Escribe los $DIGITOS_DEL_CODIGO digitos que muestra tu app de autenticacion.",
    )
    OutlinedTextField(
        value = estado.codigo,
        onValueChange = modelo::alCambiarCodigo,
        label = { Text("Codigo") },
        singleLine = true,
        enabled = !estado.enviando,
        isError = estado.error != null,
        supportingText = estado.error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { modelo.validar() }),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.SmsOtpCode },
    )
    BotonPrincipal("Validar", habilitado = estado.puedeValidar, cargando = estado.enviando, alPulsar = modelo::validar)
    TextButton(onClick = modelo::volver, enabled = !estado.enviando, modifier = Modifier.fillMaxWidth()) {
        Text("Volver al correo")
    }
}

/**
 * El boton no cambia de tamano mientras carga (DESIGN.md, Feedback): el
 * indicador ocupa el lugar del texto.
 */
@Composable
private fun BotonPrincipal(texto: String, habilitado: Boolean, cargando: Boolean, alPulsar: () -> Unit) {
    Button(
        onClick = alPulsar,
        enabled = habilitado,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = LocalContentColor.current,
            )
        } else {
            Text(texto)
        }
    }
}
