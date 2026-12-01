package mx.valeexpress.promotores

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import mx.valeexpress.promotores.datos.ProspectosDeEjemplo
import mx.valeexpress.promotores.ui.AppPromotores
import mx.valeexpress.promotores.ui.theme.PromotoresTheme
import org.junit.Rule
import org.junit.Test

/**
 * Recorre la app como lo haria el promotor.
 *
 * No comprueba pixeles: comprueba que desde Chats se llega al perfil, que el
 * perfil dice lo que tiene que decir y que la pildora cambia de pantalla.
 * Eso es lo que se rompe al mover codigo.
 */
class RecorridoDeLaAppTest {

    @get:Rule
    val compose = createComposeRule()

    private fun arranca() {
        compose.setContent {
            PromotoresTheme { AppPromotores() }
        }
    }

    @Test
    fun la_app_abre_en_la_lista_de_chats() {
        arranca()
        compose.onNodeWithText("Chats").assertIsDisplayed()
        compose.onNodeWithText("Maria Rodriguez").assertIsDisplayed()
    }

    @Test
    fun desde_un_chat_se_llega_al_perfil_del_prospecto() {
        arranca()
        compose.onNodeWithText("Maria Rodriguez").performClick()
        compose.onNodeWithText("Perfil del prospecto").assertIsDisplayed()
        compose.onNodeWithText(ProspectosDeEjemplo.maria.curp).assertIsDisplayed()
    }

    @Test
    fun el_perfil_muestra_el_avance_y_lo_que_falta() {
        arranca()
        compose.onNodeWithText("Maria Rodriguez").performClick()
        compose.onNodeWithText("Avance a distribuidor").assertIsDisplayed()
        compose.onNodeWithText("2 de 5").assertIsDisplayed()
        compose.onNodeWithText("Falta el reverso de la INE").assertIsDisplayed()
    }

    @Test
    fun el_perfil_ofrece_consultar_el_buro_cuando_no_se_ha_consultado() {
        arranca()
        compose.onNodeWithText("Maria Rodriguez").performClick()
        compose.onNodeWithText("Buro de credito").assertIsDisplayed()
        compose.onNodeWithText("Consultar buro de credito").assertIsDisplayed()
    }

    @Test
    fun la_pildora_lleva_a_prospectos() {
        arranca()
        compose.onNodeWithText("Prospectos").performClick()
        compose.onNodeWithText("Ana Cecilia Gamez").assertIsDisplayed()
    }

    @Test
    fun la_pildora_lleva_a_visitas() {
        arranca()
        compose.onNodeWithText("Visitas").performClick()
        compose.onNodeWithText("Jose Luis Perez").assertIsDisplayed()
    }

    @Test
    fun la_pildora_lleva_a_la_cuenta() {
        arranca()
        compose.onNodeWithText("Perfil").performClick()
        compose.onNodeWithText("Laura Beltran").assertIsDisplayed()
        compose.onNodeWithText("Este mes").assertIsDisplayed()
    }
}
