package io.github.alexcorrea2001lemon.sycee.ui.comun

import kotlin.math.roundToLong

/** Valor a mitad de una animación ([p] de 0 a 1). Al terminar es [hasta] exacto, céntimo a céntimo. */
fun intermedio(desde: Long, hasta: Long, p: Float): Long =
    if (p >= 1f) hasta else desde + ((hasta - desde) * p.toDouble()).roundToLong()
