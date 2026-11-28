package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.TestData.ana
import com.fabiancg.bottomappbar.TestData.carla
import com.fabiancg.bottomappbar.TestData.jorge
import com.fabiancg.bottomappbar.TestData.luis
import com.fabiancg.bottomappbar.TestData.tomas
import com.fabiancg.bottomappbar.data.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class MessageRepositoryTest {

    @Before
    fun empezarLimpio() {
        MessageRepository.restore(emptyList(), emptyList(), emptyList())
    }

    private fun conversacion(id: Int) = MessageRepository.conversaciones.value.first { it.id == id }

    private fun nuevaConversacion(): Conversacion {
        val (error, id) = MessageRepository.nuevaConversacion(ana, tomas, "Proyector roto", "El proyector de la sala 3 no enciende")
        assertNull(error)
        return conversacion(id!!)
    }

    @Test
    fun notify_agrega_notificaciones_con_ids_crecientes() {
        MessageRepository.notify(ana.id, "Uno", "texto", TipoNotificacion.SISTEMA)
        MessageRepository.notify(ana.id, "Dos", "texto", TipoNotificacion.SISTEMA)
        assertEquals(listOf(1, 2), MessageRepository.notificaciones.value.map { it.id })
        assertFalse(MessageRepository.notificaciones.value.first().leida)
    }

    @Test
    fun notifyAdmins_llega_a_todos_menos_al_autor() {
        MessageRepository.notifyAdmins("Aviso", "texto", TipoNotificacion.SISTEMA, deUserId = tomas.id)
        assertEquals(listOf(carla.id), MessageRepository.notificaciones.value.map { it.paraUserId })
    }

    @Test
    fun markRead_solo_marca_las_del_dueno() {
        MessageRepository.notify(ana.id, "Para Ana", "x", TipoNotificacion.SISTEMA)
        MessageRepository.markRead(luis.id, 1)
        assertFalse(MessageRepository.notificaciones.value.first().leida)
        MessageRepository.markRead(ana.id, 1)
        assertTrue(MessageRepository.notificaciones.value.first().leida)
    }

    @Test
    fun markAllRead_marca_solo_las_del_usuario() {
        MessageRepository.notify(ana.id, "A1", "x", TipoNotificacion.SISTEMA)
        MessageRepository.notify(ana.id, "A2", "x", TipoNotificacion.SISTEMA)
        MessageRepository.notify(luis.id, "L1", "x", TipoNotificacion.SISTEMA)
        MessageRepository.markAllRead(ana.id)
        val porUsuario = MessageRepository.notificaciones.value.groupBy { it.paraUserId }
        assertTrue(porUsuario.getValue(ana.id).all { it.leida })
        assertTrue(porUsuario.getValue(luis.id).none { it.leida })
    }

    @Test
    fun registrar_contacto_guarda_el_registro_y_avisa_al_admin() {
        MessageRepository.registrarContacto(ana, tomas, TipoContacto.LLAMADA)
        val registro = MessageRepository.contactos.value.single()
        assertEquals(ana.id, registro.funcionarioId)
        assertEquals(tomas.id, registro.adminId)

        val aviso = MessageRepository.notificaciones.value.single()
        assertEquals(tomas.id, aviso.paraUserId)
        assertEquals("Ana Torres intentó llamarte", aviso.titulo)
    }

    @Test
    fun titulo_de_la_notificacion_depende_del_tipo_de_contacto() {
        MessageRepository.registrarContacto(ana, tomas, TipoContacto.CORREO)
        MessageRepository.registrarContacto(ana, tomas, TipoContacto.MENSAJE)
        assertEquals(
            listOf("Ana Torres te escribió un correo", "Nuevo mensaje de Ana Torres"),
            MessageRepository.notificaciones.value.map { it.titulo }
        )
    }

    @Test
    fun nueva_conversacion_valida() {
        val c = nuevaConversacion()
        assertTrue(c.abierta)
        assertEquals(ana.id, c.funcionarioId)
        assertEquals(tomas.id, c.adminId)
        assertTrue(c.noLeidaAdmin)
        assertFalse(c.noLeidaFuncionario)
        assertEquals(1, c.mensajes.size)
    }

    @Test
    fun admin_no_inicia_conversaciones() {
        val (error, id) = MessageRepository.nuevaConversacion(carla, tomas, "Asunto", "Mensaje suficientemente largo")
        assertEquals("Los administradores responden desde «Mensajes».", error)
        assertNull(id)
    }

    @Test
    fun destinatario_debe_ser_admin() {
        val (error, id) = MessageRepository.nuevaConversacion(ana, jorge, "Asunto", "Mensaje suficientemente largo")
        assertEquals("Destinatario no válido.", error)
        assertNull(id)
    }

    @Test
    fun asunto_y_mensaje_deben_tener_largo_minimo() {
        assertEquals("Asunto: mínimo 4 caracteres.",
            MessageRepository.nuevaConversacion(ana, tomas, "Hi", "Mensaje suficientemente largo").first)
        assertEquals("Mensaje: mínimo 10 caracteres.",
            MessageRepository.nuevaConversacion(ana, tomas, "Asunto", "corto").first)
        assertTrue(MessageRepository.conversaciones.value.isEmpty())
    }

    @Test
    fun mensaje_inicial_se_recorta_a_500_caracteres() {
        val (_, id) = MessageRepository.nuevaConversacion(ana, tomas, "Asunto", "x".repeat(800))
        assertEquals(500, conversacion(id!!).mensajes.first().texto.length)
    }

    @Test
    fun admin_responde_y_marca_no_leida_para_el_funcionario() {
        val c = nuevaConversacion()
        assertNull(MessageRepository.responder(tomas, c.id, "  Lo reviso hoy mismo  "))
        val r = conversacion(c.id)
        assertEquals(2, r.mensajes.size)
        assertEquals("Lo reviso hoy mismo", r.mensajes.last().texto)
        assertTrue(r.noLeidaFuncionario)
        assertFalse(r.noLeidaAdmin)
    }

    @Test
    fun responder_errores_comunes() {
        val c = nuevaConversacion()
        assertEquals("La conversación no existe.", MessageRepository.responder(ana, 99, "hola"))
        assertEquals("No tienes acceso a esta conversación.", MessageRepository.responder(luis, c.id, "hola"))
        assertEquals("El mensaje está vacío.", MessageRepository.responder(ana, c.id, "   "))
    }

    @Test
    fun solo_un_admin_puede_cerrar() {
        val c = nuevaConversacion()
        assertEquals("Solo un administrador puede cerrar mensajes.", MessageRepository.cerrar(ana, c.id))
        assertEquals("La conversación no existe.", MessageRepository.cerrar(tomas, 99))
    }

    @Test
    fun cerrar_una_conversacion_la_bloquea_y_avisa() {
        val c = nuevaConversacion()
        assertNull(MessageRepository.cerrar(tomas, c.id))
        val r = conversacion(c.id)
        assertFalse(r.abierta)
        assertNotNull(r.fechaCierre)
        assertEquals("La conversación ya estaba cerrada.", MessageRepository.cerrar(tomas, c.id))
        assertEquals(
            "La conversación está cerrada. Envía una nueva solicitud de mensaje.",
            MessageRepository.responder(ana, c.id, "¿Sigue ahí?")
        )
    }

    @Test
    fun borrar_cerradas_solo_el_admin_y_solo_las_cerradas() {
        val abierta = nuevaConversacion()
        val (_, idCerrada) = MessageRepository.nuevaConversacion(ana, tomas, "Otro tema", "Necesito ayuda con otra cosa")
        MessageRepository.cerrar(tomas, idCerrada!!)

        assertEquals(0, MessageRepository.borrarCerradas(ana))
        assertEquals(1, MessageRepository.borrarCerradas(tomas))
        assertEquals(listOf(abierta.id), MessageRepository.conversaciones.value.map { it.id })
    }
}