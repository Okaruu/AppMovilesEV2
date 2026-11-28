package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.TestData.ana
import com.fabiancg.bottomappbar.TestData.jorge
import com.fabiancg.bottomappbar.TestData.luis
import com.fabiancg.bottomappbar.TestData.tomas
import com.fabiancg.bottomappbar.TestData.ticket
import com.fabiancg.bottomappbar.data.EstadoTicket.*
import com.fabiancg.bottomappbar.data.TicketRules
import org.junit.Assert.*
import org.junit.Test

class TicketRulesTest {

    @Test
    fun solo_funcionario_y_admin_pueden_crear() {
        assertTrue(TicketRules.canCreate(ana))
        assertTrue(TicketRules.canCreate(tomas))
        assertFalse(TicketRules.canCreate(jorge))
    }

    @Test
    fun funcionario_solo_ve_los_suyos() {
        val deAna = ticket(solicitanteId = ana.id)
        assertTrue(TicketRules.canView(ana, deAna))
        assertFalse(TicketRules.canView(luis, deAna))
    }

    @Test
    fun admin_desde_pendiente_puede_revisar_o_cancelar() {
        assertEquals(listOf(REVISADO, CANCELADO),
            TicketRules.allowedTransitions(tomas, ticket(estado = PENDIENTE)))
    }

    @Test
    fun responsable_asignado_inicia_y_resuelve() {
        assertEquals(listOf(EN_PROCESO),
            TicketRules.allowedTransitions(jorge, ticket(estado = ASIGNADO, asignadoId = jorge.id)))
        assertEquals(listOf(SOLUCIONADO),
            TicketRules.allowedTransitions(jorge, ticket(estado = EN_PROCESO, asignadoId = jorge.id)))
    }

    @Test
    fun estados_finales_no_permiten_transiciones() {
        assertTrue(TicketRules.allowedTransitions(tomas, ticket(estado = CERRADO)).isEmpty())
        assertTrue(TicketRules.allowedTransitions(tomas, ticket(estado = CANCELADO)).isEmpty())
    }

    @Test
    fun asignar_requiere_admin_y_ticket_ya_revisado() {
        assertFalse(TicketRules.canAssign(tomas, ticket(estado = PENDIENTE)))
        assertTrue(TicketRules.canAssign(tomas, ticket(estado = REVISADO)))
        assertFalse(TicketRules.canAssign(jorge, ticket(estado = REVISADO)))
    }

    @Test
    fun comentar_requiere_poder_ver_y_ticket_no_final() {
        assertTrue(TicketRules.canComment(ana, ticket(estado = PENDIENTE)))
        assertFalse(TicketRules.canComment(luis, ticket(estado = PENDIENTE)))
        assertFalse(TicketRules.canComment(tomas, ticket(estado = CERRADO)))
    }
}