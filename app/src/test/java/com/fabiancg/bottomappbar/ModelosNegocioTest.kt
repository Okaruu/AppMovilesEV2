package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.TestData.ana
import com.fabiancg.bottomappbar.TestData.borrador
import com.fabiancg.bottomappbar.TestData.luis
import com.fabiancg.bottomappbar.TestData.ticket
import com.fabiancg.bottomappbar.data.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ModelosNegocioTest {

    @Before
    fun empezarLimpio() {
        Users.reset()
        TicketRepository.restore(emptyList())
        MessageRepository.restore(emptyList(), emptyList(), emptyList())
    }

    @Test
    fun validators_rechaza_correo_con_puntos_seguidos() {
        assertNull(Validators.email("ana@demo.cl"))
        assertNotNull(Validators.email("ana..torres@demo.cl"))
    }

    @Test
    fun priorityEngine_asigna_alta_con_palabra_peligrosa() {
        val r = PriorityEngine.sugerir(
            Categoria.INFRAESTRUCTURA, "Puertas y ventanas",
            "Ventana dañada", "Hay vidrios rotos en el piso de la sala"
        )
        assertEquals(Prioridad.ALTA, r.prioridad)
    }

    @Test
    fun ticketRules_funcionario_solo_ve_sus_tickets() {
        val deAna = ticket(solicitanteId = ana.id)
        assertTrue(TicketRules.canView(ana, deAna))
        assertFalse(TicketRules.canView(luis, deAna))
    }

    @Test
    fun ticket_codigo_se_rellena_con_ceros() {
        assertEquals("MP-0042", ticket(id = 42).codigo)
    }

    @Test
    fun solicitudInfo_vence_pasado_el_plazo() {
        val s = SolicitudInfo(1, 3, "¿Cuántas sillas?", fecha = 0L, plazoHoras = 2)
        assertFalse(s.vencida(now = 2 * 3_600_000L))
        assertTrue(s.vencida(now = 2 * 3_600_000L + 1))
    }

    @Test
    fun user_iniciales_toman_las_dos_primeras_palabras() {
        val u = User(1, "Ana Torres Pérez", "Cargo", "x@demo.cl", "hash", Role.SOLICITANTE)
        assertEquals("AT", u.iniciales)
    }

    @Test
    fun security_hash_es_determinista_y_de_64_caracteres() {
        val h = Security.hash("ana@demo.cl", "1234")
        assertEquals(h, Security.hash("ana@demo.cl", "1234"))
        assertEquals(64, h.length)
    }

    @Test
    fun users_login_correcto_e_incorrecto() {
        assertNotNull(Users.authenticate("ana@demo.cl", "1234"))
        assertNull(Users.authenticate("ana@demo.cl", "0000"))
    }

    @Test
    fun stats_resumen_cuenta_pendientes_y_resueltos() {
        val resumen = ResumenPeriodo(
            "Prueba",
            listOf(ticket(id = 1, estado = EstadoTicket.PENDIENTE), ticket(id = 2, estado = EstadoTicket.CERRADO))
        )
        assertEquals(2, resumen.total)
        assertEquals(1, resumen.pendientes)
        assertEquals(1, resumen.resueltos)
    }

    @Test
    fun ticketRepository_crea_un_ticket_pendiente() {
        val t = TicketRepository.create(ana, borrador())
        assertNotNull(t)
        assertEquals(EstadoTicket.PENDIENTE, t!!.estado)
        assertEquals(1, TicketRepository.tickets.value.size)
    }

    @Test
    fun messageRepository_notify_agrega_una_notificacion() {
        MessageRepository.notify(ana.id, "Aviso", "texto", TipoNotificacion.SISTEMA)
        assertEquals(1, MessageRepository.notificaciones.value.size)
    }
}