package com.example.rubricapp.ui


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun CrearRubricaScreen(
    viewModel: AuthViewModel,
    onRubricaCreada: () -> Unit,
    onVolver: () -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var exigenciaStr by remember { mutableStateOf("60") }
    var mensajeError by remember { mutableStateOf("") }

    val niveles = remember {
        mutableStateListOf(
            "Excelente" to "5",
            "Logrado" to "4",
            "Bien" to "3",
            "Insuficiente" to "1"
        )
    }

    val criterios = remember {
        mutableStateListOf(
            "Dominio y claridad del contenido",
            "Organización y presentación"
        )
    }

    PantallaBase(
        titulo = "Crear rúbrica",
        subtitulo = "Define niveles de puntaje y criterios",
        onVolver = onVolver
    ) {
        TarjetaFormulario {
            CampoTexto(
                valor = titulo,
                onCambio = { titulo = it },
                etiqueta = "Título de la rúbrica (ej: Disertación)",
                icono = Icons.Filled.Title
            )

            CampoTexto(
                valor = descripcion,
                onCambio = { descripcion = it },
                etiqueta = "Descripción (opcional)",
                icono = Icons.Filled.Description
            )

            CampoTexto(
                valor = exigenciaStr,
                onCambio = { exigenciaStr = it },
                etiqueta = "Porcentaje de exigencia para nota 4,0 (ej: 60)",
                icono = Icons.Filled.Percent,
                teclado = KeyboardType.Number
            )

            HorizontalDivider()

            // --- SECCIÓN DE NIVELES DE LOGRO ---
            Text(
                text = "Niveles de logro y puntaje",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            niveles.forEachIndexed { index, (etiqueta, puntos) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampoTexto(
                        valor = etiqueta,
                        onCambio = { niveles[index] = it to puntos },
                        etiqueta = "Nivel ${index + 1}",
                        modifier = Modifier.weight(1.6f)
                    )
                    CampoTexto(
                        valor = puntos,
                        onCambio = { niveles[index] = etiqueta to it },
                        etiqueta = "Pts",
                        modifier = Modifier.weight(0.9f),
                        teclado = KeyboardType.Decimal
                    )
                    if (niveles.size > 2) {
                        IconButton(
                            onClick = { niveles.removeAt(index) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Eliminar nivel",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { niveles.add("" to "0") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Añadir nivel de logro")
            }

            HorizontalDivider()

            Text(
                text = "Criterios a evaluar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            criterios.forEachIndexed { index, criterio ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampoTexto(
                        valor = criterio,
                        onCambio = { criterios[index] = it },
                        etiqueta = "Criterio ${index + 1}",
                        modifier = Modifier.weight(1f)
                    )
                    if (criterios.size > 1) {
                        IconButton(
                            onClick = { criterios.removeAt(index) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Eliminar criterio",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { criterios.add("") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Añadir criterio")
            }

            val maxPtsNivel = niveles.mapNotNull { it.second.replace(",", ".").toDoubleOrNull() }.maxOrNull() ?: 0.0
            val criteriosValidosCount = criterios.count { it.isNotBlank() }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Puntaje máximo de la rúbrica: ${(maxPtsNivel * criteriosValidosCount).toInt()} pts ($criteriosValidosCount criterios × ${maxPtsNivel.toInt()} pts)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            MensajeError(mensajeError)

            BotonPrimario(
                texto = "Guardar rúbrica",
                onClick = {
                    val nivelesConvertidos = niveles.mapNotNull { (etiq, ptsStr) ->
                        val pts = ptsStr.trim().replace(",", ".").toDoubleOrNull()
                        if (etiq.isNotBlank() && pts != null && pts >= 0.0) {
                            etiq.trim() to pts
                        } else null
                    }

                    val exigenciaInt = exigenciaStr.trim().toIntOrNull() ?: 60

                    viewModel.crearRubrica(
                        titulo = titulo,
                        descripcion = descripcion,
                        exigenciaPorcentaje = exigenciaInt,
                        nombresCriterios = criterios.toList(),
                        niveles = nivelesConvertidos,
                        onExito = { onRubricaCreada() },
                        onError = { mensajeError = it }
                    )
                }
            )
        }
    }
}