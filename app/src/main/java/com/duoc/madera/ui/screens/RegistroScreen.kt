package com.duoc.madera.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.madera.models.Registro
import com.duoc.madera.ui.components.AnimatedWoodButton
import com.duoc.madera.ui.components.AnimatedWoodTextButton
import com.duoc.madera.ui.components.MensajeBanner
import com.duoc.madera.viewmodels.MainViewModel
import com.duoc.madera.viewmodels.RegistroViewModel
import com.duoc.madera.viewmodels.SesionViewModel

@Composable
fun RegistroScreen(
    mainViewModel: MainViewModel,
    sesionViewModel: SesionViewModel,
    viewModel: RegistroViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val focusManager = LocalFocusManager.current

    // Recurso nativo (Guía 13): abre la cámara del sistema mediante un Intent
    // y recibe la foto como Bitmap. No necesita el permiso CAMERA.
    val lanzarCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { imagen: Bitmap? ->
        viewModel.onFotoCapturada(imagen)
    }

    // Segundo recurso nativo: la galería de fotos mediante el selector del sistema.
    // Tampoco necesita permisos; devuelve la Uri de la imagen elegida (o null si se cancela).
    val context = LocalContext.current
    val elegirDeGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) viewModel.onFotoCapturada(cargarImagenReducida(context, uri))
    }

    // Al registrarse se vuelve al login, que muestra el mensaje de éxito
    val onRegistroSuccess: (Registro) -> Unit = {
        sesionViewModel.mostrarMensajeExito("¡Usuario registrado con éxito! Ya puedes iniciar sesión.")
        mainViewModel.navigateBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Crear Cuenta",
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        val foto = estado.foto
        if (foto == null) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Sin foto",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(120.dp)
            )
            Text(
                text = "Aún no has tomado una foto",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            )
            Text(
                text = "${foto.width} × ${foto.height} px",
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { lanzarCamara.launch(null) },
                enabled = foto == null
            ) {
                Text("Tomar foto")
            }
            if (foto == null) {
                OutlinedButton(onClick = {
                    elegirDeGaleria.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                    Text("Galería")
                }
            } else {
                OutlinedButton(onClick = viewModel::eliminarFoto) {
                    Text("Eliminar foto")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        MensajeBanner(mensaje = estado.errorGeneral, esError = true)

        OutlinedTextField(
            value = estado.nombre,
            onValueChange = viewModel::onNombreChanged,
            label = { Text("Nombre") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            isError = estado.errores.nombre != null,
            supportingText = {
                estado.errores.nombre?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = estado.apellido,
            onValueChange = viewModel::onApellidoChanged,
            label = { Text("Apellido") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            isError = estado.errores.apellido != null,
            supportingText = {
                estado.errores.apellido?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = estado.correo,
            onValueChange = viewModel::onCorreoChanged,
            label = { Text("Correo Electrónico") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            isError = estado.errores.correo != null,
            supportingText = {
                estado.errores.correo?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = estado.user,
            onValueChange = viewModel::onUserChanged,
            label = { Text("Nombre de Usuario") },
            leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
            isError = estado.errores.user != null,
            supportingText = {
                estado.errores.user?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = estado.contrasenia,
            onValueChange = viewModel::onContraseniaChanged,
            label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            isError = estado.errores.contrasenia != null,
            supportingText = {
                estado.errores.contrasenia?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Checkbox: aceptar términos (Guía 11). Toda la fila es tocable, no solo la casilla
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = estado.aceptaTerminos,
                    role = Role.Checkbox,
                    onValueChange = viewModel::onAceptaTerminosChanged
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = estado.aceptaTerminos,
                onCheckedChange = null
            )
            Spacer(Modifier.width(8.dp))
            Text("Acepto los términos y condiciones")
        }
        estado.errores.terminos?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        AnimatedWoodButton(
            onClick = {
                focusManager.clearFocus()
                viewModel.registrar(onRegistroSuccess)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Registrarse")
        }

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedWoodTextButton(onClick = mainViewModel::navigateBack) {
            Text("Volver al Login")
        }
    }
}

// Lee la imagen elegida en la galería reduciéndola a la mitad (1/2, 1/4, ...) mientras
// ambos lados sigan midiendo al menos 512 px, para no cargar en memoria una foto
// de varios megapíxeles (ej.: 3000×2000 se carga como 1500×1000)
private fun cargarImagenReducida(context: Context, uri: Uri): Bitmap? {
    val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }

    var escala = 1
    while (opciones.outWidth / (escala * 2) >= 512 && opciones.outHeight / (escala * 2) >= 512) {
        escala *= 2
    }

    val opcionesFinales = BitmapFactory.Options().apply { inSampleSize = escala }
    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opcionesFinales) }
}
