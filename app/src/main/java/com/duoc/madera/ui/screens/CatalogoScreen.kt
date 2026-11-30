package com.duoc.madera.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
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
    val isLoading by viewModel.isLoading.collectAsState()
    val formulario by viewModel.formulario.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var categoriaSeleccionada by rememberSaveable { mutableStateOf("Todos") }

    val maderasFiltradas = remember(maderas, searchQuery, categoriaSeleccionada) {
        maderas.filter { madera ->
            val matchQuery = searchQuery.isBlank() ||
                    madera.nombre.contains(searchQuery, ignoreCase = true) ||
                    madera.tipo.contains(searchQuery, ignoreCase = true) ||
                    madera.descripcion.contains(searchQuery, ignoreCase = true)

            val matchCategoria = when (categoriaSeleccionada) {
                "Humedad" -> madera.descripcion.contains("humedad", ignoreCase = true) || madera.descripcion.contains("autoclave", ignoreCase = true)
                "Estructural" -> madera.descripcion.contains("estructural", ignoreCase = true) || madera.descripcion.contains("carga", ignoreCase = true) || madera.descripcion.contains("vigas", ignoreCase = true)
                "Terminaciones" -> madera.descripcion.contains("terminaciones", ignoreCase = true) || madera.descripcion.contains("puertas", ignoreCase = true) || madera.descripcion.contains("interiores", ignoreCase = true)
                else -> true
            }
            matchQuery && matchCategoria
        }
    }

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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Maderas",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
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
                    IconButton(onClick = { mainViewModel.navigateTo(Screen.Calculadora) }) {
                        Icon(Icons.Default.Build, contentDescription = "Calculadora", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    IconButton(onClick = { mainViewModel.navigateTo(Screen.Cotizacion) }) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cotización", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    IconButton(onClick = { mainViewModel.navigateTo(Screen.Proveedores) }) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Proveedores", tint = MaterialTheme.colorScheme.onPrimary)
                    }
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
            FloatingActionButton(
                onClick = viewModel::abrirNueva,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar madera")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Bienvenida y acceso a la pantalla que consume la API externa (Guía 14)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bienvenido, ${usuario.orEmpty()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { mainViewModel.navigateTo(Screen.Posts) }) {
                    Text("Ver posts")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Barra de búsqueda instantánea para la enciclopedia de construcción
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar madera...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Chips de filtrado rápido por uso en construcción
            val categorias = listOf("Todos", "Humedad", "Estructural", "Terminaciones")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categorias.forEach { cat ->
                    FilterChip(
                        selected = categoriaSeleccionada == cat,
                        onClick = { categoriaSeleccionada = cat },
                        label = { Text(cat) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Cargando maderas...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                maderasFiltradas.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (maderas.isEmpty()) "No hay maderas registradas" else "No se encontraron resultados",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (maderas.isEmpty()) {
                                OutlinedButton(onClick = { viewModel.cargarMaderas() }) {
                                    Text("Reintentar / Recargar")
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        // El espacio inferior evita que el botón + tape la última tarjeta
                        contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp)
                    ) {
                        items(maderasFiltradas, key = { it.id ?: 0L }) { madera ->
                            MaderaCard(
                                madera = madera,
                                onVerDetalle = { mainViewModel.navigateToRoute(Screen.DetalleMadera.createRoute(madera.id ?: 0L)) },
                                onEditar = { viewModel.abrirEdicion(madera) },
                                onEliminar = { viewModel.eliminar(madera) }
                            )
                        }
                    }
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

    // Alerta de error si falla la conexión con el backend al guardar/crear
    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = viewModel::limpiarError,
            title = { Text("Aviso de Conexión") },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = viewModel::limpiarError) { Text("Entendido") }
            }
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
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        title = {
            Text(
                if (form.id == null) "Agregar madera" else "Editar madera",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = form.nombre,
                    onValueChange = onNombreChange,
                    label = { Text("Nombre") },
                    isError = form.errores.nombre != null,
                    supportingText = { form.errores.nombre?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.tipo,
                    onValueChange = onTipoChange,
                    label = { Text("Tipo") },
                    isError = form.errores.tipo != null,
                    supportingText = { form.errores.tipo?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.descripcion,
                    onValueChange = onDescripcionChange,
                    label = { Text("Descripción") },
                    isError = form.errores.descripcion != null,
                    supportingText = { form.errores.descripcion?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth()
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

// Tarjeta que se expande al tocarla, con franja de color y badge según la categoría
@Composable
private fun MaderaCard(
    madera: Madera,
    onVerDetalle: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    // rememberSaveable: la tarjeta sigue abierta aunque se rote la pantalla
    var expandida by rememberSaveable { mutableStateOf(false) }

    // animateColorAsState: el fondo cambia de color suavemente
    val colorFondo by animateColorAsState(
        targetValue = if (expandida) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 300),
        label = "colorTarjeta"
    )

    // Badge y color de la franja, detectados según el texto de la descripción
    val (badgeTexto, badgeColor) = when {
        madera.descripcion.contains("humedad", ignoreCase = true) || madera.descripcion.contains("autoclave", ignoreCase = true) ->
            "Humedad" to MaterialTheme.colorScheme.tertiary
        madera.descripcion.contains("estructural", ignoreCase = true) || madera.descripcion.contains("carga", ignoreCase = true) ->
            "Estructural" to MaterialTheme.colorScheme.primary
        madera.descripcion.contains("terminaciones", ignoreCase = true) || madera.descripcion.contains("interiores", ignoreCase = true) ->
            "Terminaciones" to MaterialTheme.colorScheme.secondary
        else -> "General" to MaterialTheme.colorScheme.outline
    }

    Card(
        onClick = { expandida = !expandida },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = colorFondo),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            // Franja de color según la categoría
            Box(
                Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(badgeColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Inicial del nombre en un círculo
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = madera.nombre.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(madera.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(
                            madera.tipo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = badgeTexto,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = expandida,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Recomendación para construcción",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(madera.descripcion, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onVerDetalle,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Ver Ficha Técnica Completa →")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // Acciones sobre el microservicio: PUT y DELETE
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onEditar) { Text("Editar") }
                            TextButton(onClick = onEliminar) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                Icon(
                    imageVector = if (expandida) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expandida) "Ocultar detalle" else "Ver detalle",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(20.dp)
                )
            }
        }
    }
}