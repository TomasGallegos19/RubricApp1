package com.example.rubricapp

import com.example.rubricapp.logic.ValidadorEvaluacion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorEvaluacionTest {

    private val validador = ValidadorEvaluacion()

    @Test
    fun parsearCalificacion_conPuntoYComa_retornaNumero() {
        assertEquals(5.5, validador.parsearCalificacion("5.5") ?: 0.0, 0.001)
        assertEquals(6.2, validador.parsearCalificacion("6,2") ?: 0.0, 0.001)
    }

    @Test
    fun parsearCalificacion_textoVacioOInvalido_retornaNull() {
        assertNull(validador.parsearCalificacion(""))
        assertNull(validador.parsearCalificacion("   "))
        assertNull(validador.parsearCalificacion("abc"))
    }

    @Test
    fun esCalificacionValida_enRangoUnoASiete_retornaTrue() {
        assertTrue(validador.esCalificacionValida(1.0))
        assertTrue(validador.esCalificacionValida(4.0))
        assertTrue(validador.esCalificacionValida(7.0))
    }

    @Test
    fun esCalificacionValida_fueraDeRangoONull_retornaFalse() {
        assertFalse(validador.esCalificacionValida(0.9))
        assertFalse(validador.esCalificacionValida(7.1))
        assertFalse(validador.esCalificacionValida(null))
    }

    @Test
    fun estaAprobado_segunNotaExigencia_retornaEsperado() {
        assertTrue(validador.estaAprobado(4.0))
        assertTrue(validador.estaAprobado(5.5))
        assertFalse(validador.estaAprobado(3.9))
        assertFalse(validador.estaAprobado(0.5))
    }

    @Test
    fun calcularPromedio_conNotasValidasYVacia_retornaEsperado() {
        assertEquals(5.0, validador.calcularPromedio(listOf(4.0, 6.0)), 0.001)
        assertEquals(5.5, validador.calcularPromedio(listOf(5.5, 8.0, 0.0)), 0.001)
        assertEquals(0.0, validador.calcularPromedio(emptyList()), 0.001)
    }
}