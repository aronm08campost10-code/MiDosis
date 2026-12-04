import { AGE_SCHEMES, WEIGHT_SCHEMES } from '../data/medications';
import {
  AgeCalculationResult,
  AgeScheme,
  VerificationTestCase,
  WeightCalculationResult,
  WeightScheme,
} from '../types/dosing';

export function formatEs(value: number, decimals = 2): string {
  const fixed = value.toFixed(decimals);
  return fixed.replace('.', ',');
}

export function formatCleanEs(value: number): string {
  if (Number.isInteger(value)) {
    return String(value);
  }
  return String(Number(value.toFixed(2))).replace('.', ',');
}

export function calculateWeightDose(
  scheme: WeightScheme,
  weightKg: number
): WeightCalculationResult {
  const safeWeight = Math.max(0.5, Math.min(200, weightKg));
  const totalDoseAmount = safeWeight * scheme.dosePerKg;
  const volumeMl = (totalDoseAmount / scheme.concAmount) * scheme.concVolumeMl;
  const exceedsMax =
    typeof scheme.maxVolumeMl === 'number' && volumeMl > scheme.maxVolumeMl;

  const weightOneDecimal = safeWeight.toFixed(1).replace('.', ',');
  const dosePerKgStr = String(scheme.dosePerKg);
  const volTwoDecimals = formatEs(volumeMl, 2);
  const totalDoseClean = Number.isInteger(totalDoseAmount)
    ? String(totalDoseAmount)
    : formatEs(totalDoseAmount, 2);

  let formulaText: string;
  let historyFormulaText: string;

  if (scheme.concVolumeMl === 1) {
    const volClean = Number.isInteger(volumeMl) ? String(volumeMl) : volTwoDecimals;
    formulaText = `Dosis total = ${weightOneDecimal} kg × ${dosePerKgStr} ${scheme.doseUnit} = ${totalDoseClean} ${scheme.concUnit}; volumen = ${totalDoseClean} ${scheme.concUnit} ÷ ${scheme.concAmount} ${scheme.concUnit}/mL = ${volClean} mL`;
    historyFormulaText = `${totalDoseClean} ${scheme.concUnit} ÷ ${scheme.concAmount} ${scheme.concUnit}/mL = ${volClean} mL`;
  } else {
    formulaText = `(${weightOneDecimal} kg × ${dosePerKgStr} ${scheme.doseUnit} ÷ ${scheme.concAmount} ${scheme.concUnit}) × ${scheme.concVolumeMl} mL = ${volTwoDecimals} mL`;
    historyFormulaText = formulaText;
  }

  const summaryText = [
    `MiDosis — Resumen clínico`,
    `Medicamento: ${scheme.drugName} (${scheme.presentation})`,
    `Peso: ${formatCleanEs(safeWeight)} kg`,
    `Dosis indicada: ${formatCleanEs(scheme.dosePerKg)} ${scheme.doseUnit} (${scheme.frequency})`,
    `Dosis total: ${formatEs(totalDoseAmount, 2)} ${scheme.concUnit}`,
    `Presentación: ${scheme.presentationLabel}`,
    `Volumen calculado: ${volTwoDecimals} mL`,
    exceedsMax && scheme.maxVolumeMl
      ? `ALERTA: Supera el máximo registrado de ${formatCleanEs(scheme.maxVolumeMl)} mL.`
      : `Estado: Dentro del rango registrado.`,
  ].join('\n');

  return {
    kind: 'weight',
    scheme,
    weightKg: safeWeight,
    totalDoseAmount,
    volumeMl,
    exceedsMax,
    formulaText,
    historyFormulaText,
    summaryText,
  };
}

