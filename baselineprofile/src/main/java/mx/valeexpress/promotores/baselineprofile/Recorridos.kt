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

/** La jornada tipica: lo que mas se repite en un dia. */
internal fun MacrobenchmarkScope.jornadaTipica() {
    abrirYEsperarChats()
    desplazar()
    abrirYRegresar("Maria Rodriguez", esperarA = "Ver ficha")

    irA("Prospectos")
    desplazar()
    abrirYRegresar("Jose Luis Perez", esperarA = "Perfil del prospecto")

    irA("Visitas")
    desplazar()

    irA("Perfil")
    irA("Chats")
}
