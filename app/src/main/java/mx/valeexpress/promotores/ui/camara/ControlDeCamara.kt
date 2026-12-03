package mx.valeexpress.promotores.ui.camara

import android.content.Context
import android.net.Uri
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executor

/**
 * La camara trasera lista para fotografiar una credencial.
 *
 * Expone lo justo: la peticion de superficie que pinta el visor y la orden
 * de disparar. La pantalla no sabe nada de CameraX, asi que cambiar de
 * libreria manana no obliga a tocar el dibujo.
 */
class ControlDeCamara internal constructor(
    private val contexto: Context,
    private val ejecutor: Executor,
) {
    private var captura: ImageCapture? = null
    private var proveedor: ProcessCameraProvider? = null
    private var vistaPrevia: Preview? = null

    /**
     * La camara ya esta enlazada y puede disparar.
     *
     * Sin esto el obturador aceptaba toques durante el segundo que tarda el
     * enlace y no pasaba nada: la foto se perdia sin mensaje. Es estado
     * observable para que la pantalla pueda apagar el boton.
     */
    var listo by mutableStateOf(false)
        private set

    /** La superficie que el visor tiene que pintar, null mientras no hay camara. */
    var peticion by mutableStateOf<SurfaceRequest?>(null)
        private set

    internal suspend fun enlazar(duenoDelCiclo: LifecycleOwner) {
        // getInstance devuelve un ListenableFuture de Guava. Resolverlo con
        // get() bloquea, asi que se hace fuera del hilo principal; la
        // alternativa seria arrastrar kotlinx-coroutines-guava solo por un
        // await().
        val proveedor = withContext(Dispatchers.IO) {
            ProcessCameraProvider.getInstance(contexto).get()
        }
        val vistaPrevia = Preview.Builder().build().apply {
            setSurfaceProvider { solicitud -> peticion = solicitud }
        }
        val tomaDeFoto = ImageCapture.Builder()
            // La INE se lee despues con OCR: pesa mas la nitidez que el tamano.
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            // Pero sin el sensor completo. En el Z2353 eran 4096x3072 y ~5 MB
            // por foto: memoria al decodificarla para la revision y datos
            // moviles al subirla. Una credencial de 86 mm que llena el marco
            // queda en ~1700 px de ancho a 2560x1920, de sobra para el OCR.
            .setResolutionSelector(
                ResolutionSelector.Builder()
                    .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            RESOLUCION_DE_LA_FOTO,
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER,
                        ),
                    )
                    .build(),
            )
            .build()
        captura = tomaDeFoto
        this.proveedor = proveedor
        this.vistaPrevia = vistaPrevia

        proveedor.unbindAll()
        proveedor.bindToLifecycle(
            duenoDelCiclo,
            CameraSelector.DEFAULT_BACK_CAMERA,
            vistaPrevia,
            tomaDeFoto,
        )
        listo = true
    }

    /**
     * Cierra la camara en cuanto sale de pantalla quien la pidio.
     *
     * Antes se cerraba solo al salir de toda la ruta de buro: mientras el
     * promotor llenaba los datos y el NIP, el proceso de la camara seguia
     * corriendo (54 % de CPU y 122 MB medidos en el Z2353).
     */
    internal fun soltar() {
        listOfNotNull(vistaPrevia, captura).takeIf { it.isNotEmpty() }?.let { casos ->
            proveedor?.unbind(*casos.toTypedArray())
        }
        listo = false
        peticion = null
        captura = null
        vistaPrevia = null
    }

    /**
     * Dispara y avisa con el archivo resultante.
     *
     * El archivo va a la cache de la app: la foto de una credencial no tiene
     * por que quedarse en la galeria del telefono del promotor.
     */
    fun disparar(alTerminar: (Uri?) -> Unit) {
        val tomaDeFoto = captura ?: return
        val destino = File(contexto.cacheDir, "ine-${System.currentTimeMillis()}.jpg")
        tomaDeFoto.takePicture(
            ImageCapture.OutputFileOptions.Builder(destino).build(),
            ejecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(resultado: ImageCapture.OutputFileResults) {
                    alTerminar(resultado.savedUri ?: Uri.fromFile(destino))
                }

                override fun onError(excepcion: ImageCaptureException) {
                    alTerminar(null)
                }
            },
        )
    }
}

/**
 * Crea el control y lo mantiene enlazado al ciclo de vida de la pantalla.
 *
 * La camara esta abierta mientras quien la llama esta en pantalla y se cierra
 * al salir de ella, no hasta que se destruye la ruta entera. PasoCaptura la
 * pide para todo el paso: abierta durante la revision y entre frente y
 * reverso, cerrada al pasar a los datos.
 */
@Composable
fun recordarControlDeCamara(): ControlDeCamara {
    val contexto = LocalContext.current
    val duenoDelCiclo = LocalLifecycleOwner.current
    val control = remember(contexto) {
        ControlDeCamara(contexto, ContextCompat.getMainExecutor(contexto))
    }
    DisposableEffect(control) {
        onDispose { control.soltar() }
    }
    LaunchedEffect(control) { control.enlazar(duenoDelCiclo) }
    return control
}

private val RESOLUCION_DE_LA_FOTO = Size(2560, 1920)
