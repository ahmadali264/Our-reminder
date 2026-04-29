package com.example.ourreminder.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(authViewModel: AuthViewModel, onSignedIn: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val signedIn by authViewModel.signedIn.collectAsState()
    if (signedIn) {
        LaunchedEffect(Unit) { onSignedIn() }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp), verticalArrangement = Arrangement.Center) {

            Text(text = if (isSignUp) "Create account" else "Sign in", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))

            error?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { isSignUp = !isSignUp }) {
                    Text(if (isSignUp) "Have an account? Sign in" else "Create account")
                }
                Button(onClick = {
                    error = null
                    if (email.isBlank() || password.isBlank()) {
                        error = "Email and password required"
                        return@Button
                    }
                    if (isSignUp) {
                        authViewModel.signUp(email, password) { ok -> if (!ok) error = "Account already exists" }
                    } else {
                        authViewModel.signIn(email, password) { ok -> if (!ok) error = "Invalid credentials" }
                    }
                }) {
                    Text(if (isSignUp) "Sign up" else "Sign in")
                }
            }
        }
    }
}

