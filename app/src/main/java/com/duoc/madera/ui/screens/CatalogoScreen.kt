package com.duoc.madera.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.madera.data.model.Madera
import com.duoc.madera.models.MaderaFormUiState
import com.duoc.madera.navigation.Screen
import com.duoc.madera.ui.components.AnimatedWoodTextButton
import com.duoc.madera.viewmodels.MaderasViewModel
import com.duoc.madera.viewmodels.MainViewModel
import com.duoc.madera.viewmodels.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    mainViewModel: MainViewModel,
    sesionViewModel: SesionViewModel,
    viewModel: MaderasViewModel = viewModel()
) {
    val maderas by viewModel.maderas.collectAsState()
    val formulario by viewModel.formulario.collectAsState()

    // Android 17 (API 37) pide permiso para conectarse a la red local, donde corre el microservicio.
    // Si el usuario lo concede, se vuelven a cargar las maderas.
    val context = LocalContext.current
    val solicitarPermisoRedLocal = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) viewModel.cargarMaderas()
    }
    LaunchedEffect(Unit) {
        val permiso = Manifest.permission.ACCESS_LOCAL_NETWORK
        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(context, permiso) != PackageManager.PERMISSION_GRANTED
        ) {
            solicitarPermisoRedLocal.launch(permiso)
        }
    }
    val usuario by sesionViewModel.usuarioSesion.collectAsState()
    val foto by sesionViewModel.fotoSesion.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enciclopedia de Maderas") },
                navigationIcon = {
                    // Foto de perfil guardada en el almacenamiento interno
                    val fotoActual = foto
                    if (fotoActual != null) {
                        Image(
                            bitmap = fotoActual.asImageBitmap(),
                            contentDescription = "Foto de perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Sin foto de perfil",
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .size(36.dp)
                        )
                    }
                },
                actions = {
                    AnimatedWoodTextButton(onClick = {
                        sesionViewModel.cerrarSesion()
                        mainViewModel.navigateTo(Screen.Login, popUpTo = Screen.Catalogo, inclusive = true)
                    }) {
                        Text("Salir", color = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        // Botón para agregar una madera nueva (POST al microservicio)
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::abrirNueva) {
                Icon(Icons.Default.Add, contentDescription = "Agregar madera")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "¡Bienvenido, ${usuario.orEmpty()}!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Acceso a la pantalla que consume la API externa (Guía 14)
            OutlinedButton(onClick = { mainViewModel.navigateTo(Screen.Posts) }) {
                Text("Ver posts (API externa)")
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                items(maderas, key = { it.id ?: 0L }) { madera ->
                    MaderaCard(
                        madera = madera,
                        onEditar = { viewModel.abrirEdicion(madera) },
                        onEliminar = { viewModel.eliminar(madera) }
                    )
                }
            }
        }
    }

    // Formulario de agregar/editar, visible solo cuando está abierto
    formulario?.let { form ->
        MaderaFormDialog(
            form = form,
            onNombreChange = viewModel::onNombreChange,
            onTipoChange = viewModel::onTipoChange,
            onDescripcionChange = viewModel::onDescripcionChange,
            onGuardar = viewModel::guardar,
            onCancelar = viewModel::cerrarFormulario
        )
    }
}

// Formulario validado para crear (POST) o editar (PUT) una madera
@Composable
private fun MaderaFormDialog(
    form: MaderaFormUiState,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (form.id == null) "Agregar madera" else "Editar madera") },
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
                    value = form.tipo,
                    onValueChange = onTipoChange,
                    label = { Text("Tipo") },
                    isError = form.errores.tipo != null,
                    supportingText = { form.errores.tipo?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    singleLine = true
                )
                OutlinedTextField(
                    value = form.descripcion,
                    onValueChange = onDescripcionChange,
                    label = { Text("Descripción") },
                    isError = form.errores.descripcion != null,
                    supportingText = { form.errores.descripcion?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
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

// Tarjeta que se expande al tocarla, con los conceptos de estado y animación de la Guía 12
@Composable
private fun MaderaCard(
    madera: Madera,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    // rememberSaveable: la tarjeta sigue abierta aunque se rote la pantalla
    var expandida by rememberSaveable { mutableStateOf(false) }

    // derivedStateOf: texto calculado a partir del estado
    val textoBoton by remember(expandida) {
        derivedStateOf { if (expandida) "Ocultar detalle" else "Ver detalle" }
    }

    // animateColorAsState: el fondo cambia de color suavemente
    val colorAnimado by animateColorAsState(
        targetValue = if (expandida) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 500),
        label = "colorTarjeta"
    )

    Card(
        onClick = { expandida = !expandida },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = colorAnimado)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(madera.nombre, style = MaterialTheme.typography.titleLarge)
            Text(madera.tipo, style = MaterialTheme.typography.bodyMedium)

            AnimatedVisibility(
                visible = expandida,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Text(
                        text = madera.descripcion,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    // Acciones sobre el microservicio: PUT y DELETE
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onEditar) { Text("Editar") }
                        TextButton(onClick = onEliminar) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Text(
                text = textoBoton,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 8.dp)
            )
        }
    }
}
