package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.data.Categoria
import com.fabiancg.bottomappbar.data.EstadoTicket
import com.fabiancg.bottomappbar.data.Prioridad
import com.fabiancg.bottomappbar.data.ReportDraft
import com.fabiancg.bottomappbar.data.Ticket
import com.fabiancg.bottomappbar.data.Users
import java.time.LocalDate
import java.time.ZoneId

object TestData {
    val ana   = Users.demo.first { it.email == "ana@demo.cl" }
    val luis  = Users.demo.first { it.email == "luis@demo.cl" }
    val tomas = Users.demo.first { it.email == "tomas@demo.cl" }
    val carla = Users.demo.first { it.email == "carla@demo.cl" }
    val jorge = Users.demo.first { it.email == "jorge@demo.cl" }
    val marta = Users.demo.first { it.email == "marta@demo.cl" }

    fun ticket(
        id: Int = 1,
        estado: EstadoTicket = EstadoTicket.PENDIENTE,
        solicitanteId: Int = ana.id,
        asignadoId: Int? = null,
        categoria: Categoria = Categoria.MOBILIARIO,
        subcategoria: String = "Pizarra",
        prioridad: Prioridad? = null,
        gravedad: Prioridad = Prioridad.MEDIA,
        fechaCreacion: Long = 0L
    ) = Ticket(
        id = id,
        titulo = "Pizarra manchada",
        descripcion = "La pizarra tiene manchas que no salen",
        categoria = categoria,
        subcategoria = subcategoria,
        ubicacion = "Sala de clases",
        ubicacionDetalle = "",
        solicitanteId = solicitanteId,
        estado = estado,
        prioridad = prioridad,
        gravedad = gravedad,
        asignadoId = asignadoId,
        fechaCreacion = fechaCreacion
    )

    fun borrador(
        titulo: String = "Pizarra manchada",
        descripcion: String = "La pizarra tiene manchas que no salen",
        categoria: Categoria = Categoria.MOBILIARIO,
        subcategoria: String = "Pizarra",
        gravedad: Prioridad = Prioridad.BAJA,
        fotos: List<String> = emptyList()
    ) = ReportDraft(titulo, descripcion, categoria, subcategoria, "Sala de clases", "", gravedad, fotos)


    fun millis(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}