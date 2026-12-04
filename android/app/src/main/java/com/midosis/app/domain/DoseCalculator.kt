package com.midosis.app.domain

import com.midosis.app.data.MedicationsRepository
import com.midosis.app.model.AgeCalculationResult
import com.midosis.app.model.AgeScheme
import com.midosis.app.model.VerificationTestCase
import com.midosis.app.model.WeightCalculationResult
import com.midosis.app.model.WeightScheme
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object DoseCalculator {

    fun formatEs(value: Double, decimals: Int = 2): String {
        return String.format(Locale.US, "%.${decimals}f", value).replace('.', ',')
    }

    fun formatCleanEs(value: Double): String {
        val rounded = (value * 100.0).roundToInt() / 100.0
        return if (abs(rounded - rounded.toLong()) < 1e-9) {
            rounded.toLong().toString()
        } else {
            rounded.toString().replace('.', ',')
        }
    }

    fun calculateWeightDose(scheme: WeightScheme, weightKg: Double): WeightCalculationResult {
        val safeWeight = weightKg.coerceIn(0.5, 200.0)
        val totalDoseAmount = safeWeight * scheme.dosePerKg
        val volumeMl = (totalDoseAmount / scheme.concAmount) * scheme.concVolumeMl
        val exceedsMax = scheme.maxVolumeMl != null && volumeMl > scheme.maxVolumeMl

        val weightOneDecimal = String.format(Locale.US, "%.1f", safeWeight).replace('.', ',')
        val dosePerKgStr = formatCleanEs(scheme.dosePerKg).replace(',', '.')
        val volTwoDecimals = formatEs(volumeMl, 2)
        val totalDoseClean = formatCleanEs(totalDoseAmount)

        val formulaText: String
        val historyFormulaText: String

        if (scheme.concVolumeMl == 1.0) {
            val volClean = formatCleanEs(volumeMl)
            val concAmtClean = formatCleanEs(scheme.concAmount)
            formulaText = "Dosis total = $weightOneDecimal kg × $dosePerKgStr ${scheme.doseUnit} = $totalDoseClean ${scheme.concUnit}; volumen = $totalDoseClean ${scheme.concUnit} ÷ $concAmtClean ${scheme.concUnit}/mL = $volClean mL"
            historyFormulaText = "$totalDoseClean ${scheme.concUnit} ÷ $concAmtClean ${scheme.concUnit}/mL = $volClean mL"
        } else {
            val concAmtClean = formatCleanEs(scheme.concAmount)
            val concVolClean = formatCleanEs(scheme.concVolumeMl)
            formulaText = "($weightOneDecimal kg × $dosePerKgStr ${scheme.doseUnit} ÷ $concAmtClean ${scheme.concUnit}) × $concVolClean mL = $volTwoDecimals mL"
            historyFormulaText = formulaText
        }

        val maxLine = if (exceedsMax && scheme.maxVolumeMl != null) {
            "ALERTA: Supera el máximo registrado de ${formatCleanEs(scheme.maxVolumeMl)} mL."
        } else {
            "Estado: Dentro del rango registrado."
        }

        val summaryText = listOf(
            "MiDosis — Resumen clínico",
            "Medicamento: ${scheme.drugName} (${scheme.presentation.label})",
            "Peso: ${formatCleanEs(safeWeight)} kg",
            "Dosis indicada: ${formatCleanEs(scheme.dosePerKg)} ${scheme.doseUnit} (${scheme.frequency})",
            "Dosis total: ${formatEs(totalDoseAmount, 2)} ${scheme.concUnit}",
            "Presentación: ${scheme.presentationLabel}",
            "Volumen calculado: $volTwoDecimals mL",
            maxLine
        ).joinToString("\n")

        return WeightCalculationResult(
            scheme = scheme,
            weightKg = safeWeight,
            totalDoseAmount = totalDoseAmount,
            volumeMl = volumeMl,
            exceedsMax = exceedsMax,
            formulaText = formulaText,
            historyFormulaText = historyFormulaText,
            summaryText = summaryText
        )
    }

    fun consultAgeDose(scheme: AgeScheme, ageYears: Int): AgeCalculationResult {
        val safeAge = ageYears.coerceIn(1, 100)
        val bracket = scheme.brackets.firstOrNull { safeAge in it.minAge..it.maxAge }
            ?: scheme.brackets.firstOrNull()

        val formulaText = if (bracket != null) {
            "${bracket.ageLabel} · ${scheme.presentationLabel} · c/${bracket.frequency}"
        } else {
            "$safeAge años · ${scheme.presentationLabel}"
        }

        val summaryText = if (bracket != null) {
            listOf(
                "MiDosis — Consulta por edad",
                "Medicamento: ${scheme.drugName} (${scheme.presentation})",
                "Edad: $safeAge años (${bracket.ageLabel})",
                "Volumen sugerido: ${bracket.volumeRangeText}",
                "Dosis: ${bracket.doseRangeText} · Frecuencia: ${bracket.frequency}",
                "Presentación: ${scheme.presentationLabel}",
                "Duración: ${bracket.duration}"
            ).joinToString("\n")
        } else {
            "${scheme.drugName} — $safeAge años"
        }

        return AgeCalculationResult(
            scheme = scheme,
            ageYears = safeAge,
            bracket = bracket,
            formulaText = formulaText,
            summaryText = summaryText
        )
    }

    fun runVerificationSuite(): List<VerificationTestCase> {
        fun weightById(id: String) = MedicationsRepository.weightSchemes.first { it.id == id }
        fun ageById(id: String) = MedicationsRepository.ageSchemes.first { it.id == id }

        val r1 = calculateWeightDose(weightById("dex-jar-1"), 30.0)
        val r2 = calculateWeightDose(weightById("cef-amp-1"), 20.0)
        val r3 = consultAgeDose(ageById("dextro-edad-1"), 5)
        val r4 = calculateWeightDose(weightById("par-jar-1"), 15.0)
        val r5 = calculateWeightDose(weightById("amo-jar-1"), 18.0)
        val r6 = calculateWeightDose(weightById("par-got-1"), 12.0)
        val r7 = calculateWeightDose(weightById("adr-amp-1"), 25.0)
        val r8 = calculateWeightDose(weightById("ami-amp-1"), 16.0)

        val cases = listOf(
            Triple("CP01", "Dexametasona Jarabe 30 kg", "22,50 mL" to "${formatEs(r1.volumeMl, 2)} mL"),
            Triple("CP02", "Ceftriaxona Ampolla 20 kg", "4,00 mL" to "${formatEs(r2.volumeMl, 2)} mL"),
            Triple(
                "CP03",
                "Dextrometorfano 5 años",
                "0,83–2,5 mL" to (r3.bracket?.volumeRangeText?.replace(Regex("\\s*–\\s*"), "–") ?: "—")
            ),
            Triple("CP04", "Paracetamol Jarabe 15 kg", "6,25 mL" to "${formatEs(r4.volumeMl, 2)} mL"),
            Triple("CP05", "Amoxicilina Jarabe 18 kg", "6,01 mL" to "${formatEs(r5.volumeMl, 2)} mL"),
            Triple("CP06", "Paracetamol Gotas 12 kg", "1,20 mL" to "${formatEs(r6.volumeMl, 2)} mL"),
            Triple("CP07", "Adrenalina Ampolla 25 kg", "0,25 mL" to "${formatEs(r7.volumeMl, 2)} mL"),
            Triple("CP08", "Amikacina Ampolla 16 kg", "0,96 mL" to "${formatEs(r8.volumeMl, 2)} mL")
        )

        return cases.map { (code, desc, pair) ->
            VerificationTestCase(
                code = code,
                description = desc,
                expected = pair.first,
                obtained = pair.second,
                passed = pair.first == pair.second
            )
        }
    }
}
