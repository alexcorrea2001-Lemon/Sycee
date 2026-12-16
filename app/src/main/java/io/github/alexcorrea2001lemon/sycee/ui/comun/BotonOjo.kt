package io.github.alexcorrea2001lemon.sycee.ui.comun

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.alexcorrea2001lemon.sycee.data.ajustes.AjustesRepo
import io.github.alexcorrea2001lemon.sycee.ui.bloqueo.Bloqueo
import io.github.alexcorrea2001lemon.sycee.ui.bloqueo.actividad
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estado del ojo de los importes, el mismo en todas las pestañas (un solo ajuste). */
@HiltViewModel
class OjoViewModel @Inject constructor(private val ajustesRepo: AjustesRepo) : ViewModel() {
    val discreto: StateFlow<Boolean> = ajustesRepo.ajustes.map { it.modoDiscreto }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun ocultar() { viewModelScope.launch { ajustesRepo.modoDiscreto(true) } }
    fun mostrar() { viewModelScope.launch { ajustesRepo.mostrarImportesTemporal() } }
}

/**
 * Ojo para ver u ocultar los importes desde cualquier pestaña. Ocultar es inmediato; para verlos de nuevo
 * se pide la huella o el PIN (como en Inicio) y dura hasta salir de la app.
 */
@Composable
fun BotonOjo(modifier: Modifier = Modifier, vm: OjoViewModel = hiltViewModel()) {
    val discreto by vm.discreto.collectAsState()
    val ctx = LocalContext.current
    val haptica = rememberHaptica()
    IconButton(
        modifier = modifier,
        onClick = {
            if (!discreto) { haptica(); vm.ocultar(); return@IconButton }
            val act = ctx.actividad()
            if (act == null || !Bloqueo.disponible(ctx)) { haptica(); vm.mostrar() }
            else Bloqueo.pedir(act, "Mostrar los importes", alConseguir = { haptica(); vm.mostrar() }, alFallar = {})
        },
    ) {
        Icon(if (discreto) Iconos.OjoTachado else Iconos.Ojo, if (discreto) "Mostrar importes" else "Ocultar importes")
    }
}
