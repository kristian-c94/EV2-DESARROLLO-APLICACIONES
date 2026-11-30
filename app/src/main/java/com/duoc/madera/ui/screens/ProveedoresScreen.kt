package com.duoc.madera.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.madera.models.ProveedorFormUiState
import com.duoc.madera.viewmodels.ProveedoresViewModel

// Pantalla de proveedores: lista y CRUD contra el microservicio proveedores-api
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProveedoresScreen(
    viewModel: ProveedoresViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val proveedores by viewModel.proveedores.collectAsState()
    val formulario by viewModel.formulario.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Proveedores") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        // Botón para agregar un proveedor (POST)
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::abrirNuevo) {
                Icon(Icons.Default.Add, contentDescription = "Agregar proveedor")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            items(proveedores, key = { it.id ?: 0L }) { proveedor ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(proveedor.nombre, style = MaterialTheme.typography.titleLarge)
                        Text("${proveedor.ciudad} • ${proveedor.telefono}", style = MaterialTheme.typography.bodyMedium)
                        // Acciones sobre el microservicio: PUT y DELETE
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { viewModel.abrirEdicion(proveedor) }) { Text("Editar") }
                            TextButton(onClick = { viewModel.eliminar(proveedor) }) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    // Formulario de agregar/editar, visible solo cuando está abierto
    formulario?.let { form ->
        ProveedorFormDialog(
            form = form,
            onNombreChange = viewModel::onNombreChange,
            onCiudadChange = viewModel::onCiudadChange,
            onTelefonoChange = viewModel::onTelefonoChange,
            onGuardar = viewModel::guardar,
            onCancelar = viewModel::cerrarFormulario
        )
    }
}

// Formulario validado para crear (POST) o editar (PUT) un proveedor
@Composable
private fun ProveedorFormDialog(
    form: ProveedorFormUiState,
    onNombreChange: (String) -> Unit,
    onCiudadChange: (String) -> Unit,
    onTelefonoChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (form.id == null) "Agregar proveedor" else "Editar proveedor") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = form.nombre,
                    onValueChange = onNombreChange,
                    label = { Text("Nombre") },
                    isError = form.errores.nombre != null,
                    supportingText = { form.errores.nombre?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    singleLine = true
                )
                OutlinedTextField(
                    value = form.ciudad,
                    onValueChange = onCiudadChange,
                    label = { Text("Ciudad") },
                    isError = form.errores.ciudad != null,
                    supportingText = { form.errores.ciudad?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    singleLine = true
                )
                OutlinedTextField(
                    value = form.telefono,
                    onValueChange = onTelefonoChange,
                    label = { Text("Teléfono") },
                    isError = form.errores.telefono != null,
                    supportingText = { form.errores.telefono?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = onGuardar) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
