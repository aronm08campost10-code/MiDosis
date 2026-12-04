package com.midosis.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MedicationLiquid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Vaccines
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midosis.app.model.CalculationMode
import com.midosis.app.model.HistoryRecord
import com.midosis.app.ui.theme.MiDosisColors
import com.midosis.app.ui.theme.MonoTextStyle
import java.util.Calendar

private enum class DateFilter(val label: String) {
    TODAY("Hoy"),
    WEEK("Esta semana"),
    MONTH("Mes"),
    ALL("Todo")
}

private fun formatRelativeDateTime(timestamp: Long): String {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val startOfToday = cal.timeInMillis
    val startOfYesterday = startOfToday - 24L * 60 * 60 * 1000

    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val hh = target.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val mm = target.get(Calendar.MINUTE).toString().padStart(2, '0')

    return when {
        timestamp >= startOfToday -> "Hoy, $hh:$mm"
        timestamp >= startOfYesterday -> "Ayer, $hh:$mm"
        else -> "${target.get(Calendar.DAY_OF_MONTH)}/${target.get(Calendar.MONTH) + 1}, $hh:$mm"
    }
}

@Composable
fun HistoryScreen(
    records: List<HistoryRecord>,
    onRecalculate: (HistoryRecord) -> Unit,
    onDelete: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var dateFilter by remember { mutableStateOf(DateFilter.ALL) }

    val filteredRecords = remember(records, query, dateFilter) {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfToday = cal.timeInMillis
        val weekAgo = now - 7L * 24 * 60 * 60 * 1000
        val monthAgo = now - 30L * 24 * 60 * 60 * 1000
        val q = query.trim().lowercase()

        records.filter { rec ->
            val dateOk = when (dateFilter) {
                DateFilter.TODAY -> rec.timestamp >= startOfToday
                DateFilter.WEEK -> rec.timestamp >= weekAgo
                DateFilter.MONTH -> rec.timestamp >= monthAgo
                DateFilter.ALL -> true
            }
            if (!dateOk) return@filter false
            if (q.isNotEmpty()) {
                val hay = "${rec.drugName} ${rec.presentation} ${rec.patientLabel} ${rec.formula}".lowercase()
                hay.contains(q)
            } else {
                true
            }
        }
    }

    val alertCount = records.count { it.hasAlert }
    val ageCount = records.count { it.mode == CalculationMode.AGE }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.size(4.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text("Buscar medicamento o paciente…", color = MiDosisColors.OnSurfaceMuted)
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
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateFilter.entries.forEach { opt ->
                    val active = dateFilter == opt
                    Surface(
                        color = if (active) MiDosisColors.Primary else MiDosisColors.SurfaceCard,
                        shape = RoundedCornerShape(999.dp),
                        border = if (active) null else BorderStroke(1.dp, MiDosisColors.Outline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { dateFilter = opt }
                    ) {
                        Text(
                            text = opt.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) MiDosisColors.OnPrimary else MiDosisColors.OnSurfaceMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                color = MiDosisColors.PrimaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val unit = if (records.size == 1) "cálculo" else "cálculos"
                    Text(
                        text = "Registro local: ${records.size} $unit",
                        style = MaterialTheme.typography.titleMedium,
                        color = MiDosisColors.OnPrimaryContainer
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = MiDosisColors.ErrorSurface,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MiDosisColors.Error)
                        ) {
                            Text(
                                text = "$alertCount con alerta",
                                style = MaterialTheme.typography.labelMedium,
                                color = MiDosisColors.ErrorText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            color = MiDosisColors.SurfaceCard,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MiDosisColors.Outline)
                        ) {
                            Text(
                                text = "$ageCount por edad",
                                style = MaterialTheme.typography.labelMedium,
                                color = MiDosisColors.OnSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (filteredRecords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MiDosisColors.SurfaceCard),
                    border = BorderStroke(1.dp, MiDosisColors.Outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No se encontraron cálculos",
                            style = MaterialTheme.typography.titleMedium,
                            color = MiDosisColors.OnSurface
                        )
                        Text(
                            text = if (records.isEmpty()) {
                                "Guarda un cálculo desde la pestaña Calcular para verlo aquí."
                            } else {
                                "Prueba cambiando el filtro de fecha o el término de búsqueda."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MiDosisColors.OnSurfaceMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredRecords, key = { it.id }) { rec ->
                val icon = when (rec.presentation) {
                    "Ampolla" -> Icons.Outlined.Vaccines
                    "Gotas" -> Icons.Outlined.WaterDrop
                    else -> Icons.Outlined.MedicationLiquid
                }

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
                            verticalAlignment = Alignment.Top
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
                                        .background(
                                            if (rec.hasAlert) MiDosisColors.ErrorSurface else MiDosisColors.PrimaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (rec.hasAlert) MiDosisColors.ErrorText else MiDosisColors.OnPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.drugName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MiDosisColors.OnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatRelativeDateTime(rec.timestamp)} · ${rec.presentation} · ${rec.patientLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MiDosisColors.OnSurfaceMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = rec.resultValue,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (rec.hasAlert) MiDosisColors.ErrorText else MiDosisColors.OnSurface,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        Surface(
                            color = MiDosisColors.SurfaceMuted,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = rec.formula,
                                style = MonoTextStyle,
                                color = MiDosisColors.OnSurfaceMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        HorizontalDivider(color = MiDosisColors.Outline)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MiDosisColors.PrimaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onRecalculate(rec) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        tint = MiDosisColors.OnPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Recalcular",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MiDosisColors.OnPrimaryContainer
                                    )
                                }
                            }

                            IconButton(onClick = { onDelete(rec.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Eliminar registro de ${rec.drugName}",
                                    tint = MiDosisColors.OnSurfaceMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Los cálculos se guardan solo en este dispositivo.",
                style = MaterialTheme.typography.bodySmall,
                color = MiDosisColors.OnSurfaceMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }
    }
}
