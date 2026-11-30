package com.duoc.madera.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.madera.models.Login
import com.duoc.madera.navigation.Screen
import com.duoc.madera.ui.components.AnimatedWoodButton
import com.duoc.madera.ui.components.AnimatedWoodTextButton
import com.duoc.madera.ui.components.MensajeBanner
import com.duoc.madera.ui.theme.TitleFont
import com.duoc.madera.viewmodels.LoginViewModel
import com.duoc.madera.viewmodels.MainViewModel
import com.duoc.madera.viewmodels.SesionViewModel

@Composable
fun LoginScreen(
    mainViewModel: MainViewModel,
    sesionViewModel: SesionViewModel,
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val mensajeExito by sesionViewModel.mensajeExito.collectAsState()
    val focusManager = LocalFocusManager.current

    // Al iniciar sesión se guarda en DataStore y se navega al catálogo,
    // quitando el login de la pila para que "atrás" no vuelva a él
    val onLoginSuccess: (Login) -> Unit = { login ->
        sesionViewModel.limpiarMensajeExito()
        sesionViewModel.iniciarSesion(login.user)
        mainViewModel.navigateTo(Screen.Catalogo, popUpTo = Screen.Login, inclusive = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Enciclopedia de Maderas",
            fontSize = 28.sp,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = TitleFont)
        )

        Spacer(modifier = Modifier.height(24.dp))

        MensajeBanner(mensaje = mensajeExito, esError = false)
        MensajeBanner(mensaje = estado.errorGeneral, esError = true)

        OutlinedTextField(
            value = estado.user,
            onValueChange = viewModel::onUserChanged,
            label = { Text("Usuario") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Usuario") },
            isError = estado.errores.user != null,
            supportingText = {
                estado.errores.user?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = estado.password,
            onValueChange = viewModel::onPasswordChanged,
            label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            isError = estado.errores.password != null,
            supportingText = {
                estado.errores.password?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = {
                focusManager.clearFocus()
                viewModel.login(onLoginSuccess)
            }),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        AnimatedWoodButton(
            onClick = {
                focusManager.clearFocus()
                viewModel.login(onLoginSuccess)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Iniciar Sesión")
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedWoodTextButton(onClick = {
            sesionViewModel.limpiarMensajeExito()
            mainViewModel.navigateTo(Screen.Registro)
        }) {
            Text("¿No tienes cuenta? Regístrate aquí")
        }
    }
}
