package com.duoc.madera.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculadoraScreen(
    onBack: () -> Unit
) {
    var largoStr by rememberSaveable { mutableStateOf("3.2") } // en metros
    var anchoStr by rememberSaveable { mutableStateOf("4") }   // en pulgadas
    var espesorStr by rememberSaveable { mutableStateOf("2") } // en pulgadas
    var cantidadStr by rememberSaveable { mutableStateOf("10") } // piezas
    var precioStr by rememberSaveable { mutableStateOf("12500") } // precio por pie maderero o pieza

    // Cálculos
    val largoM = largoStr.toDoubleOrNull() ?: 0.0
    val anchoPulg = anchoStr.toDoubleOrNull() ?: 0.0
    val espesorPulg = espesorStr.toDoubleOrNull() ?: 0.0
    val cantidad = cantidadStr.toIntOrNull() ?: 0
    val precioUnitario = precioStr.toDoubleOrNull() ?: 0.0

    // Conversión de largo de metros a pies (1 metro = 3.28084 pies)
    val largoPies = largoM * 3.28084

    // Fórmula de Pies Madereros (PM) = (Espesor [pulg] * Ancho [pulg] * Largo [pies] * Cantidad) / 12
    val piesMadererosNetos = if (largoPies > 0 && anchoPulg > 0 && espesorPulg > 0 && cantidad > 0) {
        (espesorPulg * anchoPulg * largoPies * cantidad) / 12.0
    } else {
        0.0
    }

    // Merma de 10%
    val merma = piesMadererosNetos * 0.10
    val piesMadererosConMerma = piesMadererosNetos + merma
    val costoEstimado = piesMadererosConMerma * precioUnitario

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculadora de Materiales") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier =Modifier.width(8.dp))
                        Text("Parámetros de la Madera", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    OutlinedTextField(
                        value = largoStr,
                        onValueChange = { largoStr = it },
                        label = { Text("Largo por pieza (metros)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = anchoStr,
                        onValueChange = { anchoStr = it },
                        label = { Text("Ancho (pulgadas)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = espesorStr,
                        onValueChange = { espesorStr = it },
                        label = { Text("Espesor (pulgadas)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = cantidadStr,
                        onValueChange = { cantidadStr = it },
                        label = { Text("Cantidad de piezas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = precioStr,
                        onValueChange = { precioStr = it },
                        label = { Text("Precio referencial por Pie Maderero ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // Resultados Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Resultado del Cálculo",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    ResultRow("Pies Madereros Netos:", String.format("%.2f PM", piesMadererosNetos))
                    ResultRow("Merma estimada (10%):", String.format("%.2f PM", merma))
                    ResultRow("Total con Merma:", String.format("%.2f PM", piesMadererosConMerma))
                    Spacer(modifier = Modifier.height(4.dp))
                    ResultRow("Costo Estimado Total:", String.format("$ %,.0f", costoEstimado))
                }
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
