package io.github.alexcorrea2001lemon.sycee.ui

import io.github.alexcorrea2001lemon.sycee.ui.comun.intermedio
import org.junit.Assert.assertEquals
import org.junit.Test

class IntermedioTest {
    /** Con coma flotante corta, un cambio de más de 167.772,16 € terminaba con céntimos de menos o de más. */
    @Test fun alTerminarEsElImporteExacto() {
        assertEquals(123_456_789L, intermedio(0L, 123_456_789L, 1f))
        assertEquals(-123_456_789L, intermedio(5L, -123_456_789L, 1f))
    }

    @Test fun aMitadDeCaminoVaPorLaMitad() = assertEquals(1_500L, intermedio(1_000L, 2_000L, 0.5f))
}
