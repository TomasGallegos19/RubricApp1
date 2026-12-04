package com.example.rubricapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rubricapp.data.Evaluacion
import com.example.rubricapp.logic.ValidadorEvaluacion

@Composable
fun ListaEvaluacionesScreen(
    viewModel: AuthViewModel,
    onVolver: () -> Unit
) {
    var evaluacionAEditar by remember { mutableStateOf<Evaluacion?>(null) }
    var evaluacionAEliminar by remember { mutableStateOf<Evaluacion?>(null) }
    var nombreEdit by remember { mutableStateOf("") }
    var notaEdit by remember { mutableStateOf("") }
    var comentariosEdit by remember { mutableStateOf("") }
    var mensajeErrorEdit by remember { mutableStateOf<String?>(null) }

    val validador = remember { ValidadorEvaluacion() }

    LaunchedEffect(Unit) { viewModel.cargarEvaluaciones() }

    val lista = viewModel.listaEvaluaciones

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EncabezadoInstitucional(
            titulo = "Evaluaciones",
            subtitulo = if (lista.size == 1) "1 evaluación registrada"
            else "${lista.size} evaluaciones registradas",
            onVolver = onVolver
        )

        if (lista.isEmpty()) {
            EstadoVacio(
                mensaje = "Aún no hay evaluaciones",
                detalle = "Las que registres aparecerán aquí."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val notas = lista.map { it.calificacion }
                    ResumenEvaluaciones(
                        total = lista.size,
                        promedio = validador.calcularPromedio(notas),
                        aprobados = notas.count { validador.estaAprobado(it) }
                    )
                }
                items(lista, key = { it.id }) { evaluacion ->
                    TarjetaEvaluacion(
                        evaluacion = evaluacion,
                        onEditar = {
                            evaluacionAEditar = evaluacion
                            nombreEdit = evaluacion.nombreAlumno
                            notaEdit = evaluacion.calificacion.toString()
                            comentariosEdit = evaluacion.comentarios
                            mensajeErrorEdit = null
                        },
                        onEliminar = { evaluacionAEliminar = evaluacion }
                    )
                }
            }
        }
    }

    evaluacionAEditar?.let { actual ->
        AlertDialog(
            onDismissRequest = { evaluacionAEditar = null },
            title = { Text("Editar evaluación") },
            text = {
                Column(verticalArrangement = spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nombreEdit,
                        onValueChange = { nombreEdit = it },
                        label = { Text("Nombre del alumno") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notaEdit,
                        onValueChange = { notaEdit = it },
                        label = { Text("Calificación (1,0 - 7,0)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = comentariosEdit,
                        onValueChange = { comentariosEdit = it },
                        label = { Text("Comentarios") },
                        minLines = 2
                    )
                    mensajeErrorEdit?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.editarEvaluacion(
                        evaluacion = actual,
                        nombreAlumno = nombreEdit,
                        calificacionStr = notaEdit,
                        comentarios = comentariosEdit,
                        onExito = { evaluacionAEditar = null },
                        onError = { mensajeErrorEdit = it }
                    )
                }) {
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { evaluacionAEditar = null }) { Text("Cancelar") }
            }
        )
    }

    evaluacionAEliminar?.let { actual ->
        AlertDialog(
            onDismissRequest = { evaluacionAEliminar = null },
            title = { Text("Eliminar evaluación") },
            text = { Text("¿Eliminar la evaluación de ${actual.nombreAlumno}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarEvaluacion(actual)
                    evaluacionAEliminar = null
                }) {
                    Text("Eliminar", color = NotaReprobada, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { evaluacionAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}
