package mx.valeexpress.promotores.ui.pantallas.buro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import mx.valeexpress.promotores.datos.Prospecto
import mx.valeexpress.promotores.datos.oSinCapturar
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.componentes.CampoDeFicha
import mx.valeexpress.promotores.ui.componentes.Casilla
import mx.valeexpress.promotores.ui.componentes.CasillaConEnlace
import mx.valeexpress.promotores.ui.componentes.Tarjeta

/** La leyenda de terminos se parte para que el enlace viva dentro del texto. */
private const val TERMINOS_ANTES = "Acepto los "
private const val TERMINOS_ENLACE = "terminos y condiciones"
private const val TERMINOS_DESPUES =
    " y que ValeExpress me contacte por medios electronicos, incluido el NIP que " +
        "llega por mensaje."

private const val LEYENDA_BURO =
    "Autorizo a ValeExpress S.A. de C.V. a consultar mi historial crediticio en " +
        "las Sociedades de Informacion Crediticia. La autorizacion dura un ano."

/**
 * Cuarto paso: los datos y las dos autorizaciones.
 *
 * Lo que salio del OCR de la INE no se edita, va en solo lectura y con la
 * marca de su origen: un dato leido de la credencial no deberia poder
 * corregirse a mano sin dejar rastro. El domicilio y el telefono si, porque
 * el de la INE suele estar viejo.
 */
@Composable
fun PasoDatos(
    prospecto: Prospecto,
    alEnviarNip: () -> Unit,
    alVerTerminos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var codigoPostal by remember { mutableStateOf("80145") }
    var colonia by remember { mutableStateOf(prospecto.domicilio?.colonia.orEmpty()) }
    var calle by remember { mutableStateOf(prospecto.domicilio?.calle.orEmpty()) }
    var numero by remember { mutableStateOf(prospecto.domicilio?.numero.orEmpty()) }
    var telefono by remember { mutableStateOf(prospecto.telefono) }
    var aceptaTerminos by remember { mutableStateOf(false) }
    var autorizaBuro by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espacio.l),
            verticalArrangement = Arrangement.spacedBy(Espacio.l),
        ) {
            Tarjeta(titulo = "Identidad") {
                CampoDeLaIne("Nombre(s)", prospecto.nombres)
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
                    CampoDeLaIne("Apellido paterno", prospecto.apellidoPaterno, Modifier.weight(1f))
                    CampoDeLaIne("Apellido materno", prospecto.apellidoMaterno, Modifier.weight(1f))
                }
                CampoDeLaIne("CURP", prospecto.curp.oSinCapturar())
            }

            Tarjeta(titulo = "Domicilio") {
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
                    CampoEditable("Codigo postal", codigoPostal, { codigoPostal = it }, Modifier.weight(1f))
                    CampoEditable("Colonia", colonia, { colonia = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
                    CampoEditable("Calle", calle, { calle = it }, Modifier.weight(2f))
                    CampoEditable("Numero", numero, { numero = it }, Modifier.weight(1f))
                }
                CampoEditable("Telefono", telefono, { telefono = it })
            }

            Tarjeta(titulo = "Permisos") {
                CasillaConEnlace(
                    marcada = aceptaTerminos,
                    alCambiar = { aceptaTerminos = it },
                    antesDelEnlace = TERMINOS_ANTES,
                    textoDelEnlace = TERMINOS_ENLACE,
                    despuesDelEnlace = TERMINOS_DESPUES,
                    alAbrirEnlace = alVerTerminos,
                )
                Casilla(autorizaBuro, { autorizaBuro = it }, LEYENDA_BURO)
            }
        }

        // El pie lleva fondo propio: sin el, el formulario que sigue abajo
        // se transparenta detras del boton y parece parte de el.
        Surface(color = MaterialTheme.colorScheme.surface) {
            Button(
                onClick = alEnviarNip,
                enabled = aceptaTerminos && autorizaBuro,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Espacio.l, vertical = Espacio.m),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                Text(text = "Enviar NIP por mensaje", modifier = Modifier.padding(start = Espacio.s))
            }
        }
    }
}

@Composable
private fun CampoDeLaIne(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Row(
            modifier = Modifier.padding(Espacio.m),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CampoDeFicha(etiqueta, valor, Modifier.weight(1f))
            Text(
                text = "INE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun CampoEditable(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}
