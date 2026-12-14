package com.example.rubricapp.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PanelDocenteScreen(
    viewModel: AuthViewModel,
    onNavegarEvaluaciones: () -> Unit,
    onNavegarCrearRubrica: () -> Unit = {},
    onNavegarEditarPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val usuarioActual = viewModel.usuarioActual
    val rol = usuarioActual?.rol ?: "Docente"
    val nombreUsuario = usuarioActual?.nombre?.ifBlank { null } ?: usuarioActual?.correo ?: "Usuario"
    val primerNombre = nombreUsuario.substringBefore(" ")

    LaunchedEffect(Unit) {
        viewModel.cargarFeriados(java.time.LocalDate.now().year)
    }

    PantallaBase(
        titulo = "Hola, $primerNombre",
        subtitulo = "Panel de $rol"
    ) {
        TarjetaFeriados(
            estado = viewModel.estadoFeriados,
            feriados = viewModel.listaFeriados
        )

        OpcionMenu(
            titulo = "Gestión de evaluaciones",
            descripcion = "Registrar y consultar calificaciones",
            icono = Icons.AutoMirrored.Filled.List,
            onClick = onNavegarEvaluaciones
        )

        OpcionMenu(
            titulo = "Crear rúbrica",
            descripcion = "Definir niveles de puntaje y criterios",
            icono = Icons.Filled.AddTask,
            onClick = onNavegarCrearRubrica
        )

        OpcionMenu(
            titulo = "Mis datos",
            descripcion = "Actualizar mi perfil",
            icono = Icons.Filled.Person,
            onClick = onNavegarEditarPerfil
        )

        Spacer(Modifier.height(8.dp))

        BotonPeligro(texto = "Cerrar sesión", onClick = onCerrarSesion)
    }
}