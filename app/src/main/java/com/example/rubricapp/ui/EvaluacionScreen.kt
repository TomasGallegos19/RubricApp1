package com.example.rubricapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rubricapp.logic.ValidadorEvaluacion

@Composable
fun EvaluacionScreen(
    viewModel: AuthViewModel,
    onGuardadoExitoso: () -> Unit,
    onVolver: () -> Unit
) {
    var nombreAlumno by remember { mutableStateOf("") }
    var calificacion by remember { mutableStateOf("") }
    var aspectosAMejorar by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    val validador = remember { ValidadorEvaluacion() }
    val notaPrevia = validador.parsearCalificacion(calificacion)
        ?.takeIf { validador.esCalificacionValida(it) }

    PantallaBase(
        titulo = "Nueva evaluación",
        subtitulo = "Escala de 1,0 a 7,0",
        onVolver = onVolver
    ) {
        TarjetaFormulario {
            CampoTexto(
                valor = nombreAlumno,
                onCambio = { nombreAlumno = it },
                etiqueta = "Nombre del alumno",
                icono = Icons.Filled.Person
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoTexto(
                    valor = calificacion,
                    onCambio = { calificacion = it },
                    etiqueta = "Calificación (ej: 5,5)",
                    modifier = Modifier.weight(1f),
                    icono = Icons.Filled.Star,
                    teclado = KeyboardType.Decimal
                )
                if (notaPrevia != null) {
                    InsigniaNota(notaPrevia)
                }
            }

            CampoTexto(
                valor = aspectosAMejorar,
                onCambio = { aspectosAMejorar = it },
                etiqueta = "Aspectos a mejorar / Comentarios",
                unaLinea = false,
                minLineas = 3
            )

            MensajeError(mensajeError)

            BotonPrimario(
                texto = "Guardar y volver",
                onClick = {
                    if (nombreAlumno.isNotBlank() && calificacion.isNotBlank()) {
                        viewModel.guardarEvaluacion(
                            nombreAlumno = nombreAlumno,
                            calificacionStr = calificacion,
                            comentarios = aspectosAMejorar,
                            onExito = { onGuardadoExitoso() },
                            onError = { mensajeError = it }
                        )
                    } else {
                        mensajeError = "Complete el nombre y la calificación."
                    }
                }
            )
        }
    }
}
