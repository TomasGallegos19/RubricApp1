package com.example.rubricapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable

@Composable
fun GestionDocumentosScreen(
    onNavegarEvaluacion: () -> Unit,
    onNavegarLista: () -> Unit,
    onVolver: () -> Unit
) {
    PantallaBase(
        titulo = "Evaluaciones",
        subtitulo = "Registra y consulta calificaciones",
        onVolver = onVolver
    ) {
        OpcionMenu(
            titulo = "Realizar evaluación",
            descripcion = "Registrar una nueva calificación",
            icono = Icons.Filled.Add,
            onClick = onNavegarEvaluacion
        )

        OpcionMenu(
            titulo = "Evaluaciones guardadas",
            descripcion = "Ver, editar o eliminar registros",
            icono = Icons.AutoMirrored.Filled.List,
            onClick = onNavegarLista
        )
    }
}
