package com.example.rubricapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun EditarPerfilScreen(
    viewModel: AuthViewModel,
    onActualizacionExitosa: () -> Unit,
    onVolver: () -> Unit
) {
    val usuarioActual = viewModel.usuarioActual

    val rol = usuarioActual?.rol ?: "Docente"
    var nombre by remember { mutableStateOf(usuarioActual?.nombre ?: "") }
    var correo by remember { mutableStateOf(usuarioActual?.correo ?: "") }
    var tituloAcademico by remember { mutableStateOf(usuarioActual?.tituloAcademico ?: "") }
    var profesion by remember { mutableStateOf(usuarioActual?.profesion ?: "") }
    var telefono by remember { mutableStateOf(usuarioActual?.telefono ?: "") }

    var mensajeError by remember { mutableStateOf("") }

    PantallaBase(
        titulo = "Mis datos",
        subtitulo = "Perfil de $rol",
        onVolver = onVolver
    ) {
        TarjetaFormulario {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Avatar(nombre = nombre, tamano = 72.dp)
            }

            CampoTexto(
                valor = nombre,
                onCambio = { nombre = it },
                etiqueta = "Nombre completo",
                icono = Icons.Filled.Person
            )

            CampoTexto(
                valor = correo,
                onCambio = { correo = it },
                etiqueta = "Correo electrónico",
                icono = Icons.Filled.Email,
                teclado = KeyboardType.Email
            )

            // Campos dinámicos según el rol
            if (rol == "Docente") {
                CampoTexto(
                    valor = tituloAcademico,
                    onCambio = { tituloAcademico = it },
                    etiqueta = "Título académico",
                    icono = Icons.Filled.School
                )
            } else {
                CampoTexto(
                    valor = profesion,
                    onCambio = { profesion = it },
                    etiqueta = "Profesión",
                    icono = Icons.Filled.Work
                )
                CampoTexto(
                    valor = telefono,
                    onCambio = { telefono = it },
                    etiqueta = "Número de teléfono",
                    icono = Icons.Filled.Phone,
                    teclado = KeyboardType.Phone
                )
            }

            MensajeError(mensajeError)

            BotonPrimario(
                texto = "Guardar cambios",
                onClick = {
                    val validoComun = nombre.isNotBlank() && correo.isNotBlank()
                    val validoRol = if (rol == "Docente") {
                        tituloAcademico.isNotBlank()
                    } else {
                        profesion.isNotBlank() && telefono.isNotBlank()
                    }

                    if (validoComun && validoRol) {
                        viewModel.actualizarDatosUsuario(
                            nombre = nombre,
                            correo = correo,
                            tituloAcademico = tituloAcademico,
                            profesion = profesion,
                            telefono = telefono,
                            onExito = { onActualizacionExitosa() }
                        )
                    } else {
                        mensajeError = "Por favor, complete todos los campos obligatorios."
                    }
                }
            )
        }
    }
}
