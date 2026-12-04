package com.midosis.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.midosis.app.data.MedicationsRepository
import com.midosis.app.domain.DoseCalculator
import com.midosis.app.model.UserRole
import com.midosis.app.model.UserSession
import com.midosis.app.ui.theme.MiDosisColors
import com.midosis.app.ui.theme.MonoTextStyle

@Composable
fun ProfileScreen(
    session: UserSession,
    onChangeRole: (UserRole) -> Unit,
    onLogout: () -> Unit
) {
    var hasExecutedAll by remember { mutableStateOf(false) }
    var testResults by remember {
        mutableStateOf(DoseCalculator.runVerificationSuite().take(3))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tarjeta usuario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MiDosisColors.SurfaceCard),
            border = BorderStroke(1.dp, MiDosisColors.Outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MiDosisColors.PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = session.initials,
                            style = MaterialTheme.typography.titleMedium,
                            color = MiDosisColors.OnPrimaryContainer
                        )
                    }
                    Column {
                        Text(
                            text = session.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MiDosisColors.OnSurface
                        )
                        Text(
                            text = session.credential,
                            style = MaterialTheme.typography.bodySmall,
                            color = MiDosisColors.OnSurfaceMuted
                        )
                    }
                }

                Surface(
                    color = MiDosisColors.PrimaryContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = session.role.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MiDosisColors.OnPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Tarjeta Rol de uso
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MiDosisColors.SurfaceCard),
            border = BorderStroke(1.dp, MiDosisColors.Outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Rol de uso",
                    style = MaterialTheme.typography.titleMedium,
                    color = MiDosisColors.OnSurface
                )

                Surface(
                    color = MiDosisColors.SurfaceMuted,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MiDosisColors.Outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UserRole.entries.forEach { role ->
                            val active = session.role == role
                            Surface(
                                color = if (active) MiDosisColors.Primary else MiDosisColors.SurfaceMuted,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onChangeRole(role) }
                            ) {
                                Text(
                                    text = role.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MiDosisColors.OnPrimary else MiDosisColors.OnSurfaceMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tarjeta Base de datos - iR_Calculate
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MiDosisColors.SurfaceCard),
            border = BorderStroke(1.dp, MiDosisColors.Outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Base de datos – iR_Calculate",
                    style = MaterialTheme.typography.titleMedium,
                    color = MiDosisColors.OnSurface
                )
                CountRow("Jarabe por peso", MedicationsRepository.jarabePesoCount)
                HorizontalDivider(color = MiDosisColors.Outline)
                CountRow("Jarabe por edad", MedicationsRepository.jarabeEdadCount)
                HorizontalDivider(color = MiDosisColors.Outline)
                CountRow("Gotas", MedicationsRepository.gotasCount)
                HorizontalDivider(color = MiDosisColors.Outline)
                CountRow("Ampolla", MedicationsRepository.ampollaCount)
                HorizontalDivider(color = MiDosisColors.Outline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.titleMedium,
                        color = MiDosisColors.OnSurface
                    )
                    Text(
                        text = MedicationsRepository.totalCount.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MiDosisColors.OnPrimaryContainer
                    )
                }
            }
        }

        // Tarjeta Verificación del sistema (CP01-CP08)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MiDosisColors.SurfaceCard),
            border = BorderStroke(1.dp, MiDosisColors.Outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Verificación del sistema (CP01–CP08)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MiDosisColors.OnSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (hasExecutedAll) {
                        val passed = testResults.count { it.passed }
                        Surface(
                            color = MiDosisColors.SuccessSurface,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "$passed/${testResults.size} OK",
                                style = MaterialTheme.typography.labelSmall,
                                color = MiDosisColors.SuccessText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        testResults = DoseCalculator.runVerificationSuite()
                        hasExecutedAll = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MiDosisColors.PrimaryContainer,
                        contentColor = MiDosisColors.OnPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Ejecutar pruebas",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MiDosisColors.Outline),
                    color = MiDosisColors.SurfaceCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MiDosisColors.SurfaceMuted)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("Caso", style = MaterialTheme.typography.labelSmall, color = MiDosisColors.OnSurfaceMuted, modifier = Modifier.weight(0.9f))
                            Text("Esperado", style = MaterialTheme.typography.labelSmall, color = MiDosisColors.OnSurfaceMuted, modifier = Modifier.weight(1.2f))
                            Text("Obtenido", style = MaterialTheme.typography.labelSmall, color = MiDosisColors.OnSurfaceMuted, modifier = Modifier.weight(1.2f))
                            Text("Estado", style = MaterialTheme.typography.labelSmall, color = MiDosisColors.OnSurfaceMuted, modifier = Modifier.weight(0.7f))
                        }

                        testResults.forEach { row ->
                            HorizontalDivider(color = MiDosisColors.Outline)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(row.code, style = MonoTextStyle, color = MiDosisColors.OnSurface, modifier = Modifier.weight(0.9f))
                                Text(row.expected, style = MaterialTheme.typography.bodySmall, color = MiDosisColors.OnSurface, modifier = Modifier.weight(1.2f))
                                Text(row.obtained, style = MaterialTheme.typography.bodySmall, color = MiDosisColors.OnSurface, modifier = Modifier.weight(1.2f))
                                Box(modifier = Modifier.weight(0.7f)) {
                                    Surface(
                                        color = if (row.passed) MiDosisColors.SuccessSurface else MiDosisColors.ErrorSurface,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = if (row.passed) "OK" else "ERR",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (row.passed) MiDosisColors.SuccessText else MiDosisColors.ErrorText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Botón secundario Cerrar sesión
        OutlinedButton(
            onClick = onLogout,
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
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Cerrar sesión",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Text(
            text = "MiDosis · Prototipo académico",
            style = MaterialTheme.typography.bodySmall,
            color = MiDosisColors.OnSurfaceMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun CountRow(label: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MiDosisColors.OnSurfaceMuted
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MiDosisColors.OnSurface
        )
    }
}
