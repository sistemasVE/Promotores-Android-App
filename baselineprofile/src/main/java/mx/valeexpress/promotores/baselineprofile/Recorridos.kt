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
 */

/** Lo pone el plugin en `targetAppId`; el valor fijo es solo el respaldo. */
internal val PAQUETE: String =
    InstrumentationRegistry.getArguments().getString("targetAppId")
        ?: "mx.valeexpress.promotores"

private const val ESPERA_MS = 10_000L

/** Abre la app en frio y espera a que la lista de chats este dibujada. */
internal fun MacrobenchmarkScope.abrirYEsperarChats() {
    pressHome()
    startActivityAndWait()
    device.wait(Until.hasObject(By.text("Maria Rodriguez").pkg(PAQUETE)), ESPERA_MS)
}

/** Toca un destino de la pildora flotante. */
private fun MacrobenchmarkScope.irA(destino: String) {
    device.wait(Until.findObject(By.desc(destino).pkg(PAQUETE)), ESPERA_MS)?.click() ?: return
    device.waitForIdle()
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

/** Abre el primer elemento con ese texto, espera y regresa. */
private fun MacrobenchmarkScope.abrirYRegresar(texto: String, esperarA: String) {
    // Se espera al elemento y no se busca de inmediato: si la pantalla todavia
    // esta en su transicion, el nodo encontrado caduca antes del toque.
    device.wait(Until.findObject(By.text(texto).pkg(PAQUETE)), ESPERA_MS) ?: return
    device.waitForIdle()
    device.findObject(By.text(texto).pkg(PAQUETE))?.click() ?: return
    device.wait(Until.hasObject(By.text(esperarA).pkg(PAQUETE)), ESPERA_MS)
    desplazar()
    device.pressBack()
    device.waitForIdle()
}

/**
 * Desde la lista de prospectos: abre la ficha, entra a la consulta de buro,
 * acepta el aviso, espera al visor de la camara y sale del flujo.
 *
 * Es la pantalla mas pesada de la app (CameraX); sin perfil, la primera vez
 * que el promotor fotografia una INE es tambien la mas lenta.
 */
private fun MacrobenchmarkScope.consultarBuroHastaLaCamara(prospecto: String) {
    // El permiso se concede por consola: el dialogo del sistema no es de la app
    // y cambia de texto en cada fabricante.
    device.executeShellCommand("pm grant $PAQUETE android.permission.CAMERA")

    device.wait(Until.findObject(By.text(prospecto).pkg(PAQUETE)), ESPERA_MS) ?: return
    device.waitForIdle()
    device.findObject(By.text(prospecto).pkg(PAQUETE))?.click() ?: return
    device.wait(Until.hasObject(By.text("Perfil del prospecto").pkg(PAQUETE)), ESPERA_MS)

    // El boton esta al final de la ficha.
    val consultar = By.text("Consultar buro de credito").pkg(PAQUETE)
    repeat(6) {
        if (device.hasObject(consultar)) return@repeat
        desplazarHaciaAbajo()
    }
    device.findObject(consultar)?.click() ?: run { device.pressBack(); return }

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

/** La jornada tipica: lo que mas se repite en un dia. */
internal fun MacrobenchmarkScope.jornadaTipica() {
    abrirYEsperarChats()
    desplazar()
    abrirYRegresar("Maria Rodriguez", esperarA = "Ver ficha")

    irA("Prospectos")
    desplazar()
    abrirYRegresar("Jose Luis Perez", esperarA = "Perfil del prospecto")
    consultarBuroHastaLaCamara("Maria Rodriguez")

    irA("Visitas")
    desplazar()

    irA("Perfil")
    irA("Chats")
}
