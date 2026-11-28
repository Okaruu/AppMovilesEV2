package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.TestData.ana
import com.fabiancg.bottomappbar.TestData.borrador
import com.fabiancg.bottomappbar.TestData.carla
import com.fabiancg.bottomappbar.TestData.jorge
import com.fabiancg.bottomappbar.TestData.luis
import com.fabiancg.bottomappbar.TestData.tomas
import com.fabiancg.bottomappbar.data.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TicketRepositoryTest {

    @Before
    fun empezarLimpio() {
        Users.reset()
        TicketRepository.restore(emptyList())
        MessageRepository.restore(emptyList(), emptyList(), emptyList())
    }

    private fun ticket(id: Int): Ticket = TicketRepository.tickets.value.first { it.id == id }

    private fun ticketAsignado(): Ticket {
        val t = TicketRepository.create(ana, borrador())!!
        assertNull(TicketRepository.review(tomas, t.id, Categoria.MOBILIARIO, "Pizarra", Prioridad.MEDIA))
        assertNull(TicketRepository.assign(tomas, t.id, jorge))
        return ticket(t.id)
    }

    @Test
    fun crear_ticket_valido() {
        val t = TicketRepository.create(ana, borrador(titulo = "  Pizarra manchada  "))
        assertNotNull(t)
        assertEquals(1, t!!.id)
        assertEquals("MP-0001", t.codigo)
        assertEquals("Pizarra manchada", t.titulo)
        assertEquals(EstadoTicket.PENDIENTE, t.estado)
        assertEquals(ana.id, t.solicitanteId)
        assertTrue(t.prioridadAutomatica)
        assertEquals(2, t.historial.size)
    }

    @Test
    fun ids_son_consecutivos() {
        val a = TicketRepository.create(ana, borrador())!!
        val b = TicketRepository.create(luis, borrador())!!
        assertEquals(a.id + 1, b.id)
    }

    @Test
    fun crear_rechaza_titulo_o_descripcion_cortos() {
        assertNull(TicketRepository.create(ana, borrador(titulo = "Hola")))
        assertNull(TicketRepository.create(ana, borrador(descripcion = "Muy corta")))
        assertTrue(TicketRepository.tickets.value.isEmpty())
    }

    @Test
    fun responsable_no_puede_crear_tickets() {
        assertNull(TicketRepository.create(jorge, borrador()))
    }

    @Test
    fun prioridad_automatica_alta_por_palabra_peligrosa() {
        val t = TicketRepository.create(
            ana,
            borrador(
                titulo = "Ventana dañada", descripcion = "Hay vidrios rotos en el piso de la sala",
                categoria = Categoria.INFRAESTRUCTURA, subcategoria = "Puertas y ventanas",
                gravedad = Prioridad.BAJA
            )
        )!!
        assertEquals(Prioridad.ALTA, t.prioridad)
    }

    @Test
    fun prioridad_inicial_respeta_la_gravedad_si_es_mayor_que_la_sugerida() {
        val t = TicketRepository.create(ana, borrador(gravedad = Prioridad.ALTA))!!
        assertEquals(Prioridad.ALTA, t.prioridad)
        assertEquals("El funcionario indicó una gravedad mayor a la sugerida.", t.motivoPrioridad)
    }

    @Test
    fun crear_notifica_a_los_administradores() {
        TicketRepository.create(ana, borrador())
        val destinatarios = MessageRepository.notificaciones.value.map { it.paraUserId }.toSet()
        assertEquals(setOf(tomas.id, carla.id), destinatarios)
    }

    @Test
    fun revisar_cambia_a_revisado_y_confirma_la_prioridad() {
        val t = TicketRepository.create(ana, borrador())!!
        assertNull(TicketRepository.review(tomas, t.id, Categoria.TECNOLOGIA, "Proyector", Prioridad.ALTA))
        val r = ticket(t.id)
        assertEquals(EstadoTicket.REVISADO, r.estado)
        assertEquals(Prioridad.ALTA, r.prioridad)
        assertFalse(r.prioridadAutomatica)
        assertEquals(tomas.id, r.adminId)
    }

    @Test
    fun funcionario_no_puede_revisar() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals(
            "No puedes clasificar este ticket.",
            TicketRepository.review(ana, t.id, Categoria.MOBILIARIO, "Pizarra", Prioridad.BAJA)
        )
        assertEquals(EstadoTicket.PENDIENTE, ticket(t.id).estado)
    }

    @Test
    fun operar_sobre_un_ticket_inexistente_da_error() {
        assertEquals("El ticket no existe.", TicketRepository.review(tomas, 99, Categoria.OTRA, "Otra", Prioridad.BAJA))
        assertEquals("El ticket no existe.", TicketRepository.assign(tomas, 99, jorge))
    }

    @Test
    fun asignar_deja_el_ticket_asignado_al_responsable() {
        val t = ticketAsignado()
        assertEquals(EstadoTicket.ASIGNADO, t.estado)
        assertEquals(jorge.id, t.asignadoId)
        assertNotNull(t.fechaAsignacion)
        assertTrue(MessageRepository.notificaciones.value.any { it.paraUserId == jorge.id })
    }

    @Test
    fun no_se_puede_asignar_un_ticket_pendiente() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals("No puedes asignar este ticket.", TicketRepository.assign(tomas, t.id, jorge))
    }

    @Test
    fun no_se_puede_asignar_a_un_funcionario() {
        val t = TicketRepository.create(ana, borrador())!!
        TicketRepository.review(tomas, t.id, Categoria.MOBILIARIO, "Pizarra", Prioridad.MEDIA)
        assertEquals("Esa persona no puede ser responsable.", TicketRepository.assign(tomas, t.id, luis))
    }

    @Test
    fun no_se_puede_asignar_dos_veces_a_la_misma_persona_pero_si_reasignar() {
        val t = ticketAsignado()
        assertEquals("El ticket ya está asignado a esa persona.", TicketRepository.assign(tomas, t.id, jorge))
        assertNull(TicketRepository.assign(tomas, t.id, TestData.marta))
        assertEquals(TestData.marta.id, ticket(t.id).asignadoId)
    }

    @Test
    fun revisar_no_se_hace_con_changeState() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals(
            "Para revisar usa «Revisar y priorizar».",
            TicketRepository.changeState(tomas, t.id, EstadoTicket.REVISADO, "")
        )
    }

    @Test
    fun transicion_no_permitida_da_error() {
        val t = ticketAsignado()
        assertEquals(
            "No puedes cambiar este ticket a «Cerrado».",
            TicketRepository.changeState(tomas, t.id, EstadoTicket.CERRADO, "")
        )
    }

    @Test
    fun flujo_completo_hasta_cerrar() {
        val t = ticketAsignado()

        assertNull(TicketRepository.changeState(jorge, t.id, EstadoTicket.EN_PROCESO, ""))
        assertEquals(EstadoTicket.EN_PROCESO, ticket(t.id).estado)

        assertNull(TicketRepository.changeState(jorge, t.id, EstadoTicket.SOLUCIONADO, "  Se limpió con solvente  "))
        val solucionado = ticket(t.id)
        assertEquals(EstadoTicket.SOLUCIONADO, solucionado.estado)
        assertNotNull(solucionado.fechaSolucion)
        assertEquals(TipoComentario.ACCION_REALIZADA, solucionado.comentarios.last().tipo)
        assertEquals("Se limpió con solvente", solucionado.comentarios.last().texto)

        assertNull(TicketRepository.changeState(tomas, t.id, EstadoTicket.CERRADO, ""))
        val cerrado = ticket(t.id)
        assertEquals(EstadoTicket.CERRADO, cerrado.estado)
        assertNotNull(cerrado.fechaCierre)
        assertTrue(cerrado.estado.esFinal)
    }

    @Test
    fun solucionar_exige_un_detalle() {
        val t = ticketAsignado()
        TicketRepository.changeState(jorge, t.id, EstadoTicket.EN_PROCESO, "")
        assertEquals("Debes escribir un detalle.", TicketRepository.changeState(jorge, t.id, EstadoTicket.SOLUCIONADO, "   "))
        assertEquals(EstadoTicket.EN_PROCESO, ticket(t.id).estado)
    }

    @Test
    fun cancelar_exige_un_detalle() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals("Debes escribir un detalle.", TicketRepository.changeState(ana, t.id, EstadoTicket.CANCELADO, ""))
        assertNull(TicketRepository.changeState(ana, t.id, EstadoTicket.CANCELADO, "Ya no es necesario"))
        assertEquals(EstadoTicket.CANCELADO, ticket(t.id).estado)
    }

    @Test
    fun reabrir_un_ticket_solucionado_limpia_la_fecha_de_solucion() {
        val t = ticketAsignado()
        TicketRepository.changeState(jorge, t.id, EstadoTicket.EN_PROCESO, "")
        TicketRepository.changeState(jorge, t.id, EstadoTicket.SOLUCIONADO, "Listo")

        assertEquals("Debes escribir un detalle.", TicketRepository.changeState(tomas, t.id, EstadoTicket.EN_PROCESO, ""))
        assertNull(TicketRepository.changeState(tomas, t.id, EstadoTicket.EN_PROCESO, "Sigue manchada"))
        val reabierto = ticket(t.id)
        assertEquals(EstadoTicket.EN_PROCESO, reabierto.estado)
        assertNull(reabierto.fechaSolucion)
    }

    @Test
    fun funcionario_puede_agregar_comentario_general() {
        val t = TicketRepository.create(ana, borrador())!!
        assertNull(TicketRepository.addComment(ana, t.id, "  Sigue igual  ", TipoComentario.GENERAL))
        assertEquals("Sigue igual", ticket(t.id).comentarios.last().texto)
    }

    @Test
    fun comentario_vacio_es_rechazado() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals("El comentario está vacío.", TicketRepository.addComment(ana, t.id, "   ", TipoComentario.GENERAL))
    }

    @Test
    fun tipos_especiales_de_comentario_son_solo_para_el_responsable() {
        val t = ticketAsignado()
        assertEquals(
            "Ese tipo de comentario es solo para el responsable.",
            TicketRepository.addComment(ana, t.id, "Necesito pintura", TipoComentario.REQUIERE_MATERIAL)
        )
        assertNull(TicketRepository.addComment(jorge, t.id, "Necesito pintura", TipoComentario.REQUIERE_MATERIAL))
        assertTrue(ticket(t.id).requiereMateriales)
    }

    @Test
    fun no_se_comenta_un_ticket_ajeno_ni_uno_final() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals("No puedes comentar este ticket.", TicketRepository.addComment(luis, t.id, "hola", TipoComentario.GENERAL))
        TicketRepository.changeState(ana, t.id, EstadoTicket.CANCELADO, "No aplica")
        assertEquals("No puedes comentar este ticket.", TicketRepository.addComment(ana, t.id, "hola", TipoComentario.GENERAL))
    }

    @Test
    fun evidencia_solo_cuando_el_responsable_esta_en_proceso() {
        val t = ticketAsignado()
        assertEquals("No puedes adjuntar evidencia ahora.", TicketRepository.addEvidence(jorge, t.id, "foto1.jpg"))
        TicketRepository.changeState(jorge, t.id, EstadoTicket.EN_PROCESO, "")
        assertNull(TicketRepository.addEvidence(jorge, t.id, "foto1.jpg"))
        assertEquals(listOf("foto1.jpg"), ticket(t.id).evidencias)
    }

    @Test
    fun edicion_sin_cambios_es_rechazada() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals("No hay cambios para guardar.", TicketRepository.updateByFuncionario(ana, t.id, "", t.gravedad, emptyList()))
    }

    @Test
    fun edicion_con_detalle_corto_es_rechazada() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals("Detalle: mínimo 10 caracteres.", TicketRepository.updateByFuncionario(ana, t.id, "corto", t.gravedad, emptyList()))
    }

    @Test
    fun edicion_agrega_detalle_y_fotos() {
        val t = TicketRepository.create(ana, borrador())!!
        assertNull(TicketRepository.updateByFuncionario(ana, t.id, "Ahora también tiene rayones", t.gravedad, listOf("f1.jpg", "f2.jpg")))
        val r = ticket(t.id)
        assertEquals(TipoComentario.DETALLE_FUNCIONARIO, r.comentarios.last().tipo)
        assertEquals(listOf("f1.jpg", "f2.jpg"), r.fotos)
    }

    @Test
    fun subir_la_gravedad_eleva_la_prioridad_automatica() {
        val t = TicketRepository.create(ana, borrador(gravedad = Prioridad.BAJA))!!
        assertEquals(Prioridad.BAJA, t.prioridad)
        assertNull(TicketRepository.updateByFuncionario(ana, t.id, "", Prioridad.ALTA, emptyList()))
        assertEquals(Prioridad.ALTA, ticket(t.id).prioridad)
    }

    @Test
    fun nuevo_detalle_peligroso_eleva_la_prioridad() {
        val t = TicketRepository.create(ana, borrador(gravedad = Prioridad.BAJA))!!
        assertNull(TicketRepository.updateByFuncionario(ana, t.id, "Hay cables pelados cerca del enchufe", t.gravedad, emptyList()))
        assertEquals(Prioridad.ALTA, ticket(t.id).prioridad)
    }

    @Test
    fun prioridad_confirmada_por_ti_no_se_modifica_automaticamente() {
        val t = TicketRepository.create(ana, borrador(gravedad = Prioridad.BAJA))!!
        TicketRepository.review(tomas, t.id, Categoria.MOBILIARIO, "Pizarra", Prioridad.BAJA)
        TicketRepository.updateByFuncionario(ana, t.id, "Hay cables pelados cerca del enchufe", t.gravedad, emptyList())
        assertEquals(Prioridad.BAJA, ticket(t.id).prioridad)
    }

    @Test
    fun maximo_doce_fotos_por_reporte() {
        val t = TicketRepository.create(ana, borrador(fotos = List(10) { "f$it.jpg" }))!!
        assertEquals(
            "El reporte puede tener como máximo 12 fotos.",
            TicketRepository.updateByFuncionario(ana, t.id, "", t.gravedad, listOf("a.jpg", "b.jpg", "c.jpg"))
        )
        assertNull(TicketRepository.updateByFuncionario(ana, t.id, "", t.gravedad, listOf("a.jpg", "b.jpg")))
        assertEquals(12, ticket(t.id).fotos.size)
    }

    @Test
    fun solo_el_dueno_edita_y_solo_si_esta_en_curso() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals(
            "Solo puedes editar tus reportes activos.",
            TicketRepository.updateByFuncionario(luis, t.id, "Detalle suficientemente largo", t.gravedad, emptyList())
        )
    }

    @Test
    fun solicitar_informacion_usa_el_plazo_de_la_prioridad() {
        val t = TicketRepository.create(ana, borrador(gravedad = Prioridad.ALTA))!!
        assertNull(TicketRepository.requestInfo(tomas, t.id, "¿Cuántas pizarras están afectadas?"))
        val s = ticket(t.id).solicitudPendiente!!
        assertEquals(2, s.plazoHoras)
        assertEquals(tomas.id, s.adminId)
    }

    @Test
    fun no_se_puede_pedir_info_con_una_solicitud_pendiente() {
        val t = TicketRepository.create(ana, borrador())!!
        TicketRepository.requestInfo(tomas, t.id, "¿Cuántas pizarras están afectadas?")
        assertNotNull(TicketRepository.requestInfo(tomas, t.id, "¿Y en qué sala están?"))
        assertEquals(1, ticket(t.id).solicitudesInfo.size)
    }

    @Test
    fun solicitar_info_con_mensaje_corto_falla() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals(
            "Explica qué información necesitas: mínimo 10 caracteres.",
            TicketRepository.requestInfo(tomas, t.id, "¿Cuál?")
        )
    }

    @Test
    fun responder_info_a_tiempo() {
        val t = TicketRepository.create(ana, borrador())!!
        TicketRepository.requestInfo(tomas, t.id, "¿Cuántas pizarras están afectadas?")
        assertNull(TicketRepository.answerInfo(ana, t.id, "Son dos pizarras en total"))
        val r = ticket(t.id)
        assertNull(r.solicitudPendiente)
        assertEquals(TipoComentario.RESPUESTA_INFO, r.comentarios.last().tipo)
        assertTrue(r.historial.last().descripcion.endsWith("(dentro del plazo)"))
    }

    @Test
    fun responder_info_fuera_de_plazo_queda_registrado() {
        // Fabricamos una solicitud con fecha 0 (año 1970): ya venció hace mucho
        val vencida = SolicitudInfo(id = 1, adminId = tomas.id, mensaje = "¿Cuántas pizarras?", fecha = 0L, plazoHoras = 2)
        val base = TicketRepository.create(ana, borrador())!!
        TicketRepository.restore(listOf(base.copy(solicitudesInfo = listOf(vencida))))
        assertNull(TicketRepository.answerInfo(ana, base.id, "Son dos pizarras en total"))
        assertTrue(ticket(base.id).historial.last().descripcion.endsWith("(fuera de plazo)"))
    }

    @Test
    fun responder_sin_solicitud_pendiente_o_siendo_otro_usuario_falla() {
        val t = TicketRepository.create(ana, borrador())!!
        assertEquals("No hay una solicitud pendiente para responder.", TicketRepository.answerInfo(ana, t.id, "Respuesta larga suficiente"))
        TicketRepository.requestInfo(tomas, t.id, "¿Cuántas pizarras están afectadas?")
        assertEquals("No hay una solicitud pendiente para responder.", TicketRepository.answerInfo(luis, t.id, "Respuesta larga suficiente"))
    }

    @Test
    fun respuesta_corta_es_rechazada() {
        val t = TicketRepository.create(ana, borrador())!!
        TicketRepository.requestInfo(tomas, t.id, "¿Cuántas pizarras están afectadas?")
        assertEquals("Respuesta: mínimo 10 caracteres.", TicketRepository.answerInfo(ana, t.id, "dos"))
        assertNotNull(ticket(t.id).solicitudPendiente)
    }
}