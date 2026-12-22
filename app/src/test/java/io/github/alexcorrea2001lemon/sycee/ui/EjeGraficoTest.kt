package io.github.alexcorrea2001lemon.sycee.ui

import io.github.alexcorrea2001lemon.sycee.ui.graficos.etiquetasDias
import io.github.alexcorrea2001lemon.sycee.ui.graficos.posicionEnEje
import org.junit.Assert.assertEquals
import org.junit.Test

/** El día 16 cae en el mismo sitio para todas las líneas, aunque una tenga menos días. */
class EjeGraficoTest {
    @Test fun elMismoDiaCaeSiempreEnElMismoSitio() {
        assertEquals(0f, posicionEnEje(0, 31, 300f), 0.001f)
        assertEquals(150f, posicionEnEje(15, 31, 300f), 0.001f)
        assertEquals(300f, posicionEnEje(30, 31, 300f), 0.001f)
    }

    @Test fun conUnSoloPuntoNoDivideEntreCero() = assertEquals(0f, posicionEnEje(0, 1, 300f), 0.001f)

    @Test fun lasEtiquetasSonLasDelMesEnteroAunqueSoloHayaPasadoUnDia() {
        assertEquals(listOf("1", "16", "31"), etiquetasDias(31))
        assertEquals(listOf("1", "15", "29"), etiquetasDias(29))
    }
}
