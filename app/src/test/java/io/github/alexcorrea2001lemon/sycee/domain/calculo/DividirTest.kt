package io.github.alexcorrea2001lemon.sycee.domain.calculo

import org.junit.Assert.assertEquals
import org.junit.Test

class DividirTest {
    @Test fun redondeaALaMitadHaciaArriba() {
        assertEquals(3L, dividir(5, 2))
        assertEquals(3L, dividir(10, 3))
        assertEquals(-2L, dividir(-5, 2))
        assertEquals(0L, dividir(0, 7))
    }

    @Test fun exactoConImportesQueNoCabenEnUnDouble() = assertEquals(9_007_199_254_740_993L, dividir(9_007_199_254_740_993L, 1))
}
