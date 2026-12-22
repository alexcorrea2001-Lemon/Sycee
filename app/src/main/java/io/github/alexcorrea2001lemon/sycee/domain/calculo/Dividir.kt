package io.github.alexcorrea2001lemon.sycee.domain.calculo

/** [a] / [b] redondeado a la mitad hacia arriba, sin pasar por números con decimales. [b] tiene que ser mayor que 0. */
fun dividir(a: Long, b: Long): Long = Math.floorDiv(2 * a + b, 2 * b)
