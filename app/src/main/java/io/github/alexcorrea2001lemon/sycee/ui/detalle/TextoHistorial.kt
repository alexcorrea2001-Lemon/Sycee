package io.github.alexcorrea2001lemon.sycee.ui.detalle

private val IMPORTE = Regex("[\\d.]+,\\d{2}(?=[\\s\\u00A0]?€)")
private val CON_NOMBRE = setOf("categoría", "quién", "tipo")

/**
 * Un cambio de la línea de tiempo, en una frase. [nombres] pone nombre a lo que se guarda como identificador
 * (categorías, personas y tipos de ingreso). Con [discreto], los importes salen como ••••.
 */
internal fun textoHistorial(campo: String, antes: String?, despues: String?, nombres: Map<String, String> = emptyMap(), discreto: Boolean = false): String {
    fun valor(v: String?) = if (campo in CON_NOMBRE) v?.let { nombres[it] ?: it } else v
    fun con(frase: String, detalle: String?) = if (detalle.isNullOrEmpty()) frase else "$frase: $detalle"
    fun codigo(frase: String) = frase + despues?.let { " ($it)" }.orEmpty()
    val texto = when (campo) {
        "creado" -> codigo("Creado")
        "previsto" -> codigo("Apuntado como previsto")
        "importado" -> codigo("Importado del Excel")
        "confirmado" -> con("Confirmado", despues)
        "reembolso" -> con("Devolución añadida", despues)
        "reembolso borrado" -> con("Devolución borrada", antes)
        else -> {
            val nombre = campo.replaceFirstChar { it.uppercase() }
            if (antes == null && despues == null) nombre else "$nombre: ${valor(antes) ?: "—"} → ${valor(despues) ?: "—"}"
        }
    }
    return if (discreto) IMPORTE.replace(texto, "••••") else texto
}
