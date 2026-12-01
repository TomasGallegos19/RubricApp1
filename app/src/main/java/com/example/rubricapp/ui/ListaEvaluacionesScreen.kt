package com.example.rubricapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
<<<<<<< HEAD
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
=======
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
<<<<<<< HEAD
=======
import androidx.compose.ui.unit.sp
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
import com.example.rubricapp.data.Evaluacion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaEvaluacionesScreen(
    viewModel: AuthViewModel,
    onVolver: () -> Unit
) {
    val verdeInstitucional = Color(0xFF1B5E20)
    val verdeClaro = Color(0xFFE8F5E9)

<<<<<<< HEAD
    var evaluacionAEditar by remember { mutableStateOf<Evaluacion?>(null) }
    var nombreEdit by remember { mutableStateOf("") }
    var notaEdit by remember { mutableStateOf("") }
    var comentariosEdit by remember { mutableStateOf("") }
    var mensajeErrorEdit by remember { mutableStateOf<String?>(null) }

=======
    // Cargamos las evaluaciones al iniciar la pantalla
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
    LaunchedEffect(Unit) {
        viewModel.cargarEvaluaciones()
    }

    val listaEvaluaciones = viewModel.listaEvaluaciones

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listado de Evaluaciones", color = Color.White) },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("← Volver", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = verdeInstitucional)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(verdeClaro, Color.White)))
                .padding(paddingValues)
        ) {
            if (listaEvaluaciones.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay evaluaciones registradas aún.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
<<<<<<< HEAD
                    items(listaEvaluaciones, key = { it.id }) { evaluacion ->
=======
                    items(listaEvaluaciones) { evaluacion ->
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Estudiante: ${evaluacion.nombreAlumno}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
<<<<<<< HEAD
                                        color = verdeInstitucional,
                                        modifier = Modifier.weight(1f)
=======
                                        color = verdeInstitucional
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = verdeClaro
                                    ) {
                                        Text(
                                            text = "Nota: ${evaluacion.calificacion}",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = verdeInstitucional
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
<<<<<<< HEAD
                                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)
=======
                                Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Aspectos a mejorar / Comentarios:",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = if (evaluacion.comentarios.isNotBlank()) evaluacion.comentarios else "Sin comentarios adicionales.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.DarkGray
                                )
<<<<<<< HEAD

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = {
                                            evaluacionAEditar = evaluacion
                                            nombreEdit = evaluacion.nombreAlumno
                                            notaEdit = evaluacion.calificacion.toString()
                                            comentariosEdit = evaluacion.comentarios
                                            mensajeErrorEdit = null
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editar evaluación",
                                            tint = verdeInstitucional
                                        )
                                    }

                                    IconButton(
                                        onClick = { viewModel.eliminarEvaluacion(evaluacion) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Eliminar evaluación",
                                            tint = Color(0xFFB71C1C)
                                        )
                                    }
                                }
=======
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
                            }
                        }
                    }
                }
            }
<<<<<<< HEAD

            evaluacionAEditar?.let { actual ->
                AlertDialog(
                    onDismissRequest = { evaluacionAEditar = null },
                    title = { Text("Editar Evaluación") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = nombreEdit,
                                onValueChange = { nombreEdit = it },
                                label = { Text("Nombre del Alumno") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = notaEdit,
                                onValueChange = { notaEdit = it },
                                label = { Text("Calificación (1.0 - 7.0)") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = comentariosEdit,
                                onValueChange = { comentariosEdit = it },
                                label = { Text("Comentarios") }
                            )
                            mensajeErrorEdit?.let { errorMsg ->
                                Text(
                                    text = errorMsg,
                                    color = Color(0xFFB71C1C),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.editarEvaluacion(
                                    evaluacion = actual,
                                    nombreAlumno = nombreEdit,
                                    calificacionStr = notaEdit,
                                    comentarios = comentariosEdit,
                                    onExito = { evaluacionAEditar = null },
                                    onError = { mensajeErrorEdit = it }
                                )
                            }
                        ) {
                            Text("Guardar", color = verdeInstitucional, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { evaluacionAEditar = null }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
=======
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
        }
    }
}