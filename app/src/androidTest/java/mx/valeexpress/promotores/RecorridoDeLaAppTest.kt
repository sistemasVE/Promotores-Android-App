package mx.valeexpress.promotores

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import mx.valeexpress.promotores.datos.ProspectosDeEjemplo
import mx.valeexpress.promotores.ui.AppPromotores
import mx.valeexpress.promotores.ui.pantallas.TAG_LISTA_PROSPECTOS
import mx.valeexpress.promotores.ui.theme.PromotoresTheme
import org.junit.Rule
import org.junit.Test

/**
 * Recorre la app como lo haria el promotor, en un telefono de verdad.
 *
 * Dos cosas aprendidas al correrlo en un Z2353 de 720x1612:
 *
 * 1. La pildora solo escribe la etiqueta del destino activo. A los otros
 *    tres se llega por su descripcion de accesibilidad, que es justamente
 *    como los alcanza un lector de pantalla.
 * 2. El perfil no cabe en una pantalla real. Lo que esta abajo del pliegue
 *    se busca con performScrollTo, igual que lo encontraria el promotor.
 * 3. En una lista perezosa lo que no se ve no existe todavia: el tercer
 *    prospecto hay que traerlo desplazando la lista, no buscandolo.
 */
class RecorridoDeLaAppTest {

    @get:Rule
    val compose = createComposeRule()

    private fun arranca() {
        compose.setContent {
            PromotoresTheme { AppPromotores() }
        }
    }

    /** Abre el perfil de Maria desde la lista de prospectos. */
    private fun abrePerfilDeMaria() {
        arranca()
        compose.onNodeWithContentDescription("Prospectos").performClick()
        compose.onNodeWithText("Maria Rodriguez").performClick()
    }

    @Test
    fun la_app_abre_en_la_lista_de_chats() {
        arranca()
        // "Chats" aparece dos veces, en la barra y en la pildora. Lo que
        // distingue a esta pantalla es su contenido.
        compose.onNodeWithText("Maria Rodriguez").assertIsDisplayed()
        compose.onNodeWithText("Ya le mande la foto del frente").assertIsDisplayed()
    }

    @Test
    fun desde_un_chat_se_llega_al_perfil_del_prospecto() {
        abrePerfilDeMaria()
        compose.onNodeWithText("Perfil del prospecto").assertIsDisplayed()
        compose.onNodeWithText(ProspectosDeEjemplo.maria.curp).performScrollTo().assertIsDisplayed()
    }
    @Test
    fun el_perfil_muestra_el_avance_y_lo_que_falta() {
        abrePerfilDeMaria()
        compose.onNodeWithText("Avance a distribuidor").assertIsDisplayed()
        compose.onNodeWithText("2 de 5").assertIsDisplayed()
        compose.onNodeWithText("Falta el reverso de la INE").assertIsDisplayed()
    }

    @Test
    fun el_perfil_ofrece_consultar_el_buro_cuando_no_se_ha_consultado() {
        abrePerfilDeMaria()
        compose.onNodeWithText("Buro de credito").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Consultar buro de credito").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun el_perfil_lista_las_dos_caras_de_la_INE() {
        abrePerfilDeMaria()
        compose.onNodeWithText("INE frente").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("INE reverso").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("1 de 2").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun la_pildora_lleva_a_prospectos() {
        arranca()
        compose.onNodeWithContentDescription("Prospectos").performClick()
        compose.onNodeWithText("Maria Rodriguez").assertIsDisplayed()
        // La lista usa el nombre corto de la INE, no el de la agenda de
        // WhatsApp: en Chats la misma persona sale como "Ana Cecilia Gamez".
        compose.onNodeWithTag(TAG_LISTA_PROSPECTOS)
            .performScrollToNode(hasText(ProspectosDeEjemplo.anaCecilia.nombreCorto))
        compose.onNodeWithText(ProspectosDeEjemplo.anaCecilia.nombreCorto).assertIsDisplayed()
    }

    @Test
    fun la_pildora_lleva_a_visitas() {
        arranca()
        compose.onNodeWithContentDescription("Visitas").performClick()
        compose.onNodeWithText("Jose Luis Perez").assertIsDisplayed()
    }

    @Test
    fun la_pildora_lleva_a_la_cuenta() {
        arranca()
        compose.onNodeWithContentDescription("Perfil").performClick()
        compose.onNodeWithText("Laura Beltran").assertIsDisplayed()
        compose.onNodeWithText("Este mes").assertIsDisplayed()
    }

    @Test
    fun un_chat_abre_su_conversacion_con_el_hilo() {
        arranca()
        compose.onNodeWithText("Maria Rodriguez").performClick()
        compose.onNodeWithText("Hola, si, buenos dias").assertIsDisplayed()
        compose.onNodeWithText("Pedir INE").assertIsDisplayed()
    }

    @Test
    fun la_conversacion_dice_en_que_paso_va_y_lleva_a_la_ficha() {
        arranca()
        compose.onNodeWithText("Maria Rodriguez").performClick()
        compose.onNodeWithText("Paso 2 de 5").assertIsDisplayed()
        compose.onNodeWithText("Ver ficha").performClick()
        compose.onNodeWithText("Perfil del prospecto").assertIsDisplayed()
    }

    @Test
    fun el_flujo_de_buro_empieza_por_el_aviso_de_privacidad() {
        abrePerfilDeMaria()
        compose.onNodeWithText("Consultar buro de credito").performScrollTo().performClick()
        compose.onNodeWithText("Aviso de privacidad").assertIsDisplayed()
        compose.onNodeWithText("QUE DATOS RECABAMOS").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun no_se_puede_continuar_sin_aceptar_el_aviso() {
        abrePerfilDeMaria()
        compose.onNodeWithText("Consultar buro de credito").performScrollTo().performClick()
        compose.onNodeWithText("Continuar").performScrollTo().assertIsNotEnabled()
        compose.onNode(hasText("He leido", substring = true)).performScrollTo().performClick()
        compose.onNodeWithText("Continuar").assertIsEnabled()
    }

    @Test
    fun tras_aceptar_el_aviso_toca_capturar_la_INE() {
        abrePerfilDeMaria()
        compose.onNodeWithText("Consultar buro de credito").performScrollTo().performClick()
        compose.onNode(hasText("He leido", substring = true)).performScrollTo().performClick()
        compose.onNodeWithText("Continuar").performScrollTo().performClick()
        compose.onNodeWithText("Centra el frente de la INE en el marco").assertIsDisplayed()
        compose.onNodeWithContentDescription("Tomar la foto").performClick()
        compose.onNodeWithText("Usar esta foto").assertIsDisplayed()
    }
}
