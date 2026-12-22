package io.github.alexcorrea2001lemon.sycee.ui

import io.github.alexcorrea2001lemon.sycee.ui.detalle.textoHistorial
import org.junit.Assert.assertEquals
import org.junit.Test

class TextoHistorialTest {
    private val nombres = mapOf("ocio" to "Ocio", "p1" to "Ana", "TRABAJO_EXTRA" to "Trabajo extra")

    @Test fun lasCategoriasYPersonasSalenConSuNombre() {
        assertEquals("Categoría: — → Ocio", textoHistorial("categoría", null, "ocio", nombres))
        assertEquals("Quién: Ana → —", textoHistorial("quién", "p1", null, nombres))
        assertEquals("Tipo: OTRO → Trabajo extra", textoHistorial("tipo", "OTRO", "TRABAJO_EXTRA", nombres))
    }

    @Test fun lasNotasNoSeTraducenAunqueCoincidan() = assertEquals("Notas: ocio → p1", textoHistorial("notas", "ocio", "p1", nombres))

    @Test fun losCambiosSinValoresNoMuestranGuiones() {
        assertEquals("Editado", textoHistorial("editado", null, null))
        assertEquals("Este mes no", textoHistorial("este mes no", null, null))
        assertEquals("Cambios deshechos", textoHistorial("cambios deshechos", null, null))
    }

    @Test fun previstoConfirmadoEImportado() {
        assertEquals("Apuntado como previsto (I-0001)", textoHistorial("previsto", null, "I-0001"))
        assertEquals("Confirmado: 12,00\u00A0€ · 01/03/2030", textoHistorial("confirmado", null, "12,00\u00A0€ · 01/03/2030"))
        assertEquals("Importado del Excel (G-0001)", textoHistorial("importado", null, "G-0001"))
    }

    @Test fun conLosImportesOcultosNoSeVeNingunaCifra() {
        assertEquals("Importe: ••••\u00A0€ → ••••\u00A0€", textoHistorial("importe", "2,75\u00A0€", "1.520,75\u00A0€", discreto = true))
        assertEquals("Devolución añadida: R-0001 · ••••\u00A0€", textoHistorial("reembolso", null, "R-0001 · 5,00\u00A0€", discreto = true))
    }

    @Test fun devolucionQueLlegaDelOrdenadorSinDetalle() = assertEquals("Devolución añadida", textoHistorial("reembolso", null, null))
}
