package io.github.alexcorrea2001lemon.sycee.data

import android.app.Application
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.alexcorrea2001lemon.sycee.data.db.IngresoFijoEntity
import io.github.alexcorrea2001lemon.sycee.data.db.PagoMensualEntity
import io.github.alexcorrea2001lemon.sycee.data.db.PresupuestoEntity
import io.github.alexcorrea2001lemon.sycee.data.db.SyceeDb
import io.github.alexcorrea2001lemon.sycee.data.repo.AvisoCambios
import io.github.alexcorrea2001lemon.sycee.data.repo.GastoInput
import io.github.alexcorrea2001lemon.sycee.data.repo.IngresoInput
import io.github.alexcorrea2001lemon.sycee.data.repo.MovimientosRepo
import io.github.alexcorrea2001lemon.sycee.domain.calculo.TipoIngreso
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.YearMonth

/** Cualquier cambio tiene que avisar: si no, ni Drive ni el widget ni los presupuestos se enteran. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class AvisosDeCambioTest {
    private lateinit var db: SyceeDb
    private lateinit var repo: MovimientosRepo
    private val reloj = RelojFijo()
    private val hoy = LocalDate.of(2030, 3, 15)
    private var avisos = 0

    @Before fun preparar() = runBlocking {
        db = dbPrueba()
        repo = MovimientosRepo(db, reloj, AvisoCambios { avisos++ })
        repo.prepararDatos()
    }

    @After fun cerrar() = db.close()

    private suspend fun avisa(que: String, bloque: suspend () -> Unit) { avisos = 0; bloque(); assertTrue("No avisa al $que", avisos > 0) }
    private fun gasto(importe: Long) = GastoInput(fecha = hoy, concepto = "Café", tienda = "Bar Ejemplo", importe = importe)

    @Test fun editarAvisa() = runBlocking {
        val g = repo.guardarGasto(gasto(275))
        avisa("editar un gasto") { repo.guardarGasto(gasto(325).copy(id = g)) }
        avisa("cambiar la categoría") { repo.cambiarCategoria(listOf(g), "ocio") }
        avisa("cambiar la tienda") { repo.cambiarTienda(listOf(g), "Otro Bar") }
        val i = repo.guardarIngreso(IngresoInput(fecha = hoy, concepto = "Venta", tipo = TipoIngreso.VENTA, importe = 1000))
        avisa("editar un ingreso") { repo.guardarIngreso(IngresoInput(i, hoy, "Venta", TipoIngreso.VENTA, 1200)) }
    }

    @Test fun losFijosYPresupuestosAvisan() = runBlocking {
        val p = PagoMensualEntity("p", "Gimnasio", "Gimnasio", null, 2999, 5, createdAt = 1, updatedAt = 1)
        repo.guardarPago(p)
        avisa("cambiar el precio de un pago") { repo.guardarPago(p.copy(importe = 3499)) }
        repo.asegurarPagosPrevistos(hoy)
        val previsto = repo.mes(YearMonth.of(2030, 3)).first().gastos.single().gasto
        avisa("confirmar un pago") { repo.confirmarPago(previsto.id, 3499) }
        avisa("borrar un pago") { repo.borrarPago("p") }
        val f = IngresoFijoEntity("f", "Alquiler", TipoIngreso.OTRO, 50000, 5, createdAt = 1, updatedAt = 1)
        repo.guardarIngresoFijo(f)
        avisa("cambiar un cobro fijo") { repo.guardarIngresoFijo(f.copy(importe = 51000)) }
        avisa("borrar un cobro fijo") { repo.borrarIngresoFijo("f") }
        avisa("guardar un presupuesto") { repo.guardarPresupuesto(PresupuestoEntity("x", "TOTAL", null, 10000, 1, 1)) }
        avisa("borrar un presupuesto") { repo.borrarPresupuesto("x") }
    }

    @Test fun elSueldoPrevistoBorradoNoVuelveASalirEseMes() = runBlocking {
        repo.asegurarSueldoPrevisto(hoy, 152075)
        repo.borrarIngreso(repo.mes(YearMonth.of(2030, 3)).first().ingresos.single().id)
        repo.asegurarSueldoPrevisto(hoy, 152075)
        assertTrue(repo.mes(YearMonth.of(2030, 3)).first().ingresos.isEmpty())
        repo.asegurarSueldoPrevisto(LocalDate.of(2030, 4, 1), 152075)
        assertEquals(1, repo.mes(YearMonth.of(2030, 4)).first().ingresos.size)
    }

    @Test fun cambiarElSueldoHabitualCambiaElPrevisto() = runBlocking {
        repo.asegurarSueldoPrevisto(hoy, 152075)
        repo.asegurarSueldoPrevisto(hoy, 160000)
        assertEquals(160000L, repo.mes(YearMonth.of(2030, 3)).first().ingresos.single().importe)
        repo.quitarSueldoPrevisto(hoy)
        assertTrue(repo.mes(YearMonth.of(2030, 3)).first().ingresos.isEmpty())
    }

    @Test fun elSueldoYaConfirmadoNoSeTocaAlCambiarElHabitual() = runBlocking {
        repo.asegurarSueldoPrevisto(hoy, 152075)
        val id = repo.mes(YearMonth.of(2030, 3)).first().ingresos.single().id
        repo.confirmarIngreso(id, hoy, 151390)
        repo.asegurarSueldoPrevisto(hoy, 160000)
        repo.quitarSueldoPrevisto(hoy)
        assertEquals(151390L, repo.mes(YearMonth.of(2030, 3)).first().ingresos.single().importe)
    }

    @Test fun elCobroOmitidoNoSaleEnLaPapeleraNiVuelveACrearse() = runBlocking {
        repo.guardarIngresoFijo(IngresoFijoEntity("f", "Alquiler", TipoIngreso.OTRO, 50000, 1, createdAt = 1, updatedAt = 1))
        repo.asegurarIngresosPrevistos(hoy)
        repo.omitirIngreso(repo.mes(YearMonth.of(2030, 3)).first().ingresos.single().id)
        assertTrue(repo.papeleraIngresos().first().isEmpty())
        // 31 días después la papelera se vacía, pero lo omitido se recuerda (62 días).
        reloj.ms += 31 * 86_400_000L
        repo.purgarPapelera()
        repo.asegurarIngresosPrevistos(hoy)
        assertTrue(repo.mes(YearMonth.of(2030, 3)).first().ingresos.isEmpty())
    }
}
