package io.github.alexcorrea2001lemon.sycee.ui.comun

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import io.github.alexcorrea2001lemon.sycee.domain.dinero.formatearEuros

/** Si los importes están ocultos (modo discreto). Lo pone MainActivity para toda la app. */
val LocalDiscreto = compositionLocalOf { false }

/** Un importe para mostrar en pantalla: «1.520,75 €», o «•••• €» si los importes están ocultos. */
@Composable
@ReadOnlyComposable
fun euros(centimos: Long, conSigno: Boolean = false): String = formatearEuros(centimos, conSigno, LocalDiscreto.current)
