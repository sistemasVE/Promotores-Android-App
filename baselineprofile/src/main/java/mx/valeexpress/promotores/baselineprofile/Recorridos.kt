package mx.valeexpress.promotores.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

/**
 * El recorrido de un promotor, compartido por el generador del perfil y por la
 * medicion: lo que se perfila y lo que se mide tienen que ser lo mismo.
 *
 * Se busca por texto visible y por la descripcion de los botones de la pildora
 * ("Chats", "Prospectos"...), no por id: la app es Compose y no expone ids de
 * recurso. Si cambia un rotulo en el diseno, hay que cambiarlo aqui tambien.
 *
 * La app arranca en el login. Como en Coordinadores, las credenciales van por
 * argumentos de instrumentacion y nunca en el codigo:
 *
 *   -Pandroid.testInstrumentationRunnerArguments.usuario=correo@...
 *   -Pandroid.testInstrumentationRunnerArguments.contrasenia=...
 *
 * (o `-e usuario ... -e contrasenia ...` con `am instrument`). Sin ellas el
 * recorrido cubre el arranque y el login y se detiene ahi. Con ellas entra y
 * recorre las cuatro pestanas con los datos que tenga esa cuenta, sin
 * depender de ningun nombre en particular.
 */

/** Lo pone el plugin en `targetAppId`; el valor fijo es solo el respaldo. */
internal val PAQUETE: String =
    InstrumentationRegistry.getArguments().getString("targetAppId")
        ?: "mx.valeexpress.promotores"

private const val ESPERA_MS = 10_000L

/** El rotulo del boton del login (ui/acceso/PantallaAcceso.kt, TEXTO_ENTRAR). */
private const val ENTRAR = "Iniciar sesion"

private fun argumento(nombre: String): String? =
    InstrumentationRegistry.getArguments().getString(nombre)?.takeIf { it.isNotBlank() }

/** Abre la app en frio y espera a su primera pantalla: el login o los chats. */
internal fun MacrobenchmarkScope.abrirYEsperarPrimeraPantalla() {
    pressHome()
    startActivityAndWait()
    val enLogin = device.wait(Until.hasObject(By.text(ENTRAR).pkg(PAQUETE)), ESPERA_MS) == true
    if (!enLogin) device.wait(Until.hasObject(By.desc("Prospectos").pkg(PAQUETE)), ESPERA_MS)
}

/**
 * Si esta en el login y hay credenciales, entra. Devuelve true si termina
 * dentro de la app. Una cuenta con 2FA no pasa de aqui: el codigo cambia cada
 * 30 s y no se puede dar por argumento.
 */
internal fun MacrobenchmarkScope.entrarSiHaceFalta(): Boolean {
    if (!device.hasObject(By.text(ENTRAR).pkg(PAQUETE))) return true
    val usuario = argumento("usuario") ?: return false
    val contrasenia = argumento("contrasenia") ?: return false

    val campos = device.findObjects(By.clazz("android.widget.EditText").pkg(PAQUETE))
    if (campos.size < 2) return false
    campos[0].text = usuario
    campos[1].text = contrasenia
    device.findObject(By.text(ENTRAR).pkg(PAQUETE))?.click() ?: return false

    return device.wait(Until.hasObject(By.desc("Prospectos").pkg(PAQUETE)), ESPERA_MS * 3) == true
}

/** Toca un destino de la pildora flotante. */
private fun MacrobenchmarkScope.irA(destino: String) {
    device.wait(Until.findObject(By.desc(destino).pkg(PAQUETE)), ESPERA_MS)?.click() ?: return
    // La pantalla pide sus datos al entrar: se espera a que la red conteste.
    device.waitForIdle()
    device.wait(Until.gone(By.desc("Cargando").pkg(PAQUETE)), ESPERA_MS)
}

/**
 * Desplaza la pantalla hacia abajo y de regreso.
 *
 * Por coordenadas y no sobre el nodo de la lista: al cambiar de pestana
 * Compose reemplaza los nodos y uno ya encontrado caduca a medio gesto.
 * El gesto va por el centro, lejos de la pildora y de la barra del sistema.
 */
