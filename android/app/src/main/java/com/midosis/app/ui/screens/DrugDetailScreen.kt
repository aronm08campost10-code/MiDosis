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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MedicationLiquid
import androidx.compose.material.icons.outlined.Vaccines
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.midosis.app.domain.DoseCalculator
import com.midosis.app.model.AgeScheme
import com.midosis.app.model.GroupedDrugItem
import com.midosis.app.model.WeightScheme
import com.midosis.app.ui.theme.MiDosisColors

@Composable
fun DrugDetailScreen(
    drug: GroupedDrugItem,
    onCalculateWeightScheme: (WeightScheme) -> Unit,
    onCalculateAgeScheme: (AgeScheme) -> Unit
) {
    val icon = when (drug.categories.firstOrNull()) {
        "Ampolla" -> Icons.Outlined.Vaccines
        "Gotas" -> Icons.Outlined.WaterDrop
        else -> Icons.Outlined.MedicationLiquid
    }

    val notes = (drug.weightSchemes.mapNotNull { it.note } + drug.ageSchemes.mapNotNull { it.note }).distinct()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tarjeta con nombre y chip de presentación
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MiDosisColors.PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MiDosisColors.OnPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = drug.displayName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MiDosisColors.OnSurface
                    )
                }

                Surface(
                    color = MiDosisColors.PrimaryContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = drug.categories.firstOrNull() ?: "Jarabe",
                        style = MaterialTheme.typography.labelMedium,
                        color = MiDosisColors.OnPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Tarjeta Esquemas registrados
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
                    text = "Esquemas registrados",
                    style = MaterialTheme.typography.titleMedium,
                    color = MiDosisColors.OnSurface
                )

                drug.weightSchemes.forEach { scheme ->
                    Surface(
                        color = MiDosisColors.SurfaceCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MiDosisColors.Outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${DoseCalculator.formatCleanEs(scheme.dosePerKg)} ${scheme.doseUnit}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MiDosisColors.OnSurface
                                )
                                Surface(
                                    color = MiDosisColors.SurfaceMuted,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = scheme.presentation.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MiDosisColors.OnSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = "${scheme.presentationLabel} · Frecuencia ${scheme.frequency}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MiDosisColors.OnSurfaceMuted
                            )

                            scheme.indication?.let { ind ->
                                Text(
                                    text = ind,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MiDosisColors.OnSurfaceMuted
                                )
                            }

                            Button(
                                onClick = { onCalculateWeightScheme(scheme) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MiDosisColors.Primary,
                                    contentColor = MiDosisColors.OnPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Calculate,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Calcular",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }

                drug.ageSchemes.forEach { scheme ->
                    Surface(
                        color = MiDosisColors.SurfaceCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MiDosisColors.Outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Consulta por edad",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MiDosisColors.OnSurface
                                )
                                Surface(
                                    color = MiDosisColors.SurfaceMuted,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = scheme.presentation,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MiDosisColors.OnSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = "${scheme.presentationLabel} · ${scheme.indication}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MiDosisColors.OnSurfaceMuted
                            )

                            Button(
                                onClick = { onCalculateAgeScheme(scheme) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MiDosisColors.Primary,
                                    contentColor = MiDosisColors.OnPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Calculate,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Calcular",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Aviso gris con límites o notas
        if (notes.isNotEmpty()) {
            Surface(
                color = MiDosisColors.SurfaceMuted,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MiDosisColors.Outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MiDosisColors.OnSurfaceMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        notes.forEach { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MiDosisColors.OnSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
