package com.midosis.app.model

enum class PresentationType(val label: String) {
    JARABE("Jarabe"),
    GOTAS("Gotas"),
    AMPOLLA("Ampolla")
}

enum class CalculationMode(val label: String) {
    WEIGHT("Por peso"),
    AGE("Por edad")
}

enum class UserRole(val label: String) {
    MEDICO("Médico"),
    PRACTICANTE("Practicante"),
    SALUD("Salud")
}

enum class AppTab(val label: String) {
    CALCULAR("Calcular"),
    HISTORIAL("Historial"),
    FARMACOS("Fármacos"),
    PERFIL("Perfil")
}

data class UserSession(
    val name: String,
    val credential: String,
    val initials: String,
    val role: UserRole,
    val isGuest: Boolean
)

data class WeightScheme(
    val id: String,
    val drugName: String,
    val presentation: PresentationType,
    val dosePerKg: Double,
    val doseUnit: String,
    val concAmount: Double,
    val concUnit: String,
    val concVolumeMl: Double,
    val presentationLabel: String,
    val frequency: String,
    val maxVolumeMl: Double? = null,
    val pendingValidation: Boolean = false,
    val note: String? = null,
    val indication: String? = null
)

data class AgeBracket(
    val minAge: Int,
    val maxAge: Int,
    val ageLabel: String,
    val doseRangeText: String,
    val volumeRangeText: String,
    val frequency: String,
    val duration: String
)

data class AgeScheme(
    val id: String,
    val drugName: String,
    val presentation: String = "Jarabe",
    val presentationLabel: String,
    val indication: String,
    val mechanism: String,
    val note: String? = null,
    val brackets: List<AgeBracket>
)

data class WeightCalculationResult(
    val scheme: WeightScheme,
    val weightKg: Double,
    val totalDoseAmount: Double,
    val volumeMl: Double,
    val exceedsMax: Boolean,
    val formulaText: String,
    val historyFormulaText: String,
    val summaryText: String
)

data class AgeCalculationResult(
    val scheme: AgeScheme,
    val ageYears: Int,
    val bracket: AgeBracket?,
    val formulaText: String,
    val summaryText: String
)

data class HistoryRecord(
    val id: String,
    val timestamp: Long,
    val mode: CalculationMode,
    val drugName: String,
    val presentation: String,
    val patientLabel: String,
    val resultValue: String,
    val formula: String,
    val hasAlert: Boolean,
    val weightKg: Double? = null,
    val ageYears: Int? = null,
    val schemeId: String
)

data class GroupedDrugItem(
    val key: String,
    val displayName: String,
    val weightSchemes: List<WeightScheme>,
    val ageSchemes: List<AgeScheme>,
    val categories: List<String>,
    val totalSchemes: Int,
    val subtitle: String
)

data class VerificationTestCase(
    val code: String,
    val description: String,
    val expected: String,
    val obtained: String,
    val passed: Boolean
)
