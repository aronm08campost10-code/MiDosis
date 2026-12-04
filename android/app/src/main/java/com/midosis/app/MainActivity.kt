package com.midosis.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.midosis.app.model.AppTab
import com.midosis.app.ui.components.BrandMark
import com.midosis.app.ui.screens.CalculatorScreen
import com.midosis.app.ui.screens.DrugDetailScreen
import com.midosis.app.ui.screens.DrugsScreen
import com.midosis.app.ui.screens.HistoryScreen
import com.midosis.app.ui.screens.LoginScreen
import com.midosis.app.ui.screens.ProfileScreen
import com.midosis.app.ui.screens.ResultScreen
import com.midosis.app.ui.theme.MiDosisColors
import com.midosis.app.ui.theme.MiDosisTheme
import com.midosis.app.ui.viewmodel.MiDosisViewModel
import com.midosis.app.ui.viewmodel.SubView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MiDosisTheme {
                MiDosisApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiDosisApp(viewModel: MiDosisViewModel = viewModel()) {
    val session = viewModel.session

    if (session == null) {
        LoginScreen(
            onLogin = { viewModel.loginWithCredential(it) },
            onContinueAsGuest = { viewModel.loginAsGuest() }
        )
        return
    }

    val isSubView = viewModel.subView != SubView.MAIN

    BackHandler(enabled = isSubView) {
        viewModel.goBackToMain()
    }

    val headerTitle = when (viewModel.subView) {
        SubView.RESULT -> "Resultado del cálculo"
        SubView.DRUG_DETAIL -> "Ficha de medicamento"
        SubView.MAIN -> when (viewModel.activeTab) {
            AppTab.CALCULAR -> "Nuevo cálculo"
            AppTab.HISTORIAL -> "Historial"
            AppTab.FARMACOS -> "Fármacos"
            AppTab.PERFIL -> "Perfil"
        }
    }

    Scaffold(
        containerColor = MiDosisColors.Surface,
        topBar = {
            androidx.compose.foundation.layout.Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MiDosisColors.SurfaceCard,
                        titleContentColor = MiDosisColors.OnSurface
                    ),
                    navigationIcon = {
                        if (isSubView) {
                            IconButton(onClick = { viewModel.goBackToMain() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = MiDosisColors.OnSurface
                                )
                            }
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (!isSubView) {
                                BrandMark()
                            }
                            Text(
                                text = headerTitle,
                                style = if (isSubView) {
                                    MaterialTheme.typography.titleLarge
                                } else {
                                    MaterialTheme.typography.headlineLarge
                                }
                            )
                        }
                    }
                )
                HorizontalDivider(color = MiDosisColors.Outline)
            }
        },
        bottomBar = {
            if (!isSubView) {
                androidx.compose.foundation.layout.Column {
                    HorizontalDivider(color = MiDosisColors.Outline)
                    NavigationBar(
                        containerColor = MiDosisColors.SurfaceCard,
                        tonalElevation = 0.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = viewModel.activeTab == tab
                            val icon = when (tab) {
                                AppTab.CALCULAR -> if (selected) Icons.Filled.Calculate else Icons.Outlined.Calculate
                                AppTab.HISTORIAL -> if (selected) Icons.Filled.History else Icons.Outlined.History
                                AppTab.FARMACOS -> if (selected) Icons.Filled.Medication else Icons.Outlined.Medication
                                AppTab.PERFIL -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
                            }

                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(imageVector = icon, contentDescription = null)
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MiDosisColors.OnPrimaryContainer,
                                    selectedTextColor = MiDosisColors.OnPrimaryContainer,
                                    indicatorColor = MiDosisColors.PrimaryContainer,
                                    unselectedIconColor = MiDosisColors.OnSurfaceMuted,
                                    unselectedTextColor = MiDosisColors.OnSurfaceMuted
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (viewModel.subView) {
                SubView.RESULT -> {
                    viewModel.activeWeightResult?.let { result ->
                        ResultScreen(
                            result = result,
                            isSaved = viewModel.isCurrentResultSaved,
                            onSaveToHistory = { viewModel.saveWeightResult() },
                            onNewCalculation = { viewModel.goBackToMain() }
                        )
                    }
                }
                SubView.DRUG_DETAIL -> {
                    viewModel.selectedDrug?.let { drug ->
                        DrugDetailScreen(
                            drug = drug,
                            onCalculateWeightScheme = { viewModel.calculateFromDrugWeight(it) },
                            onCalculateAgeScheme = { viewModel.calculateFromDrugAge(it) }
                        )
                    }
                }
                SubView.MAIN -> {
                    when (viewModel.activeTab) {
                        AppTab.CALCULAR -> CalculatorScreen(
                            calcMode = viewModel.calcMode,
                            onModeChange = { viewModel.changeCalcMode(it) },
                            presentation = viewModel.presentation,
                            onPresentationChange = { viewModel.changePresentation(it) },
                            weightKg = viewModel.weightKg,
                            onWeightChange = { viewModel.updateWeight(it) },
                            selectedWeightSchemeId = viewModel.selectedWeightSchemeId,
                            onSelectWeightScheme = { viewModel.selectWeightScheme(it) },
                            onCalculateWeight = { s, w -> viewModel.calculateWeight(s, w) },
                            ageYears = viewModel.ageYears,
                            onAgeChange = { viewModel.updateAge(it) },
                            selectedAgeSchemeId = viewModel.selectedAgeSchemeId,
                            onSelectAgeScheme = { viewModel.selectAgeScheme(it) },
                            consultedAgeResult = viewModel.consultedAgeResult,
                            onConsultAge = { viewModel.consultAge() },
                            onSaveAgeResult = { viewModel.saveAgeResult(it) },
                            savedAgeResultKey = viewModel.savedAgeResultKey
                        )
                        AppTab.HISTORIAL -> HistoryScreen(
                            records = viewModel.history,
                            onRecalculate = { viewModel.recalculateFromHistory(it) },
                            onDelete = { viewModel.deleteHistoryRecord(it) }
                        )
                        AppTab.FARMACOS -> DrugsScreen(
                            onSelectDrug = { viewModel.openDrugDetail(it) }
                        )
                        AppTab.PERFIL -> ProfileScreen(
                            session = session,
                            onChangeRole = { viewModel.updateRole(it) },
                            onLogout = { viewModel.logout() }
                        )
                    }
                }
            }
        }
    }
}
