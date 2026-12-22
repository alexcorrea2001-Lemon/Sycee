package io.github.alexcorrea2001lemon.sycee

import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Mutex
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.alexcorrea2001lemon.sycee.data.actualizar.Actualizador
import io.github.alexcorrea2001lemon.sycee.data.actualizar.TrabajoActualizaciones
import io.github.alexcorrea2001lemon.sycee.data.ajustes.Ajustes
import io.github.alexcorrea2001lemon.sycee.data.ajustes.AjustesRepo
import io.github.alexcorrea2001lemon.sycee.data.repo.MovimientosRepo
import io.github.alexcorrea2001lemon.sycee.domain.reloj.Reloj
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import io.github.alexcorrea2001lemon.sycee.data.actualizar.esMasNueva
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ajustesRepo: AjustesRepo,
    private val repo: MovimientosRepo,
    private val reloj: Reloj,
    actualizador: Actualizador,
    sinc: io.github.alexcorrea2001lemon.sycee.data.drive.Sincronizador,
) : ViewModel() {
    /** `null` mientras se leen los ajustes (la pantalla de inicio de Android sigue visible). */
    val ajustes: StateFlow<Ajustes?> = ajustesRepo.ajustes.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Categorías por id, para los iconos y colores de las listas. */
    val categorias: StateFlow<Map<String, io.github.alexcorrea2001lemon.sycee.data.db.CategoriaEntity>> =
        repo.categorias().map { l -> l.associateBy { it.id } }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    /** Va antes de `init`: lo usa la tarea que se lanza ahí. */
    private val turno = Mutex()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repo.prepararDatos()
            mantenimientoDiario()
            actualizador.limpiar()
            // Si ya está instalada la versión que se anunciaba (o una posterior), se quita el aviso.
            val anunciada = ajustesRepo.ajustes.first().versionDisponible
            if (anunciada != null && !esMasNueva(anunciada, BuildConfig.VERSION_NAME)) ajustesRepo.versionDisponible(null)
        }
        viewModelScope.launch {
            ajustesRepo.ajustes.map { it.sueldoHabitual }.distinctUntilChanged().collect { repo.asegurarSueldoPrevisto(reloj.hoy(), it) }
        }
        // Drive: al abrir la app se sincroniza (si está conectado) y se mantiene la sincronización cada 12 h.
        viewModelScope.launch(Dispatchers.IO) {
            if (sinc.correo() != null) {
                val wifi = ajustesRepo.ajustes.first().driveSoloWifi
                io.github.alexcorrea2001lemon.sycee.data.drive.TrabajoSync.programar(context, true, wifi)
                if (sinc.convieneAlAbrir()) io.github.alexcorrea2001lemon.sycee.data.drive.TrabajoSync.pronto(context, wifi, 3)
            }
        }
        viewModelScope.launch {
            // El widget oculta o muestra los importes según el modo discreto.
            ajustesRepo.ajustes.map { it.modoDiscreto }.distinctUntilChanged().collect {
                io.github.alexcorrea2001lemon.sycee.ui.widget.WidgetBalance.actualizar(context)
            }
        }
        viewModelScope.launch {
            ajustesRepo.ajustes.map { it.notificaciones }.distinctUntilChanged().collect {
                io.github.alexcorrea2001lemon.sycee.data.avisos.TrabajoAvisos.programar(context, it)
                if (it) io.github.alexcorrea2001lemon.sycee.data.avisos.TrabajoAvisos.pronto(context)
            }
        }
        viewModelScope.launch {
            ajustesRepo.ajustes.map { it.buscarActualizaciones }.distinctUntilChanged().collect {
                TrabajoActualizaciones.programar(context, it && !BuildConfig.DEBUG)
            }
        }
    }

    fun alVolver() { viewModelScope.launch(Dispatchers.IO) { mantenimientoDiario() } }

    /** Una vez al día (no en cada apertura): el arranque queda libre. */
    private suspend fun mantenimientoDiario() = turno.withLock {
        val hoy = reloj.hoy()
        if (ajustesRepo.ultimoMantenimiento() == hoy.toEpochDay()) return@withLock
        runCatching { repo.purgarPapelera() }
        runCatching { repo.unificarTiendasIguales() }
        runCatching { repo.completarCategorias() }
        runCatching { repo.asegurarPagosPrevistos(hoy) }
        runCatching { repo.asegurarIngresosPrevistos(hoy) }
        runCatching { repo.asegurarSueldoPrevisto(hoy, ajustesRepo.ajustes.first().sueldoHabitual) }
        ajustesRepo.ultimoMantenimiento(hoy.toEpochDay())
        io.github.alexcorrea2001lemon.sycee.ui.widget.WidgetBalance.actualizar(context) // cambio de día / de mes
    }

    /** Tras editar un gasto: aviso con «Deshacer» (vive aquí para seguir aunque se cierre el formulario). */
    fun ofrecerDeshacer(snackbar: androidx.compose.material3.SnackbarHostState, antes: io.github.alexcorrea2001lemon.sycee.data.db.GastoEntity) = viewModelScope.launch {
        val r = snackbar.showSnackbar("Gasto actualizado", actionLabel = "Deshacer", duration = androidx.compose.material3.SnackbarDuration.Long)
        if (r == androidx.compose.material3.SnackbarResult.ActionPerformed) repo.restaurarGasto(antes)
    }

    /** Destino pedido desde un acceso directo o el widget («Nuevo gasto», «Nuevo ingreso»). */
    val destino = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    /** Fin de la bienvenida: guarda el sueldo y, si eligió «Conectar Drive» o «Importar Excel», va allí. */
    fun terminarBienvenida(sueldo: Long?, destino: String?) = viewModelScope.launch {
        if (sueldo != null) ajustesRepo.sueldoHabitual(sueldo)
        ajustesRepo.bienvenidaVista()
        if (destino != null) this@MainViewModel.destino.value = destino
    }
}
