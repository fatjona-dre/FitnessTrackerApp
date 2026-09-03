package com.example.fitnesstrackerapp.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fitnesstrackerapp.data.remote.ForgotPasswordRequest
import com.example.fitnesstrackerapp.data.remote.ResetPasswordRequest
import com.example.fitnesstrackerapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(
    onPasswordReset: () -> Unit,
    onBackToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var resetCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    var generatedCode by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    var codeRequested by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Forgot Password",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (!codeRequested) {

            Button(
                onClick = {
                    scope.launch {
                        try {
                            loading = true
                            message = ""

                            val response =
                                RetrofitClient.authApi.forgotPassword(
                                    ForgotPasswordRequest(email)
                                )

                            generatedCode = response.resetCode
                            message = response.message
                            codeRequested = true

                        } catch (e: Exception) {
                            message = "Gabim: ${e.message}"
                        } finally {
                            loading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading
            ) {
                Text(
                    if (loading) "Duke kërkuar..."
                    else "Merr kodin"
                )
            }

        } else {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kodi për resetim: $generatedCode"
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = resetCode,
                onValueChange = { resetCode = it },
                label = { Text("Kodi") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("Password i ri") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    scope.launch {
                        try {
                            loading = true
                            message = ""

                            val response =
                                RetrofitClient.authApi.resetPassword(
                                    ResetPasswordRequest(
                                        email = email,
                                        resetCode = resetCode,
                                        newPassword = newPassword
                                    )
                                )

                            message = response.message
                            onPasswordReset()

                        } catch (e: Exception) {
                            message = "Gabim: ${e.message}"
                        } finally {
                            loading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading
            ) {
                Text(
                    if (loading) "Duke ndryshuar..."
                    else "Ndrysho Password"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onBackToLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kthehu te Login")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (message.isNotEmpty()) {
            Text(message)
        }
    }
}