export function consultAgeDose(
  scheme: AgeScheme,
  ageYears: number
): AgeCalculationResult {
  const safeAge = Math.max(1, Math.min(100, Math.round(ageYears)));
  const bracket =
    scheme.brackets.find(
      (b) => safeAge >= b.minAge && safeAge <= b.maxAge
    ) || scheme.brackets[0] || null;

  const formulaText = bracket
    ? `${bracket.ageLabel} · ${scheme.presentationLabel} · c/${bracket.frequency}`
    : `${safeAge} años · ${scheme.presentationLabel}`;

  const summaryText = bracket
    ? [
        `MiDosis — Consulta por edad`,
        `Medicamento: ${scheme.drugName} (${scheme.presentation})`,
        `Edad: ${safeAge} años (${bracket.ageLabel})`,
        `Volumen sugerido: ${bracket.volumeRangeText}`,
        `Dosis: ${bracket.doseRangeText} · Frecuencia: ${bracket.frequency}`,
        `Presentación: ${scheme.presentationLabel}`,
        `Duración: ${bracket.duration}`,
      ].join('\n')
    : `${scheme.drugName} — ${safeAge} años`;

  return {
    kind: 'age',
    scheme,
    ageYears: safeAge,
    bracket,
    formulaText,
    summaryText,
  };
}

export function runVerificationSuite(): VerificationTestCase[] {
  const getWeightScheme = (id: string) =>
    WEIGHT_SCHEMES.find((s) => s.id === id)!;
  const getAgeScheme = (id: string) =>
    AGE_SCHEMES.find((s) => s.id === id)!;

  const r1 = calculateWeightDose(getWeightScheme('dex-jar-1'), 30);
  const r2 = calculateWeightDose(getWeightScheme('cef-amp-1'), 20);
  const r3 = consultAgeDose(getAgeScheme('dextro-edad-1'), 5);
  const r4 = calculateWeightDose(getWeightScheme('par-jar-1'), 15);
  const r5 = calculateWeightDose(getWeightScheme('amo-jar-1'), 18);
  const r6 = calculateWeightDose(getWeightScheme('par-got-1'), 12);
  const r7 = calculateWeightDose(getWeightScheme('adr-amp-1'), 25);
  const r8 = calculateWeightDose(getWeightScheme('ami-amp-1'), 16);

  const cases: Array<{
    code: string;
    description: string;
    expected: string;
    obtained: string;
  }> = [
    {
      code: 'CP01',
      description: 'Dexametasona Jarabe 30 kg',
      expected: '22,50 mL',
      obtained: `${formatEs(r1.volumeMl, 2)} mL`,
    },
    {
      code: 'CP02',
      description: 'Ceftriaxona Ampolla 20 kg',
      expected: '4,00 mL',
      obtained: `${formatEs(r2.volumeMl, 2)} mL`,
    },
    {
      code: 'CP03',
      description: 'Dextrometorfano 5 años',
      expected: '0,83–2,5 mL',
      obtained: r3.bracket
        ? r3.bracket.volumeRangeText.replace(/\s*–\s*/g, '–')
        : '—',
    },
    {
      code: 'CP04',
      description: 'Paracetamol Jarabe 15 kg',
      expected: '6,25 mL',
      obtained: `${formatEs(r4.volumeMl, 2)} mL`,
    },
    {
      code: 'CP05',
      description: 'Amoxicilina Jarabe 18 kg',
      expected: '6,01 mL',
      obtained: `${formatEs(r5.volumeMl, 2)} mL`,
    },
    {
      code: 'CP06',
      description: 'Paracetamol Gotas 12 kg',
      expected: '1,20 mL',
      obtained: `${formatEs(r6.volumeMl, 2)} mL`,
    },
    {
      code: 'CP07',
      description: 'Adrenalina Ampolla 25 kg',
      expected: '0,25 mL',
      obtained: `${formatEs(r7.volumeMl, 2)} mL`,
    },
    {
      code: 'CP08',
      description: 'Amikacina Ampolla 16 kg',
      expected: '0,96 mL',
      obtained: `${formatEs(r8.volumeMl, 2)} mL`,
    },
  ];

  return cases.map((c) => ({
    ...c,
    passed: c.expected === c.obtained,
  }));
}
