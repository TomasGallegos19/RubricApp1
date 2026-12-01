package com.example.rubricapp.logic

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
}