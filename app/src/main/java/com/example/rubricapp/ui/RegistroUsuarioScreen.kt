package com.example.rubricapp.ui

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
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun RegistroUsuarioScreen(
    viewModel: AuthViewModel,
    onRegistroExitoso: () -> Unit,
    onVolver: (() -> Unit)? = null   // opcional: ver nota sobre Navegacion.kt
) {
    var rol by remember { mutableStateOf("Docente") }

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var tituloAcademico by remember { mutableStateOf("") }
    var profesion by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    var mensajeError by remember { mutableStateOf("") }

    PantallaBase(
        titulo = "Crear cuenta",
        subtitulo = "Registro institucional",
        onVolver = onVolver
    ) {
        TarjetaFormulario {
            SelectorOpciones(
                opciones = listOf("Docente", "Instructor"),
                seleccionada = rol,
                onSeleccion = { rol = it }
            )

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

            CampoContrasena(
                valor = contrasena,
                onCambio = { contrasena = it }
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
                texto = "Registrarse como $rol",
                onClick = {
                    val camposComunesValidos =
                        nombre.isNotBlank() && correo.isNotBlank() && contrasena.isNotBlank()
                    val camposRolValidos = if (rol == "Docente") {
                        tituloAcademico.isNotBlank()
                    } else {
                        profesion.isNotBlank() && telefono.isNotBlank()
                    }

                    if (camposComunesValidos && camposRolValidos) {
                        viewModel.registrar(
                            nombre = nombre,
                            correo = correo,
                            contrasena = contrasena,
                            rol = rol,
                            tituloAcademico = if (rol == "Docente") tituloAcademico else "",
                            profesion = if (rol == "Instructor") profesion else "",
                            telefono = if (rol == "Instructor") telefono else "",
                            onExito = { onRegistroExitoso() },
                            onError = { mensajeError = it }
                        )
                    } else {
                        mensajeError = "Por favor, complete todos los campos requeridos."
                    }
                }
            )
        }
    }
}
