package mx.valeexpress.promotores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import mx.valeexpress.promotores.ui.RaizPromotores
import mx.valeexpress.promotores.ui.theme.PromotoresTheme

/**
 * Unica Activity de la app.
 *
 * Todo lo demas es Compose: [RaizPromotores] decide entre el login y la app,
 * y el tema vive en [PromotoresTheme]. Edge to edge porque la pildora de
 * navegacion flota sobre el contenido y las listas pasan por debajo de la
 * barra de estado.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val dependencias = (application as AplicacionPromotores).dependencias
        setContent {
            PromotoresTheme {
                RaizPromotores(dependencias)
            }
        }
    }
}
