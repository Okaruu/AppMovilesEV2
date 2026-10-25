package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.data.Categoria
import com.fabiancg.bottomappbar.data.Prioridad
import com.fabiancg.bottomappbar.data.PriorityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriorityEngineTest {

    @Test
    fun subcategoria_con_riesgo_asigna_media() {
        val r = PriorityEngine.sugerir(Categoria.INFRAESTRUCTURA, "Puertas y ventanas", "Ventana no cierra", "La ventana del costado no cierra bien")
        assertEquals(Prioridad.MEDIA, r.prioridad)
    }

    @Test
    fun palabra_clave_peligrosa_asigna_alta() {
        val r = PriorityEngine.sugerir(Categoria.INFRAESTRUCTURA, "Puertas y ventanas", "Ventana dañada", "Hay vidrios rotos en el piso de la sala")
        assertEquals(Prioridad.ALTA, r.prioridad)
        assertTrue(r.palabrasDetectadas.contains("vidrios rotos"))
    }

    @Test
    fun detecta_palabras_sin_importar_tildes_ni_mayusculas() {
        val r = PriorityEngine.sugerir(Categoria.INFRAESTRUCTURA, "Gasfitería y baños", "INUNDACIÓN en el baño", "Se salió el agua")
        assertEquals(Prioridad.ALTA, r.prioridad)
    }

    @Test
    fun problema_sin_riesgo_asigna_baja() {
        val r = PriorityEngine.sugerir(Categoria.MOBILIARIO, "Pizarra", "Pizarra manchada", "La pizarra tiene manchas que no salen")
        assertEquals(Prioridad.BAJA, r.prioridad)
    }

    @Test
    fun palabra_de_dano_en_subcategoria_sin_riesgo_asigna_media() {
        val r = PriorityEngine.sugerir(Categoria.TECNOLOGIA, "Proyector", "Proyector no enciende", "El proyector de la sala no enciende")
        assertEquals(Prioridad.MEDIA, r.prioridad)
    }

    @Test
    fun cables_expuestos_en_tecnologia_es_alta() {
        val r = PriorityEngine.sugerir(Categoria.TECNOLOGIA, "Computador o notebook", "Cargador dañado", "El cargador tiene cables pelados")
        assertEquals(Prioridad.ALTA, r.prioridad)
    }

    @Test
    fun mayor_devuelve_la_prioridad_mas_alta() {
        assertEquals(Prioridad.ALTA, PriorityEngine.mayor(Prioridad.MEDIA, Prioridad.ALTA))
        assertEquals(Prioridad.MEDIA, PriorityEngine.mayor(Prioridad.MEDIA, Prioridad.BAJA))
    }
}
