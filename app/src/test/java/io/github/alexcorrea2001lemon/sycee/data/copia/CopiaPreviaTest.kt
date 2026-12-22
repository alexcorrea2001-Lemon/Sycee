package io.github.alexcorrea2001lemon.sycee.data.copia

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.nio.file.Files

class CopiaPreviaTest {
    @Test fun soloSeGuardanLasTresUltimas() {
        val raiz: File = Files.createTempDirectory("copias").toFile()
        try {
            for (n in 1..5) guardarCopiaPrevia(raiz, "antes_$n.sycee", byteArrayOf(n.toByte())).setLastModified(n * 10_000L)
            // La que se acaba de guardar es siempre la más nueva: se queda, y con ella las dos anteriores.
            assertEquals(listOf("antes_3.sycee", "antes_4.sycee", "antes_5.sycee"), File(raiz, "copias").list()!!.sorted())
        } finally { raiz.deleteRecursively() }
    }
}
