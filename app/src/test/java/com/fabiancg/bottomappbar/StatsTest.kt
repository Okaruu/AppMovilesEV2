package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.TestData.millis
import com.fabiancg.bottomappbar.TestData.ticket
import com.fabiancg.bottomappbar.data.*
import org.junit.Assert.*
import org.junit.Test
import java.time.Month
import java.time.YearMonth

class StatsTest {
    private val muestra = listOf(
        ticket(id = 1, estado = EstadoTicket.PENDIENTE,   prioridad = Prioridad.ALTA,  categoria = Categoria.INFRAESTRUCTURA, subcategoria = "Techumbre y filtraciones"),
        ticket(id = 2, estado = EstadoTicket.EN_PROCESO,  prioridad = Prioridad.ALTA,  categoria = Categoria.INFRAESTRUCTURA, subcategoria = "Techumbre y filtraciones"),
        ticket(id = 3, estado = EstadoTicket.SOLUCIONADO, prioridad = Prioridad.MEDIA, categoria = Categoria.TECNOLOGIA,      subcategoria = "Proyector"),
        ticket(id = 4, estado = EstadoTicket.CERRADO,     prioridad = Prioridad.BAJA,  categoria = Categoria.MOBILIARIO,      subcategoria = "Pizarra"),
        ticket(id = 5, estado = EstadoTicket.CANCELADO,   prioridad = null,            categoria = Categoria.MOBILIARIO,      subcategoria = "Pizarra")
    )
    private val resumen = ResumenPeriodo("Prueba", muestra)

    @Test
    fun totales_por_estado() {
        assertEquals(5, resumen.total)
        assertEquals(2, resumen.pendientes)   // PENDIENTE + EN_PROCESO
        assertEquals(3, resumen.revisados)    // total - pendientes
        assertEquals(2, resumen.resueltos)    // SOLUCIONADO + CERRADO
        assertEquals(1, resumen.cancelados)
    }

    @Test
    fun conteo_por_prioridad_incluye_sin_prioridad() {
        assertEquals(
            listOf<Pair<Prioridad?, Int>>(
                Prioridad.ALTA to 2, Prioridad.MEDIA to 1, Prioridad.BAJA to 1, null to 1
            ),
            resumen.porPrioridad
        )
    }

    @Test
    fun prioridad_mas_frecuente_ignora_los_sin_prioridad() {
        assertEquals(Prioridad.ALTA, resumen.prioridadMasFrecuente)
        assertNull(ResumenPeriodo("Vacío", emptyList()).prioridadMasFrecuente)
    }

    @Test
    fun categorias_ordenadas_de_mayor_a_menor() {
        val orden = resumen.porCategoria
        assertEquals(Categoria.INFRAESTRUCTURA to 2, orden[0])
        assertEquals(Categoria.MOBILIARIO to 2, orden[1])
        assertEquals(Categoria.TECNOLOGIA to 1, orden[2])
        assertEquals(Categoria.OTRA to 0, orden[3])
    }

    @Test
    fun resumen_vacio_tiene_todo_en_cero() {
        val vacio = ResumenPeriodo("Vacío", emptyList())
        assertEquals(0, vacio.total)
        assertEquals(0, vacio.pendientes)
        assertEquals(0, vacio.resueltos)
    }

    @Test
    fun nombres_de_mes_en_espanol_con_mayuscula() {
        assertEquals("Enero", Stats.monthName(Month.JANUARY))
        assertEquals("Diciembre", Stats.monthName(Month.DECEMBER))
        assertEquals("Marzo 2026", Stats.monthTitle(YearMonth.of(2026, 3)))
    }
    private val porFecha = listOf(
        ticket(id = 1, fechaCreacion = millis(2026, 2, 28)),
        ticket(id = 2, fechaCreacion = millis(2026, 3, 1)),
        ticket(id = 3, fechaCreacion = millis(2026, 3, 31)),
        ticket(id = 4, fechaCreacion = millis(2026, 4, 1)),
        ticket(id = 5, fechaCreacion = millis(2026, 8, 15)),
        ticket(id = 6, fechaCreacion = millis(2027, 3, 10))
    )

    @Test
    fun mes_incluye_solo_los_tickets_de_ese_mes() {
        val marzo = Stats.mes(porFecha, YearMonth.of(2026, 3))
        assertEquals("Marzo 2026", marzo.titulo)
        assertEquals(listOf(2, 3), marzo.tickets.map { it.id })
    }

    @Test
    fun mes_sin_tickets_queda_vacio() {
        assertEquals(0, Stats.mes(porFecha, YearMonth.of(2026, 12)).total)
    }

    @Test
    fun primer_semestre_va_de_enero_a_junio() {
        val s1 = Stats.semestre(porFecha, 2026, 1)
        assertEquals("Primer semestre 2026", s1.titulo)
        assertEquals(listOf(1, 2, 3, 4), s1.tickets.map { it.id })
    }

    @Test
    fun segundo_semestre_va_de_julio_a_diciembre() {
        val s2 = Stats.semestre(porFecha, 2026, 2)
        assertEquals("Segundo semestre 2026", s2.titulo)
        assertEquals(listOf(5), s2.tickets.map { it.id })
    }

    @Test
    fun primer_semestre_se_divide_en_tres_bimestres() {
        val b = Stats.bimestres(porFecha, 2026, 1)
        assertEquals(3, b.size)
        assertEquals("Bimestre 1 · Enero – Febrero", b[0].titulo)
        assertEquals("Bimestre 2 · Marzo – Abril", b[1].titulo)
        assertEquals("Bimestre 3 · Mayo – Junio", b[2].titulo)
        assertEquals(listOf(2, 3, 4), b[1].tickets.map { it.id })
    }

    @Test
    fun segundo_semestre_numera_bimestres_del_4_al_6() {
        val b = Stats.bimestres(porFecha, 2026, 2)
        assertEquals("Bimestre 4 · Julio – Agosto", b[0].titulo)
        assertEquals("Bimestre 6 · Noviembre – Diciembre", b[2].titulo)
    }

    @Test
    fun suma_de_bimestres_es_igual_al_semestre() {
        val total = Stats.bimestres(porFecha, 2026, 1).sumOf { it.total }
        assertEquals(Stats.semestre(porFecha, 2026, 1).total, total)
    }
}