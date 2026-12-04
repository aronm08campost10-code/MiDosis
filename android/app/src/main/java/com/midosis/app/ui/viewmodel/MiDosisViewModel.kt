package com.midosis.app.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.midosis.app.data.MedicationsRepository
import com.midosis.app.domain.DoseCalculator
import com.midosis.app.model.AgeCalculationResult
import com.midosis.app.model.AgeScheme
import com.midosis.app.model.AppTab
import com.midosis.app.model.CalculationMode
import com.midosis.app.model.GroupedDrugItem
import com.midosis.app.model.HistoryRecord
import com.midosis.app.model.PresentationType
import com.midosis.app.model.UserRole
import com.midosis.app.model.UserSession
import com.midosis.app.model.WeightCalculationResult
import com.midosis.app.model.WeightScheme
import org.json.JSONArray
import org.json.JSONObject

enum class SubView {
    MAIN,
    RESULT,
    DRUG_DETAIL
}

class MiDosisViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("midosis_prefs_v1", Context.MODE_PRIVATE)

    var session by mutableStateOf<UserSession?>(loadSession())
        private set

    var activeTab by mutableStateOf(AppTab.CALCULAR)
        private set

    var subView by mutableStateOf(SubView.MAIN)
        private set

    // Estado de calculadora
    var calcMode by mutableStateOf(CalculationMode.WEIGHT)
        private set

    var presentation by mutableStateOf(PresentationType.JARABE)
        private set

    var weightKg by mutableStateOf(30.0)
        private set

    var selectedWeightSchemeId by mutableStateOf("dex-jar-1")
        private set

    var ageYears by mutableStateOf(5)
        private set

    var selectedAgeSchemeId by mutableStateOf("dextro-edad-1")
        private set

    var consultedAgeResult by mutableStateOf<AgeCalculationResult?>(
        DoseCalculator.consultAgeDose(MedicationsRepository.ageSchemes.first(), 5)
    )
        private set

    var savedAgeResultKey by mutableStateOf<String?>(null)
        private set

    // Resultado por peso
    var activeWeightResult by mutableStateOf<WeightCalculationResult?>(null)
        private set

    var isCurrentResultSaved by mutableStateOf(false)
        private set

    // Historial local
    var history by mutableStateOf<List<HistoryRecord>>(loadHistory())
        private set

    // Ficha de fármaco
    var selectedDrug by mutableStateOf<GroupedDrugItem?>(null)
        private set

    fun loginWithCredential(credentialInput: String) {
        val trimmed = credentialInput.trim()
        val newSession = when {
            trimmed.isEmpty() ||
                trimmed.lowercase().contains("64821") ||
                trimmed.lowercase().contains("valeria") -> UserSession(
                name = "Dra. Valeria Paredes",
                credential = trimmed.ifEmpty { "CMP 64821" },
                initials = "VP",
                role = UserRole.MEDICO,
                isGuest = false
            )
            trimmed.contains("@") -> {
                val localPart = trimmed.substringBefore("@").replace(Regex("[._-]+"), " ").trim()
                val parts = localPart.split(Regex("\\s+")).filter { it.isNotBlank() }
                val displayName = parts.joinToString(" ") { p ->
                    p.lowercase().replaceFirstChar { it.uppercaseChar() }
                }
                val initials = if (parts.size >= 2) {
                    "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
                } else {
                    localPart.take(2).uppercase().ifEmpty { "MD" }
                }
                UserSession(
                    name = displayName.ifEmpty { "Personal de salud" },
                    credential = trimmed,
                    initials = initials,
                    role = UserRole.MEDICO,
                    isGuest = false
                )
            }
            else -> UserSession(
                name = "Dra. Valeria Paredes",
                credential = trimmed.uppercase(),
                initials = "VP",
                role = UserRole.MEDICO,
                isGuest = false
            )
        }
        session = newSession
        saveSession(newSession)
        activeTab = AppTab.CALCULAR
        subView = SubView.MAIN
    }

    fun loginAsGuest() {
        val guest = UserSession(
            name = "Usuario invitado",
            credential = "Acceso local de demostración",
            initials = "IN",
            role = UserRole.SALUD,
            isGuest = true
        )
        session = guest
        saveSession(guest)
        activeTab = AppTab.CALCULAR
        subView = SubView.MAIN
    }

    fun logout() {
        session = null
        prefs.edit().remove("session").apply()
        activeTab = AppTab.CALCULAR
        subView = SubView.MAIN
    }

    fun updateRole(role: UserRole) {
        val current = session ?: return
        val updated = current.copy(role = role)
        session = updated
        saveSession(updated)
    }

    fun selectTab(tab: AppTab) {
        activeTab = tab
        subView = SubView.MAIN
    }

    fun goBackToMain() {
        subView = SubView.MAIN
    }

    fun changeCalcMode(mode: CalculationMode) {
        calcMode = mode
    }

    fun changePresentation(next: PresentationType) {
        presentation = next
        val first = MedicationsRepository.weightSchemes.firstOrNull { it.presentation == next }
        if (first != null) {
            selectedWeightSchemeId = first.id
        }
    }

    fun updateWeight(newWeight: Double) {
        weightKg = newWeight.coerceIn(0.5, 200.0)
    }

    fun selectWeightScheme(id: String) {
        selectedWeightSchemeId = id
    }

    fun calculateWeight(scheme: WeightScheme, weight: Double) {
        activeWeightResult = DoseCalculator.calculateWeightDose(scheme, weight)
        isCurrentResultSaved = false
        subView = SubView.RESULT
    }

    fun saveWeightResult() {
        val res = activeWeightResult ?: return
        if (isCurrentResultSaved) return

        val record = HistoryRecord(
            id = "hist-${System.currentTimeMillis()}",
            timestamp = System.currentTimeMillis(),
            mode = CalculationMode.WEIGHT,
            drugName = res.scheme.drugName,
            presentation = res.scheme.presentation.label,
            patientLabel = "${DoseCalculator.formatCleanEs(res.weightKg)} kg",
            resultValue = "${DoseCalculator.formatEs(res.volumeMl, 2)} mL",
            formula = res.historyFormulaText,
            hasAlert = res.exceedsMax,
            weightKg = res.weightKg,
            schemeId = res.scheme.id
        )
        history = listOf(record) + history
        saveHistory(history)
        isCurrentResultSaved = true
    }

    fun updateAge(newAge: Int) {
        val safe = newAge.coerceIn(1, 100)
        ageYears = safe
        val scheme = MedicationsRepository.ageSchemes.firstOrNull { it.id == selectedAgeSchemeId }
            ?: MedicationsRepository.ageSchemes.first()
        consultedAgeResult = DoseCalculator.consultAgeDose(scheme, safe)
    }

    fun selectAgeScheme(id: String) {
        selectedAgeSchemeId = id
        val scheme = MedicationsRepository.ageSchemes.firstOrNull { it.id == id }
            ?: MedicationsRepository.ageSchemes.first()
        consultedAgeResult = DoseCalculator.consultAgeDose(scheme, ageYears)
    }

    fun consultAge() {
        val scheme = MedicationsRepository.ageSchemes.firstOrNull { it.id == selectedAgeSchemeId }
            ?: MedicationsRepository.ageSchemes.first()
        consultedAgeResult = DoseCalculator.consultAgeDose(scheme, ageYears)
    }

    fun saveAgeResult(res: AgeCalculationResult) {
        val bracket = res.bracket ?: return
        val key = "${res.scheme.id}-${res.ageYears}"
        if (savedAgeResultKey == key) return

        val record = HistoryRecord(
            id = "hist-${System.currentTimeMillis()}",
            timestamp = System.currentTimeMillis(),
            mode = CalculationMode.AGE,
            drugName = res.scheme.drugName,
            presentation = res.scheme.presentation,
            patientLabel = "${res.ageYears} años",
            resultValue = bracket.volumeRangeText,
            formula = res.formulaText,
            hasAlert = false,
            ageYears = res.ageYears,
            schemeId = res.scheme.id
        )
        history = listOf(record) + history
        saveHistory(history)
        savedAgeResultKey = key
    }

    fun deleteHistoryRecord(id: String) {
        history = history.filterNot { it.id == id }
        saveHistory(history)
    }

    fun recalculateFromHistory(record: HistoryRecord) {
        if (record.mode == CalculationMode.WEIGHT) {
            val scheme = MedicationsRepository.weightSchemes.firstOrNull { it.id == record.schemeId }
            if (scheme != null) {
                calcMode = CalculationMode.WEIGHT
                presentation = scheme.presentation
                selectedWeightSchemeId = scheme.id
                weightKg = record.weightKg ?: 20.0
            }
        } else {
            val scheme = MedicationsRepository.ageSchemes.firstOrNull { it.id == record.schemeId }
            if (scheme != null) {
                calcMode = CalculationMode.AGE
                selectedAgeSchemeId = scheme.id
                val age = record.ageYears ?: 5
                ageYears = age
                consultedAgeResult = DoseCalculator.consultAgeDose(scheme, age)
            }
        }
        activeTab = AppTab.CALCULAR
        subView = SubView.MAIN
    }

    fun openDrugDetail(drug: GroupedDrugItem) {
        selectedDrug = drug
        subView = SubView.DRUG_DETAIL
    }

    fun calculateFromDrugWeight(scheme: WeightScheme) {
        calcMode = CalculationMode.WEIGHT
        presentation = scheme.presentation
        selectedWeightSchemeId = scheme.id
        activeTab = AppTab.CALCULAR
        subView = SubView.MAIN
    }

    fun calculateFromDrugAge(scheme: AgeScheme) {
        calcMode = CalculationMode.AGE
        selectedAgeSchemeId = scheme.id
        consultedAgeResult = DoseCalculator.consultAgeDose(scheme, ageYears)
        activeTab = AppTab.CALCULAR
        subView = SubView.MAIN
    }

    private fun saveSession(user: UserSession) {
        val obj = JSONObject().apply {
            put("name", user.name)
            put("credential", user.credential)
            put("initials", user.initials)
            put("role", user.role.name)
            put("isGuest", user.isGuest)
        }
        prefs.edit().putString("session", obj.toString()).apply()
    }

    private fun loadSession(): UserSession? {
        val raw = prefs.getString("session", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            UserSession(
                name = obj.getString("name"),
                credential = obj.getString("credential"),
                initials = obj.getString("initials"),
                role = UserRole.valueOf(obj.getString("role")),
                isGuest = obj.getBoolean("isGuest")
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun saveHistory(items: List<HistoryRecord>) {
        val arr = JSONArray()
        for (item in items) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("timestamp", item.timestamp)
                put("mode", item.mode.name)
                put("drugName", item.drugName)
                put("presentation", item.presentation)
                put("patientLabel", item.patientLabel)
                put("resultValue", item.resultValue)
                put("formula", item.formula)
                put("hasAlert", item.hasAlert)
                if (item.weightKg != null) put("weightKg", item.weightKg)
                if (item.ageYears != null) put("ageYears", item.ageYears)
                put("schemeId", item.schemeId)
            }
            arr.put(obj)
        }
        prefs.edit().putString("history", arr.toString()).apply()
    }

    private fun loadHistory(): List<HistoryRecord> {
        val raw = prefs.getString("history", null) ?: return MedicationsRepository.initialHistory()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<HistoryRecord>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    HistoryRecord(
                        id = obj.getString("id"),
                        timestamp = obj.getLong("timestamp"),
                        mode = CalculationMode.valueOf(obj.getString("mode")),
                        drugName = obj.getString("drugName"),
                        presentation = obj.getString("presentation"),
                        patientLabel = obj.getString("patientLabel"),
                        resultValue = obj.getString("resultValue"),
                        formula = obj.getString("formula"),
                        hasAlert = obj.getBoolean("hasAlert"),
                        weightKg = if (obj.has("weightKg")) obj.getDouble("weightKg") else null,
                        ageYears = if (obj.has("ageYears")) obj.getInt("ageYears") else null,
                        schemeId = obj.getString("schemeId")
                    )
                )
            }
            list
        } catch (_: Exception) {
            MedicationsRepository.initialHistory()
        }
    }
}
