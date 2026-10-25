package com.fabiancg.bottomappbar.data

import java.text.Normalizer

data class PrioridadSugerida(
    val prioridad: Prioridad,
    val motivo: String,
    val palabrasDetectadas: List<String> = emptyList()
)

object PriorityEngine {

    private val subcategoriasDeRiesgo: Map<String, String> = mapOf(
        "Electricidad e iluminación" to "instalaciones eléctricas",
        "Gasfitería y baños" to "agua y posibles resbalones",
        "Puertas y ventanas" to "vidrios y elementos que pueden caer",
        "Techumbre y filtraciones" to "filtraciones y posibles desprendimientos",
        "Estantes y muebles" to "muebles que pueden volcarse",
        "Mesas y sillas" to "mobiliario que puede quebrarse con el uso"
    )

    private val palabrasAlta = listOf(
        "vidrio roto", "vidrios rotos", "vidrio quebrado", "vidrios quebrados", "vidrio trizado", "vidrio suelto",
        "cable expuesto", "cables expuestos", "cable pelado", "cables pelados", "cable suelto", "enchufe quemado",
        "chispa", "chispas", "cortocircuito", "corto circuito", "electrocut", "descarga electrica",
        "olor a gas", "fuga de gas", "olor a quemado", "humo", "fuego", "incendio",
        "inundacion", "inundado", "inundada", "agua en el enchufe", "agua en enchufe",
        "derrumbe", "se cae", "se va a caer", "a punto de caer", "punto de caerse", "desprendimiento", "se desprende",
        "herido", "herida", "lesion", "cortante", "con filo", "bordes filosos", "punta expuesta", "clavo expuesto",
        "peligro", "peligroso", "riesgo", "urgente"
    )

    private val palabrasMedia = listOf(
        "roto", "rota", "quebrado", "quebrada", "suelto", "suelta", "trizado", "trizada",
        "no cierra", "no abre", "atascado", "atascada", "doblado", "doblada",
        "gotea", "goteo", "gotera", "filtracion", "mojado", "piso mojado", "resbal",
        "sin luz", "parpadea", "no enciende", "no funciona", "oscuro",
        "cojo", "coja", "inestable", "se mueve", "tambalea"
    )

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun buscar(texto: String, palabras: List<String>): List<String> {
        val t = " ${normalizar(texto)} "
        return palabras.filter { p -> t.contains(Regex("(^|[^a-z])${Regex.escape(p)}")) }.distinct()
    }

    fun sugerir(categoria: Categoria?, subcategoria: String?, titulo: String, descripcion: String): PrioridadSugerida {
        val texto = "$titulo $descripcion"
        val altas = buscar(texto, palabrasAlta)
        if (altas.isNotEmpty()) {
            return PrioridadSugerida(
                Prioridad.ALTA,
                "Se detectó una situación de riesgo en el texto: ${altas.take(3).joinToString(", ") { "«$it»" }}.",
                altas
            )
        }
        val riesgo = subcategoria?.let { subcategoriasDeRiesgo[it] }
        if (riesgo != null) {
            return PrioridadSugerida(Prioridad.MEDIA, "La subcategoría «$subcategoria» puede involucrar $riesgo.")
        }
        val medias = buscar(texto, palabrasMedia)
        if (medias.isNotEmpty()) {
            return PrioridadSugerida(
                Prioridad.MEDIA,
                "El texto indica un daño que puede empeorar: ${medias.take(3).joinToString(", ") { "«$it»" }}.",
                medias
            )
        }
        val motivo = if (categoria == null) "Aún no hay datos suficientes para evaluar el riesgo."
        else "No se detectaron elementos de riesgo."
        return PrioridadSugerida(Prioridad.BAJA, motivo)
    }

    fun sugerir(ticket: Ticket, textoExtra: String = ""): PrioridadSugerida =
        sugerir(
            ticket.categoria, ticket.subcategoria, ticket.titulo,
            ticket.descripcion + " " + ticket.comentarios
                .filter { it.autorId == ticket.solicitanteId }
                .joinToString(" ") { it.texto } + " " + textoExtra
        )

    fun mayor(a: Prioridad, b: Prioridad): Prioridad = if (a.ordinal >= b.ordinal) a else b
}
