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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midosis.app.data.MedicationsRepository
import com.midosis.app.domain.DoseCalculator
import com.midosis.app.model.AgeCalculationResult
import com.midosis.app.model.CalculationMode
import com.midosis.app.model.PresentationType
import com.midosis.app.model.WeightScheme
import com.midosis.app.ui.theme.MiDosisColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    calcMode: CalculationMode,
    onModeChange: (CalculationMode) -> Unit,
    presentation: PresentationType,
    onPresentationChange: (PresentationType) -> Unit,
    weightKg: Double,
    onWeightChange: (Double) -> Unit,
    selectedWeightSchemeId: String,
    onSelectWeightScheme: (String) -> Unit,
    onCalculateWeight: (WeightScheme, Double) -> Unit,
    ageYears: Int,
    onAgeChange: (Int) -> Unit,
    selectedAgeSchemeId: String,
    onSelectAgeScheme: (String) -> Unit,
    consultedAgeResult: AgeCalculationResult?,
    onConsultAge: () -> Unit,
    onSaveAgeResult: (AgeCalculationResult) -> Unit,
    savedAgeResultKey: String?
) {
    val filteredSchemes = remember(presentation) {
        MedicationsRepository.weightSchemes.filter { it.presentation == presentation }
    }
    val activeWeightScheme = filteredSchemes.firstOrNull { it.id == selectedWeightSchemeId }
        ?: filteredSchemes.first()

    val activeAgeScheme = MedicationsRepository.ageSchemes.firstOrNull { it.id == selectedAgeSchemeId }
        ?: MedicationsRepository.ageSchemes.first()

    val liveAgeResult = consultedAgeResult ?: DoseCalculator.consultAgeDose(activeAgeScheme, ageYears)
    val isAgeSaved = savedAgeResultKey == "${activeAgeScheme.id}-$ageYears"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Control segmentado superior: Por peso | Por edad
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
                CalculationMode.entries.forEach { mode ->
                    val active = calcMode == mode
                    Surface(
                        color = if (active) MiDosisColors.SurfaceCard else MiDosisColors.SurfaceMuted,
                        shape = RoundedCornerShape(10.dp),
                        border = if (active) BorderStroke(1.dp, MiDosisColors.Outline) else null,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onModeChange(mode) }
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) MiDosisColors.OnSurface else MiDosisColors.OnSurfaceMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                        )
                    }
                }
            }
        }

        if (calcMode == CalculationMode.WEIGHT) {
            // Tarjeta Presentación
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
                        text = "Presentación",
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
                            PresentationType.entries.forEach { pres ->
                                val active = presentation == pres
                                Surface(
                                    color = if (active) MiDosisColors.Primary else MiDosisColors.SurfaceMuted,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onPresentationChange(pres) }
                                ) {
                                    Text(
                                        text = pres.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) MiDosisColors.OnPrimary else MiDosisColors.OnSurfaceMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tarjeta Datos del paciente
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
                    Text(
                        text = "Datos del paciente",
                        style = MaterialTheme.typography.titleMedium,
                        color = MiDosisColors.OnSurface
                    )

                    // Campo Peso corporal
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Peso corporal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MiDosisColors.OnSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StepIconButton(
                                icon = Icons.Filled.Remove,
                                contentDescription = "Disminuir peso en 1 kg",
                                onClick = { onWeightChange((weightKg - 1.0).coerceAtLeast(0.5)) }
                            )

                            var weightText by remember(weightKg) {
                                mutableStateOf(DoseCalculator.formatCleanEs(weightKg).replace(',', '.'))
                            }
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { raw ->
                                    weightText = raw
                                    raw.replace(',', '.').toDoubleOrNull()?.let { parsed ->
                                        onWeightChange(parsed.coerceIn(0.5, 200.0))
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                suffix = {
                                    Text(
                                        text = "kg",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MiDosisColors.OnSurfaceMuted
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MiDosisColors.Primary,
                                    unfocusedBorderColor = MiDosisColors.OutlineStrong
                                )
                            )

                            StepIconButton(
                                icon = Icons.Filled.Add,
                                contentDescription = "Aumentar peso en 1 kg",
                                onClick = { onWeightChange((weightKg + 1.0).coerceAtMost(200.0)) }
                            )
                        }
                        Text(
                            text = "0,5 – 200 kg",
                            style = MaterialTheme.typography.bodySmall,
                            color = MiDosisColors.OnSurfaceMuted
                        )
                    }

                    // Selector Medicamento y dosis
                    var expanded by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Medicamento y dosis",
                            style = MaterialTheme.typography.labelMedium,
                            color = MiDosisColors.OnSurface
                        )
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            val label = "${activeWeightScheme.drugName} · ${DoseCalculator.formatCleanEs(activeWeightScheme.dosePerKg)} ${activeWeightScheme.doseUnit} · ${activeWeightScheme.presentationLabel} · ${activeWeightScheme.frequency}"
                            OutlinedTextField(
                                value = label,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MiDosisColors.Primary,
                                    unfocusedBorderColor = MiDosisColors.OutlineStrong
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(MiDosisColors.SurfaceCard)
                            ) {
                                filteredSchemes.forEach { scheme ->
                                    val optionText = "${scheme.drugName} · ${DoseCalculator.formatCleanEs(scheme.dosePerKg)} ${scheme.doseUnit} · ${scheme.presentationLabel} · ${scheme.frequency}"
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = optionText,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MiDosisColors.OnSurface
                                            )
                                        },
                                        onClick = {
                                            onSelectWeightScheme(scheme.id)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tarjeta gris Previsualización
            Surface(
                color = MiDosisColors.SurfaceMuted,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MiDosisColors.Outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Previsualización",
                        style = MaterialTheme.typography.labelMedium,
                        color = MiDosisColors.OnSurfaceMuted
                    )
                    Text(
                        text = "${DoseCalculator.formatCleanEs(weightKg)} kg · ${activeWeightScheme.drugName} · ${DoseCalculator.formatCleanEs(activeWeightScheme.dosePerKg)} ${activeWeightScheme.doseUnit} · ${activeWeightScheme.presentation.label}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MiDosisColors.OnSurface
                    )
                }
            }

            // Botón principal Calcular dosis
            Button(
                onClick = { onCalculateWeight(activeWeightScheme, weightKg) },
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
                    text = "Calcular dosis",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            // Modo Por edad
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
                    var expandedAge by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Medicamento",
                            style = MaterialTheme.typography.labelMedium,
                            color = MiDosisColors.OnSurface
                        )
                        ExposedDropdownMenuBox(
                            expanded = expandedAge,
                            onExpandedChange = { expandedAge = !expandedAge }
                        ) {
                            OutlinedTextField(
                                value = activeAgeScheme.drugName,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAge)
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MiDosisColors.Primary,
                                    unfocusedBorderColor = MiDosisColors.OutlineStrong
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = expandedAge,
                                onDismissRequest = { expandedAge = false },
                                modifier = Modifier.background(MiDosisColors.SurfaceCard)
                            ) {
                                MedicationsRepository.ageSchemes.forEach { scheme ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = scheme.drugName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MiDosisColors.OnSurface
                                            )
                                        },
                                        onClick = {
                                            onSelectAgeScheme(scheme.id)
                                            expandedAge = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Edad del paciente",
                            style = MaterialTheme.typography.labelMedium,
                            color = MiDosisColors.OnSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StepIconButton(
                                icon = Icons.Filled.Remove,
                                contentDescription = "Disminuir edad en 1 año",
                                onClick = { onAgeChange((ageYears - 1).coerceAtLeast(1)) }
                            )

                            var ageText by remember(ageYears) { mutableStateOf(ageYears.toString()) }
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { raw ->
                                    ageText = raw
                                    raw.toIntOrNull()?.let { parsed ->
                                        onAgeChange(parsed.coerceIn(1, 100))
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                suffix = {
                                    Text(
                                        text = "años",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MiDosisColors.OnSurfaceMuted
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MiDosisColors.Primary,
                                    unfocusedBorderColor = MiDosisColors.OutlineStrong
                                )
                            )

                            StepIconButton(
                                icon = Icons.Filled.Add,
                                contentDescription = "Aumentar edad en 1 año",
                                onClick = { onAgeChange((ageYears + 1).coerceAtMost(100)) }
                            )
                        }
                    }

                    Button(
                        onClick = onConsultAge,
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
                            text = "Consultar dosis",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Tarjeta de resultado por edad
            val bracket = liveAgeResult.bracket
            if (bracket != null) {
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
                                text = "${bracket.ageLabel} · ${liveAgeResult.scheme.drugName.uppercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MiDosisColors.OnSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = MiDosisColors.PrimaryContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = bracket.frequency,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MiDosisColors.OnPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            color = MiDosisColors.PrimaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Volumen",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MiDosisColors.OnPrimaryContainer
                                )
                                Text(
                                    text = bracket.volumeRangeText,
                                    style = MaterialTheme.typography.displayLarge,
                                    color = MiDosisColors.OnPrimaryContainer
                                )
                            }
                        }

                        DetailRow("Dosis", bracket.doseRangeText)
                        HorizontalDivider(color = MiDosisColors.Outline)
                        DetailRow("Presentación", liveAgeResult.scheme.presentationLabel)
                        HorizontalDivider(color = MiDosisColors.Outline)
                        DetailRow("Duración", bracket.duration)
                        HorizontalDivider(color = MiDosisColors.Outline)
                        DetailRow("Indicación", liveAgeResult.scheme.indication)
                        HorizontalDivider(color = MiDosisColors.Outline)
                        DetailRow("Mecanismo", liveAgeResult.scheme.mechanism)

                        OutlinedButton(
                            onClick = { onSaveAgeResult(liveAgeResult) },
                            enabled = !isAgeSaved,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isAgeSaved) MiDosisColors.Success else MiDosisColors.OutlineStrong
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isAgeSaved) MiDosisColors.SuccessSurface else MiDosisColors.SurfaceCard,
                                contentColor = if (isAgeSaved) MiDosisColors.SuccessText else MiDosisColors.OnSurface,
                                disabledContainerColor = MiDosisColors.SuccessSurface,
                                disabledContentColor = MiDosisColors.SuccessText
                            )
                        ) {
                            Icon(
                                imageVector = if (isAgeSaved) Icons.Filled.BookmarkAdded else Icons.Outlined.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isAgeSaved) "Guardado en historial" else "Guardar en historial",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        color = MiDosisColors.SurfaceCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MiDosisColors.OutlineStrong),
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MiDosisColors.OnSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MiDosisColors.OnSurfaceMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MiDosisColors.OnSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
