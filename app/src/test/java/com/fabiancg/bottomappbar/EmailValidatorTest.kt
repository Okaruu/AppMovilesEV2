package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.data.Users
import com.fabiancg.bottomappbar.data.Validators
import org.junit.Assert.*
import org.junit.Test

class EmailValidatorTest {

    private fun assertValido(correo: String) =
        assertTrue("Debería ser válido: '$correo'", Validators.esEmailValido(correo))

    private fun assertInvalido(correo: String) =
        assertFalse("Debería ser inválido: '$correo'", Validators.esEmailValido(correo))

    @Test
    fun correos_validos_comunes() {
        listOf(
            "ana@demo.cl", "ana.torres@demo.cl", "ana_torres@demo.cl",
            "ana+mpaz@demo.cl", "ANA@DEMO.CL", "a@b.cl",
            "ana@colegio.edu.cl", "ana@sub-dominio.demo.cl"
        ).forEach { assertValido(it) }
    }

    @Test
    fun espacios_alrededor_se_ignoran() {
        assertValido("  ana@demo.cl  ")
    }

    @Test
    fun rechaza_vacio_o_solo_espacios() {
        assertEquals("Ingresa tu correo", Validators.email(""))
        assertEquals("Ingresa tu correo", Validators.email("    "))
    }

    @Test
    fun rechaza_si_no_hay_exactamente_una_arroba() {
        assertInvalido("ana.demo.cl")
        assertInvalido("ana@@demo.cl")
        assertInvalido("ana@demo@cl")
    }

    @Test
    fun rechaza_parte_local_vacia_o_con_puntos_mal_puestos() {
        assertInvalido("@demo.cl")
        assertInvalido(".ana@demo.cl")
        assertInvalido("ana.@demo.cl")
        assertInvalido("ana..torres@demo.cl")
    }

    @Test
    fun rechaza_caracteres_no_permitidos() {
        assertInvalido("ana torres@demo.cl")
        assertInvalido("ñandú@demo.cl")
        assertInvalido("ana@dem_o.cl")
    }

    @Test
    fun rechaza_dominio_incompleto_o_mal_formado() {
        assertInvalido("ana@")
        assertInvalido("ana@demo")      // falta el .cl
        assertInvalido("ana@demo.")
        assertInvalido("ana@.cl")
        assertInvalido("ana@demo..cl")
    }

    @Test
    fun rechaza_guiones_al_inicio_o_fin() {
        assertInvalido("ana@-demo.cl")
        assertInvalido("ana@demo-.cl")
    }

    @Test
    fun rechaza_tld_corto_o_con_numeros() {
        assertInvalido("ana@demo.c")
        assertInvalido("ana@demo.c0m")
    }

    @Test
    fun parte_local_maximo_64_caracteres() {
        assertValido("a".repeat(64) + "@demo.cl")
        assertInvalido("a".repeat(65) + "@demo.cl")
    }

    @Test
    fun registro_rechaza_correo_ya_registrado() {
        assertEquals("Ya existe una cuenta con ese correo",
            Validators.emailRegistro("ana@demo.cl", yaExiste = true))
        assertNull(Validators.emailRegistro("nuevo@demo.cl", yaExiste = false))
    }

    @Test
    fun existencia_de_correo_ignora_mayusculas_y_espacios() {
        assertTrue(Users.emailExists("ANA@demo.cl"))
        assertTrue(Users.emailExists("  ana@demo.cl "))
        assertFalse(Users.emailExists("nadie@demo.cl"))
    }
}

