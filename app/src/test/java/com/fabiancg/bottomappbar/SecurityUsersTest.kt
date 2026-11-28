package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.data.Role
import com.fabiancg.bottomappbar.data.Security
import com.fabiancg.bottomappbar.data.Users
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SecurityUsersTest {

    @Before fun limpiar() = Users.reset()
    @After fun limpiarDespues() = Users.reset()


    @Test
    fun hash_es_determinista_y_de_64_caracteres_hex() {
        val h = Security.hash("ana@demo.cl", "1234")
        assertEquals(h, Security.hash("ana@demo.cl", "1234"))
        assertEquals(64, h.length)
        assertTrue(h.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun hash_ignora_mayusculas_y_espacios_del_correo() {
        assertEquals(Security.hash("ana@demo.cl", "1234"), Security.hash("  ANA@Demo.CL ", "1234"))
    }

    @Test
    fun hash_distingue_contrasenas_y_correos() {
        assertNotEquals(Security.hash("ana@demo.cl", "1234"), Security.hash("ana@demo.cl", "12345"))
        assertNotEquals(Security.hash("ana@demo.cl", "1234"), Security.hash("luis@demo.cl", "1234"))
    }

    @Test
    fun login_correcto_con_cuenta_demo() {
        val u = Users.authenticate("ana@demo.cl", Users.DEMO_PASSWORD)
        assertNotNull(u)
        assertEquals("Ana Torres", u!!.nombre)
        assertEquals(Role.SOLICITANTE, u.role)
    }

    @Test
    fun login_ignora_mayusculas_y_espacios_en_el_correo() {
        assertNotNull(Users.authenticate("  ANA@demo.cl ", "1234"))
    }

    @Test
    fun login_falla_con_clave_incorrecta_o_correo_inexistente() {
        assertNull(Users.authenticate("ana@demo.cl", "0000"))
        assertNull(Users.authenticate("nadie@demo.cl", "1234"))
    }

    @Test
    fun busqueda_por_id_y_nombre() {
        assertEquals("Tomás Vega", Users.byId(3)?.nombre)
        assertNull(Users.byId(999))
        assertNull(Users.byId(null))
        assertEquals("—", Users.nameOf(999))
    }

    @Test
    fun administradores_y_asignables() {
        assertEquals(setOf(3, 6), Users.admins.map { it.id }.toSet())
        // Asignables: responsables (4 y 5) + el Encargado de TI (3). Carla (6) no.
        assertEquals(setOf(3, 4, 5), Users.asignables.map { it.id }.toSet())
    }

    @Test
    fun registro_crea_un_funcionario_con_datos_normalizados() {
        val u = Users.register("  jUAN   pérez ", "  Docente ", " Juan.Perez@Demo.CL ", "9 8765 4321", "clave123")
        assertEquals("Juan Pérez", u.nombre)              // mayúscula inicial en cada palabra
        assertEquals("Docente", u.cargo)                  // sin espacios sobrantes
        assertEquals("juan.perez@demo.cl", u.email)       // en minúsculas
        assertEquals("+56 9 8765 4321", u.telefono)       // con formato
        assertEquals(Role.SOLICITANTE, u.role)
        assertTrue(u.registrado)
        assertTrue("El id no debe chocar con las cuentas demo", u.id > 100)
    }

    @Test
    fun usuario_registrado_puede_iniciar_sesion_y_su_correo_queda_ocupado() {
        Users.register("Juan Pérez", "Docente", "juan@demo.cl", "987654321", "clave123")
        assertNotNull(Users.authenticate("juan@demo.cl", "clave123"))
        assertNull(Users.authenticate("juan@demo.cl", "otraClave1"))
        assertTrue(Users.emailExists("JUAN@demo.cl"))
    }

    @Test
    fun registros_sucesivos_reciben_ids_distintos() {
        val a = Users.register("Uno Uno", "Cargo", "uno@demo.cl", "911111111", "clave123")
        val b = Users.register("Dos Dos", "Cargo", "dos@demo.cl", "922222222", "clave123")
        assertNotEquals(a.id, b.id)
    }

    @Test
    fun reset_elimina_los_registrados_pero_conserva_los_demo() {
        Users.register("Juan Pérez", "Docente", "juan@demo.cl", "987654321", "clave123")
        Users.reset()
        assertFalse(Users.emailExists("juan@demo.cl"))
        assertTrue(Users.emailExists("ana@demo.cl"))
    }
}