private fun MacrobenchmarkScope.desplazar() {
    device.waitForIdle()
    val x = device.displayWidth / 2
    val arriba = device.displayHeight / 4
    val abajo = device.displayHeight * 3 / 5
    device.swipe(x, abajo, x, arriba, 10)
    device.waitForIdle()
    device.swipe(x, arriba, x, abajo, 10)
    device.waitForIdle()
}

/**
 * Abre el primer elemento de la lista que se ve, espera a la pantalla de
 * detalle (la que trae el boton "Volver"), la desplaza y regresa. El primero
 * que haya, no uno con nombre: la cuenta de pruebas tiene los datos que tenga.
 */
private fun MacrobenchmarkScope.abrirElPrimeroYRegresar() {
    device.waitForIdle()
    val lista = device.findObject(By.scrollable(true).pkg(PAQUETE)) ?: return
    val primero = lista.children.firstOrNull { it.isClickable } ?: lista.children.firstOrNull() ?: return
    primero.click()
    if (device.wait(Until.hasObject(By.desc("Volver").pkg(PAQUETE)), ESPERA_MS) != true) return
    desplazar()
    device.pressBack()
    device.waitForIdle()
}

/**
 * Desde la lista de prospectos: abre una ficha y, si ofrece la consulta de
 * buro, entra, acepta el aviso, espera al visor de la camara y sale.
 *
 * Es la pantalla mas pesada de la app (CameraX); sin perfil, la primera vez
 * que el promotor fotografia una INE es tambien la mas lenta. El flujo de buro
 * es todavia una simulacion: no manda nada al backend.
 */
private fun MacrobenchmarkScope.consultarBuroHastaLaCamara() {
    // El permiso se concede por consola: el dialogo del sistema no es de la app
    // y cambia de texto en cada fabricante.
    device.executeShellCommand("pm grant $PAQUETE android.permission.CAMERA")

    device.waitForIdle()
    val lista = device.findObject(By.scrollable(true).pkg(PAQUETE)) ?: return
    val primero = lista.children.firstOrNull { it.isClickable } ?: return
    primero.click()
    if (device.wait(Until.hasObject(By.text("Perfil del prospecto").pkg(PAQUETE)), ESPERA_MS) != true) return

    // El boton esta al final de la ficha, y solo si el buro no se ha consultado.
    val consultar = By.text("Consultar buro de credito").pkg(PAQUETE)
    repeat(6) {
        if (device.hasObject(consultar)) return@repeat
        desplazarHaciaAbajo()
    }
    val boton = device.findObject(consultar) ?: run { device.pressBack(); return }
    boton.click()

    device.wait(Until.findObject(By.checkable(true).pkg(PAQUETE)), ESPERA_MS)?.click()
    device.findObject(By.text("Continuar").pkg(PAQUETE))?.click()
    // El obturador se habilita cuando la camara ya enlazo.
    device.wait(Until.hasObject(By.desc("Tomar la foto").enabled(true).pkg(PAQUETE)), ESPERA_MS)
    device.waitForIdle()

    device.findObject(By.desc("Salir del flujo").pkg(PAQUETE))?.click()
    device.wait(Until.hasObject(By.text("Perfil del prospecto").pkg(PAQUETE)), ESPERA_MS)
    device.pressBack()
    device.waitForIdle()
}

private fun MacrobenchmarkScope.desplazarHaciaAbajo() {
    val x = device.displayWidth / 2
    device.swipe(x, device.displayHeight * 3 / 5, x, device.displayHeight / 4, 10)
    device.waitForIdle()
}

/**
 * La jornada tipica: lo que mas se repite en un dia. Sin credenciales se
 * queda en el arranque y el login.
 */
internal fun MacrobenchmarkScope.jornadaTipica() {
    abrirYEsperarPrimeraPantalla()
    if (!entrarSiHaceFalta()) return

    irA("Chats")
    desplazar()
    abrirElPrimeroYRegresar()

    irA("Prospectos")
    desplazar()
    abrirElPrimeroYRegresar()
    consultarBuroHastaLaCamara()

    irA("Visitas")
    desplazar()

    irA("Perfil")
    irA("Chats")
}
