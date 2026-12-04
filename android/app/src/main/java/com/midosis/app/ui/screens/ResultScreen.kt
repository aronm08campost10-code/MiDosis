package com.midosis.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MedicationLiquid
import androidx.compose.material.icons.outlined.Vaccines
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.midosis.app.domain.DoseCalculator
import com.midosis.app.model.PresentationType
import com.midosis.app.model.WeightCalculationResult
import com.midosis.app.ui.theme.MiDosisColors
import com.midosis.app.ui.theme.MonoTextStyle

@Composable
fun ResultScreen(
    result: WeightCalculationResult,
    isSaved: Boolean,
    onSaveToHistory: () -> Unit,
    onNewCalculation: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    val scheme = result.scheme
    val presIcon = when (scheme.presentation) {
        PresentationType.AMPOLLA -> Icons.Outlined.Vaccines
        PresentationType.GOTAS -> Icons.Outlined.WaterDrop
        PresentationType.JARABE -> Icons.Outlined.MedicationLiquid
    }

    val totalDoseFormatted = if (result.totalDoseAmount % 1.0 == 0.0) {
        "${result.totalDoseAmount.toInt()} ${scheme.concUnit}"
    } else {
        "${DoseCalculator.formatEs(result.totalDoseAmount, 2)} ${scheme.concUnit}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Banner rojo cuando excede el máximo
        if (result.exceedsMax && scheme.maxVolumeMl != null) {
            Surface(
                color = MiDosisColors.ErrorSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, MiDosisColors.Error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = MiDosisColors.Error,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "ALERTA DE DOSIS MÁXIMA – ${DoseCalculator.formatEs(result.volumeMl, 2)} mL supera el máximo registrado de ${DoseCalculator.formatCleanEs(scheme.maxVolumeMl)} mL para este medicamento.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MiDosisColors.ErrorText
                    )
                }
            }
        }

        // Tarjeta principal
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MiDosisColors.SurfaceCard),
            border = BorderStroke(1.dp, MiDosisColors.Outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MiDosisColors.PrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = presIcon,
                                contentDescription = null,
                                tint = MiDosisColors.OnPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = scheme.presentation.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MiDosisColors.OnSurfaceMuted
                            )
                            Text(
                                text = scheme.drugName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MiDosisColors.OnSurface
                            )
                        }
                    }

                    if (result.exceedsMax) {
                        Surface(
                            color = MiDosisColors.ErrorSurface,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MiDosisColors.Error)
                        ) {
                            Text(
                                text = "Sobre el máximo",
                                style = MaterialTheme.typography.labelMedium,
                                color = MiDosisColors.ErrorText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Surface(
                            color = MiDosisColors.SuccessSurface,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "Calculado",
                                style = MaterialTheme.typography.labelMedium,
                                color = MiDosisColors.SuccessText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Caja azul clara con dosis calculada
                Surface(
                    color = MiDosisColors.PrimaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dosis calculada",
                                style = MaterialTheme.typography.labelMedium,
                                color = MiDosisColors.OnPrimaryContainer
                            )
                            Surface(
                                color = MiDosisColors.SurfaceCard,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, MiDosisColors.Outline)
                            ) {
                                Text(
                                    text = scheme.frequency,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MiDosisColors.OnSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${DoseCalculator.formatEs(result.volumeMl, 2)} mL",
                            style = MaterialTheme.typography.displayLarge,
                            color = MiDosisColors.OnPrimaryContainer
                        )
                    }
                }

                // Barra de límite
                if (result.exceedsMax && scheme.maxVolumeMl != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Límite registrado: ${DoseCalculator.formatCleanEs(scheme.maxVolumeMl)} mL",
                            style = MaterialTheme.typography.labelMedium,
                            color = MiDosisColors.OnSurface
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(MiDosisColors.ErrorSurface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(MiDosisColors.Error)
                            )
                        }
                        Text(
                            text = "0 mL – ${DoseCalculator.formatEs(result.volumeMl, 2)} mL calculado – ${DoseCalculator.formatCleanEs(scheme.maxVolumeMl)} mL",
                            style = MaterialTheme.typography.bodySmall,
                            color = MiDosisColors.ErrorText
                        )
                    }
                }

                // Tres cuadros: Peso, Dosis, Total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        label = "Peso",
                        value = "${DoseCalculator.formatCleanEs(result.weightKg)} kg",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "Dosis",
                        value = "${DoseCalculator.formatCleanEs(scheme.dosePerKg)} ${scheme.doseUnit}",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "Total",
                        value = totalDoseFormatted,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = MiDosisColors.Outline)

                if (!result.exceedsMax) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Dosis total",
                            style = MaterialTheme.typography.bodySmall,
                            color = MiDosisColors.OnSurfaceMuted
                        )
                        Text(
                            text = totalDoseFormatted,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MiDosisColors.OnSurface
                        )
                    }
                    HorizontalDivider(color = MiDosisColors.Outline)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Presentación",
                        style = MaterialTheme.typography.bodySmall,
                        color = MiDosisColors.OnSurfaceMuted
                    )
                    Text(
                        text = scheme.presentationLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MiDosisColors.OnSurface
                    )
                }
            }
        }

        // Tarjeta Cómo se calculó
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
                    text = "Cómo se calculó",
                    style = MaterialTheme.typography.titleMedium,
                    color = MiDosisColors.OnSurface
                )
                Surface(
                    color = MiDosisColors.SurfaceMuted,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, MiDosisColors.Outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = result.formulaText,
                        style = MonoTextStyle,
                        color = MiDosisColors.OnSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Aviso ámbar para múltiples esquemas
        if (scheme.pendingValidation) {
            Surface(
                color = MiDosisColors.WarningSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MiDosisColors.Warning),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MiDosisColors.Warning,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Este medicamento tiene dos esquemas de dosis en la base de datos. Pendiente de validar con el médico asesor.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MiDosisColors.WarningText
                    )
                }
            }
        }

        // Botones de acción
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onSaveToHistory,
                enabled = !isSaved,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSaved) MiDosisColors.SuccessSurface else MiDosisColors.Primary,
                    contentColor = if (isSaved) MiDosisColors.SuccessText else MiDosisColors.OnPrimary,
                    disabledContainerColor = MiDosisColors.SuccessSurface,
                    disabledContentColor = MiDosisColors.SuccessText
                )
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.BookmarkAdded else Icons.Outlined.BookmarkAdd,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isSaved) "Guardado en historial" else "Guardar en historial",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(result.summaryText))
                    copied = true
                },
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
                    imageVector = if (copied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    tint = if (copied) MiDosisColors.Success else MiDosisColors.OnSurface,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (copied) "Resumen copiado" else "Copiar resumen",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            TextButton(
                onClick = onNewCalculation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MiDosisColors.OnPrimaryContainer
                )
            ) {
                Text(
                    text = "Hacer otro cálculo",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Text(
            text = "Verifica siempre con tu criterio clínico.",
            style = MaterialTheme.typography.bodySmall,
            color = MiDosisColors.OnSurfaceMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MiDosisColors.SurfaceMuted,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MiDosisColors.OnSurfaceMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MiDosisColors.OnSurface
            )
        }
    }
}
