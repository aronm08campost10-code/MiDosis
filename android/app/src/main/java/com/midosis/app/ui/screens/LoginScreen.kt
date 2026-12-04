package com.midosis.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.midosis.app.ui.components.BrandMark
import com.midosis.app.ui.theme.MiDosisColors

@Composable
fun LoginScreen(
    onLogin: (String) -> Unit,
    onContinueAsGuest: () -> Unit
) {
    var credential by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MiDosisColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandMark(size = 56.dp, cornerRadius = 16.dp, iconSize = 32.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "MiDosis",
            style = MaterialTheme.typography.displayLarge,
            color = MiDosisColors.OnSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Cálculo de dosis de medicamentos por peso y edad",
            style = MaterialTheme.typography.bodyMedium,
            color = MiDosisColors.OnSurfaceMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MiDosisColors.SurfaceCard),
            border = BorderStroke(1.dp, MiDosisColors.Outline)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Acceso del personal de salud",
                    style = MaterialTheme.typography.titleLarge,
                    color = MiDosisColors.OnSurface
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Colegiatura o correo",
                        style = MaterialTheme.typography.labelMedium,
                        color = MiDosisColors.OnSurface
                    )
                    OutlinedTextField(
                        value = credential,
                        onValueChange = {
                            credential = it
                            errorMsg = null
                        },
                        placeholder = {
                            Text("CMP 12345 o correo", color = MiDosisColors.OnSurfaceMuted)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MiDosisColors.Primary,
                            unfocusedBorderColor = MiDosisColors.OutlineStrong,
                            focusedContainerColor = MiDosisColors.SurfaceCard,
                            unfocusedContainerColor = MiDosisColors.SurfaceCard
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Contraseña",
                        style = MaterialTheme.typography.labelMedium,
                        color = MiDosisColors.OnSurface
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMsg = null
                        },
                        placeholder = {
                            Text("Ingresa tu contraseña", color = MiDosisColors.OnSurfaceMuted)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                                    tint = MiDosisColors.OnSurfaceMuted
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MiDosisColors.Primary,
                            unfocusedBorderColor = MiDosisColors.OutlineStrong,
                            focusedContainerColor = MiDosisColors.SurfaceCard,
                            unfocusedContainerColor = MiDosisColors.SurfaceCard
                        )
                    )
                }

                if (errorMsg != null) {
                    Surface(
                        color = MiDosisColors.ErrorSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MiDosisColors.Error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MiDosisColors.ErrorText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (credential.isBlank() && password.isBlank()) {
                            errorMsg = "Ingresa tu colegiatura o correo para iniciar sesión, o continúa como invitado."
                        } else {
                            onLogin(credential)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MiDosisColors.Primary,
                        contentColor = MiDosisColors.OnPrimary
                    )
                ) {
                    Text(
                        text = "Iniciar sesión",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = MiDosisColors.Outline)
            Text(
                text = "o",
                style = MaterialTheme.typography.bodySmall,
                color = MiDosisColors.OnSurfaceMuted
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = MiDosisColors.Outline)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onContinueAsGuest,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MiDosisColors.OutlineStrong),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MiDosisColors.SurfaceCard,
                contentColor = MiDosisColors.OnSurface
            )
        ) {
            Text(
                text = "Continuar como invitado",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Prototipo académico. El acceso es de demostración y aún no se verifica con un servidor.",
            style = MaterialTheme.typography.bodySmall,
            color = MiDosisColors.OnSurfaceMuted,
            textAlign = TextAlign.Center
        )
    }
}
