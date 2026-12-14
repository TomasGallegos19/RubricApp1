package com.example.rubricapp.logic

import kotlin.math.round

class ValidadorEvaluacion {

    fun parsearCalificacion(calificacionStr: String): Double? {
        val limpia = calificacionStr.trim().replace(",", ".")
        return limpia.toDoubleOrNull()
    }

    fun esCalificacionValida(calificacion: Double?): Boolean {
        return calificacion != null && calificacion >= 1.0 && calificacion <= 7.0
    }

    fun estaAprobado(calificacion: Double, notaExigencia: Double = 4.0): Boolean {
        return esCalificacionValida(calificacion) && calificacion >= notaExigencia
    }

    fun calcularPromedio(calificaciones: List<Double>): Double {
        val validas = calificaciones.filter { esCalificacionValida(it) }
        if (validas.isEmpty()) return 0.0
        return validas.average()
    }

    fun calcularNotaDesdePuntaje(
        puntajeObtenido: Double,
        puntajeTotal: Double,
        exigencia: Double = 0.60
    ): Double {
        if (puntajeTotal <= 0.0) return 1.0

        val puntosSeguros = puntajeObtenido.coerceIn(0.0, puntajeTotal)
        val exigenciaSegura = exigencia.coerceIn(0.01, 0.99)
        val puntajeAprobacion = puntajeTotal * exigenciaSegura

        val notaCruda = if (puntosSeguros < puntajeAprobacion) {
            1.0 + 3.0 * (puntosSeguros / puntajeAprobacion)
        } else {
            4.0 + 3.0 * ((puntosSeguros - puntajeAprobacion) / (puntajeTotal - puntajeAprobacion))
        }

        // Redondear a 1 decimal (ej: 5.64 -> 5.6, 5.65 -> 5.7) y asegurar rango 1.0..7.0
        val redondeada = round(notaCruda * 10.0) / 10.0
        return redondeada.coerceIn(1.0, 7.0)
    }

    fun esRubricaValida(
        titulo: String,
        cantidadCriterios: Int,
        cantidadNiveles: Int
    ): Boolean {
        return titulo.isNotBlank() && cantidadCriterios > 0 && cantidadNiveles >= 2
    }
}