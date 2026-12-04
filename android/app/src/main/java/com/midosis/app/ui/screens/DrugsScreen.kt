package com.midosis.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MedicationLiquid
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Vaccines
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midosis.app.data.MedicationsRepository
import com.midosis.app.model.GroupedDrugItem
import com.midosis.app.ui.theme.MiDosisColors

private val CATALOG_FILTERS = listOf("Todos", "Jarabe", "Por edad", "Gotas", "Ampolla")

@Composable
fun DrugsScreen(
    onSelectDrug: (GroupedDrugItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("Todos") }

    val allDrugs = remember { MedicationsRepository.getGroupedDrugs() }

    val filteredDrugs = remember(allDrugs, query, activeFilter) {
        val q = query.trim().lowercase()
        allDrugs.filter { drug ->
            val catOk = activeFilter == "Todos" || drug.categories.contains(activeFilter)
            if (!catOk) return@filter false
            if (q.isNotEmpty()) {
                drug.displayName.lowercase().contains(q) || drug.subtitle.lowercase().contains(q)
            } else {
                true
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.size(4.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text("Buscar medicamento…", color = MiDosisColors.OnSurfaceMuted)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MiDosisColors.OnSurfaceMuted
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MiDosisColors.Primary,
                    unfocusedBorderColor = MiDosisColors.OutlineStrong,
                    focusedContainerColor = MiDosisColors.SurfaceCard,
                    unfocusedContainerColor = MiDosisColors.SurfaceCard
                )
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CATALOG_FILTERS.forEach { chip ->
                    val active = activeFilter == chip
                    Surface(
                        color = if (active) MiDosisColors.Primary else MiDosisColors.SurfaceCard,
                        shape = RoundedCornerShape(999.dp),
                        border = if (active) null else BorderStroke(1.dp, MiDosisColors.Outline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { activeFilter = chip }
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) MiDosisColors.OnPrimary else MiDosisColors.OnSurfaceMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        items(filteredDrugs, key = { it.key }) { drug ->
            val icon = when (drug.categories.firstOrNull()) {
                "Ampolla" -> Icons.Outlined.Vaccines
                "Gotas" -> Icons.Outlined.WaterDrop
                else -> Icons.Outlined.MedicationLiquid
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectDrug(drug) },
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
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MiDosisColors.PrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MiDosisColors.OnPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = drug.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MiDosisColors.OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = drug.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MiDosisColors.OnSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = MiDosisColors.OnSurfaceMuted
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.size(16.dp))
        }
    }
}
