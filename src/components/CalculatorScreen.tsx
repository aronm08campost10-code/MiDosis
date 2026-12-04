import React from 'react';
import { BookmarkPlus, BookmarkCheck, Minus, Plus } from 'lucide-react';
import { AGE_SCHEMES, WEIGHT_SCHEMES } from '../data/medications';
import {
  AgeCalculationResult,
  CalculationMode,
  PresentationType,
  WeightScheme,
} from '../types/dosing';
import { consultAgeDose, formatCleanEs } from '../utils/calculator';

interface CalculatorScreenProps {
  mode: CalculationMode;
  onModeChange: (mode: CalculationMode) => void;
  presentation: PresentationType;
  onPresentationChange: (pres: PresentationType) => void;
  weightKg: number;
  onWeightChange: (weight: number) => void;
  selectedWeightSchemeId: string;
  onSelectWeightScheme: (id: string) => void;
  onCalculateWeight: (scheme: WeightScheme, weight: number) => void;
  ageYears: number;
  onAgeChange: (age: number) => void;
  selectedAgeSchemeId: string;
  onSelectAgeScheme: (id: string) => void;
  consultedAgeResult: AgeCalculationResult | null;
  onConsultAge: () => void;
  onSaveAgeResult: (result: AgeCalculationResult) => void;
  savedAgeResultKey: string | null;
}

const PRESENTATIONS: PresentationType[] = ['Jarabe', 'Gotas', 'Ampolla'];

export const CalculatorScreen: React.FC<CalculatorScreenProps> = ({
  mode,
  onModeChange,
  presentation,
  onPresentationChange,
  weightKg,
  onWeightChange,
  selectedWeightSchemeId,
  onSelectWeightScheme,
  onCalculateWeight,
  ageYears,
  onAgeChange,
  selectedAgeSchemeId,
  onSelectAgeScheme,
  consultedAgeResult,
  onConsultAge,
  onSaveAgeResult,
  savedAgeResultKey,
}) => {
  const filteredSchemes = WEIGHT_SCHEMES.filter(
    (s) => s.presentation === presentation
  );

  const activeWeightScheme =
    filteredSchemes.find((s) => s.id === selectedWeightSchemeId) ||
    filteredSchemes[0];

  const activeAgeScheme =
    AGE_SCHEMES.find((s) => s.id === selectedAgeSchemeId) || AGE_SCHEMES[0];

  const liveAgeResult =
    consultedAgeResult || consultAgeDose(activeAgeScheme, ageYears);

  const currentAgeKey = `${activeAgeScheme.id}-${ageYears}`;
  const isAgeSaved = savedAgeResultKey === currentAgeKey;

  const handleWeightInputChange = (val: string) => {
    const parsed = parseFloat(val);
    if (Number.isNaN(parsed)) {
      onWeightChange(0.5);
    } else {
      onWeightChange(Math.max(0.5, Math.min(200, parsed)));
    }
  };

  const handleAgeInputChange = (val: string) => {
    const parsed = parseInt(val, 10);
    if (Number.isNaN(parsed)) {
      onAgeChange(1);
    } else {
      onAgeChange(Math.max(1, Math.min(100, parsed)));
    }
  };

  return (
    <div className="flex flex-col gap-4">
      {/* Control segmentado superior: Por peso | Por edad */}
      <div
        role="tablist"
        aria-label="Modo de cálculo"
        className="bg-surface-muted p-1 rounded-xl border border-outline grid grid-cols-2 gap-1 max-w-md w-full"
      >
        <button
          type="button"
          role="tab"
          aria-selected={mode === 'weight'}
          onClick={() => onModeChange('weight')}
          className={`rounded-lg py-2.5 px-3 text-center transition-colors duration-100 cursor-pointer whitespace-nowrap ${
            mode === 'weight'
              ? 'bg-surface-card text-on-surface border border-outline shadow-xs'
              : 'bg-transparent text-on-surface-muted hover:text-on-surface'
          }`}
        >
          <span className="text-[15px] leading-[20px] font-semibold">Por peso</span>
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={mode === 'age'}
          onClick={() => onModeChange('age')}
          className={`rounded-lg py-2.5 px-3 text-center transition-colors duration-100 cursor-pointer whitespace-nowrap ${
            mode === 'age'
              ? 'bg-surface-card text-on-surface border border-outline shadow-xs'
              : 'bg-transparent text-on-surface-muted hover:text-on-surface'
          }`}
        >
          <span className="text-[15px] leading-[20px] font-semibold">Por edad</span>
        </button>
      </div>

      {mode === 'weight' ? (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
          {/* Columna principal de formulario */}
          <div className="lg:col-span-7 flex flex-col gap-4">
            {/* Tarjeta Presentación */}
            <article className="bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-3">
              <header>
                <h2 className="text-[16px] leading-[22px] tracking-[-0.1px] font-semibold text-on-surface">
                  Presentación
                </h2>
              </header>
              <div
                role="radiogroup"
                aria-label="Presentación farmacéutica"
                className="bg-surface-muted p-1 rounded-xl border border-outline grid grid-cols-3 gap-1"
              >
                {PRESENTATIONS.map((pres) => {
                  const isActive = presentation === pres;
                  return (
                    <button
                      key={pres}
                      type="button"
                      role="radio"
                      aria-checked={isActive}
                      onClick={() => onPresentationChange(pres)}
                      className={`rounded-lg py-2.5 px-2 text-center transition-colors duration-100 cursor-pointer whitespace-nowrap ${
                        isActive
                          ? 'bg-primary text-on-primary'
                          : 'bg-transparent text-on-surface-muted hover:text-on-surface'
                      }`}
                    >
                      <span className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold">
                        {pres}
                      </span>
                    </button>
                  );
                })}
              </div>
            </article>

            {/* Tarjeta Datos del paciente */}
            <article className="bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-4">
              <header>
                <h2 className="text-[16px] leading-[22px] tracking-[-0.1px] font-semibold text-on-surface">
                  Datos del paciente
                </h2>
              </header>

              {/* Campo Peso corporal */}
              <div className="flex flex-col gap-1.5">
                <label
                  htmlFor="peso-input"
                  className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface"
                >
                  Peso corporal
                </label>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() =>
                      onWeightChange(Math.max(0.5, Number((weightKg - 1).toFixed(1))))
                    }
                    aria-label="Disminuir peso en 1 kg"
                    className="w-11 h-11 shrink-0 rounded-[10px] bg-surface-card border border-outline-strong text-on-surface inline-flex items-center justify-center transition-all duration-100 hover:bg-surface-muted active:scale-[0.98] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary cursor-pointer"
                  >
                    <Minus className="w-5 h-5" />
                  </button>

                  <div className="relative flex-1 flex items-center">
                    <input
                      id="peso-input"
                      type="number"
                      step="0.5"
                      min="0.5"
                      max="200"
                      value={weightKg}
                      onChange={(e) => handleWeightInputChange(e.target.value)}
                      inputMode="decimal"
                      aria-describedby="peso-range-hint"
                      className="w-full h-11 pl-3.5 pr-10 rounded-[10px] bg-surface-card border border-outline-strong text-[14px] text-on-surface tabular-nums focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
                    />
                    <span className="text-[12px] leading-[16px] font-semibold text-on-surface-muted absolute right-3.5 pointer-events-none">
                      kg
                    </span>
                  </div>

                  <button
                    type="button"
                    onClick={() =>
                      onWeightChange(Math.min(200, Number((weightKg + 1).toFixed(1))))
                    }
                    aria-label="Aumentar peso en 1 kg"
                    className="w-11 h-11 shrink-0 rounded-[10px] bg-surface-card border border-outline-strong text-on-surface inline-flex items-center justify-center transition-all duration-100 hover:bg-surface-muted active:scale-[0.98] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary cursor-pointer"
                  >
                    <Plus className="w-5 h-5" />
                  </button>
                </div>
                <span
                  id="peso-range-hint"
                  className="text-[13px] leading-[18px] text-on-surface-muted"
                >
                  0,5 – 200 kg
                </span>
              </div>

              {/* Selector Medicamento y dosis */}
              <div className="flex flex-col gap-1.5">
                <label
                  htmlFor="med-select"
                  className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface"
                >
                  Medicamento y dosis
                </label>
                <select
                  id="med-select"
                  value={activeWeightScheme.id}
                  onChange={(e) => onSelectWeightScheme(e.target.value)}
                  className="w-full min-h-[48px] px-3.5 py-2.5 rounded-[10px] bg-surface-card border border-outline-strong text-[14px] text-on-surface focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
                >
                  {filteredSchemes.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.drugName} · {s.dosePerKg} {s.doseUnit} · {s.presentationLabel} · {s.frequency}
                    </option>
                  ))}
                </select>
              </div>
            </article>
          </div>

          {/* Columna lateral en escritorio / Debajo en móvil: Previsualización + CTA */}
          <div className="lg:col-span-5 flex flex-col gap-4">
            <section
              aria-label="Previsualización"
              className="bg-surface-muted border border-outline rounded-xl p-4 flex flex-col gap-1.5"
            >
              <span className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface-muted">
                Previsualización
              </span>
              <p className="text-[14px] leading-[20px] text-on-surface font-medium tabular-nums">
                {formatCleanEs(weightKg)} kg · {activeWeightScheme.drugName} ·{' '}
                {formatCleanEs(activeWeightScheme.dosePerKg)} {activeWeightScheme.doseUnit} ·{' '}
                {activeWeightScheme.presentation}
              </p>
              {activeWeightScheme.indication && (
                <p className="text-[13px] leading-[18px] text-on-surface-muted pt-1 border-t border-outline mt-1">
                  {activeWeightScheme.indication}
                </p>
              )}
              {activeWeightScheme.maxVolumeMl && (
                <p className="text-[12px] leading-[16px] text-on-surface-muted">
                  Tope registrado: {formatCleanEs(activeWeightScheme.maxVolumeMl)} mL por toma
                </p>
              )}
            </section>

            <button
              type="button"
              onClick={() => onCalculateWeight(activeWeightScheme, weightKg)}
              className="w-full h-[52px] px-6 rounded-[10px] bg-primary text-on-primary inline-flex items-center justify-center gap-2 transition-all duration-100 hover:opacity-95 active:scale-[0.99] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary cursor-pointer"
            >
              <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
                Calcular dosis
              </span>
            </button>
          </div>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
          {/* Formulario de consulta por edad */}
          <article className="lg:col-span-5 bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-4">
            <div className="flex flex-col gap-1.5">
              <label
                htmlFor="edad-med-select"
                className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface"
              >
                Medicamento
              </label>
              <select
                id="edad-med-select"
                value={activeAgeScheme.id}
                onChange={(e) => onSelectAgeScheme(e.target.value)}
                className="w-full min-h-[48px] px-3.5 py-2.5 rounded-[10px] bg-surface-card border border-outline-strong text-[14px] text-on-surface focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
              >
                {AGE_SCHEMES.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.drugName}
                  </option>
                ))}
              </select>
            </div>

            <div className="flex flex-col gap-1.5">
              <label
                htmlFor="edad-input"
                className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface"
              >
                Edad del paciente
              </label>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => onAgeChange(Math.max(1, ageYears - 1))}
                  aria-label="Disminuir edad en 1 año"
                  className="w-11 h-11 shrink-0 rounded-[10px] bg-surface-card border border-outline-strong text-on-surface inline-flex items-center justify-center transition-all duration-100 hover:bg-surface-muted active:scale-[0.98] cursor-pointer"
                >
                  <Minus className="w-5 h-5" />
                </button>

                <div className="relative flex-1 flex items-center">
                  <input
                    id="edad-input"
                    type="number"
                    min="1"
                    max="100"
                    value={ageYears}
                    onChange={(e) => handleAgeInputChange(e.target.value)}
                    inputMode="numeric"
                    className="w-full h-11 pl-3.5 pr-14 rounded-[10px] bg-surface-card border border-outline-strong text-[14px] text-on-surface tabular-nums focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
                  />
                  <span className="text-[12px] leading-[16px] font-semibold text-on-surface-muted absolute right-3.5 pointer-events-none">
                    años
                  </span>
                </div>

                <button
                  type="button"
                  onClick={() => onAgeChange(Math.min(100, ageYears + 1))}
                  aria-label="Aumentar edad en 1 año"
                  className="w-11 h-11 shrink-0 rounded-[10px] bg-surface-card border border-outline-strong text-on-surface inline-flex items-center justify-center transition-all duration-100 hover:bg-surface-muted active:scale-[0.98] cursor-pointer"
                >
                  <Plus className="w-5 h-5" />
                </button>
              </div>
            </div>

            <button
              type="button"
              onClick={onConsultAge}
              className="w-full h-[52px] px-6 rounded-[10px] bg-primary text-on-primary inline-flex items-center justify-center gap-2 transition-all duration-100 hover:opacity-95 active:scale-[0.99] cursor-pointer"
            >
              <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
                Consultar dosis
              </span>
            </button>
          </article>

          {/* Tarjeta de resultado por edad */}
          {liveAgeResult.bracket && (
            <article className="lg:col-span-7 bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-3">
              <header className="flex items-center justify-between gap-2">
                <span className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface-muted">
                  {liveAgeResult.bracket.ageLabel} · {liveAgeResult.scheme.drugName.toUpperCase()}
                </span>
                <span className="text-[12px] leading-[16px] font-semibold bg-primary-container text-on-primary-container px-2.5 py-1 rounded-full shrink-0 whitespace-nowrap">
                  {liveAgeResult.bracket.frequency}
                </span>
              </header>

              <div className="bg-primary-container rounded-[10px] p-4 flex items-center justify-between gap-2">
                <span className="text-[12px] leading-[16px] font-semibold text-on-primary-container">
                  Volumen
                </span>
                <span className="font-display text-[28px] sm:text-[32px] leading-[38px] tracking-[-0.5px] font-bold text-on-primary-container tabular-nums">
                  {liveAgeResult.bracket.volumeRangeText}
                </span>
              </div>

              <dl className="divide-y divide-outline">
                <div className="py-2 flex items-center justify-between gap-2">
                  <dt className="text-[13px] leading-[18px] text-on-surface-muted">Dosis</dt>
                  <dd className="text-[14px] leading-[20px] text-on-surface font-medium tabular-nums">
                    {liveAgeResult.bracket.doseRangeText}
                  </dd>
                </div>
                <div className="py-2 flex items-center justify-between gap-2">
                  <dt className="text-[13px] leading-[18px] text-on-surface-muted">Presentación</dt>
                  <dd className="text-[14px] leading-[20px] text-on-surface font-medium">
                    {liveAgeResult.scheme.presentationLabel}
                  </dd>
                </div>
                <div className="py-2 flex items-center justify-between gap-2">
                  <dt className="text-[13px] leading-[18px] text-on-surface-muted">Duración</dt>
                  <dd className="text-[14px] leading-[20px] text-on-surface font-medium">
                    {liveAgeResult.bracket.duration}
                  </dd>
                </div>
                <div className="py-2 flex items-center justify-between gap-2">
                  <dt className="text-[13px] leading-[18px] text-on-surface-muted">Indicación</dt>
                  <dd className="text-[14px] leading-[20px] text-on-surface font-medium text-right">
                    {liveAgeResult.scheme.indication}
                  </dd>
                </div>
                <div className="py-2 flex items-center justify-between gap-2">
                  <dt className="text-[13px] leading-[18px] text-on-surface-muted">Mecanismo</dt>
                  <dd className="text-[14px] leading-[20px] text-on-surface font-medium text-right">
                    {liveAgeResult.scheme.mechanism}
                  </dd>
                </div>
              </dl>

              <button
                type="button"
                onClick={() => onSaveAgeResult(liveAgeResult)}
                disabled={isAgeSaved}
                className={`w-full h-[52px] px-6 rounded-[10px] border inline-flex items-center justify-center gap-2 transition-colors duration-100 cursor-pointer ${
                  isAgeSaved
                    ? 'bg-success-surface text-success-text border-success'
                    : 'bg-surface-card text-on-surface border-outline-strong hover:bg-surface-muted'
                }`}
              >
                {isAgeSaved ? (
                  <BookmarkCheck className="w-5 h-5" />
                ) : (
                  <BookmarkPlus className="w-5 h-5" />
                )}
                <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
                  {isAgeSaved ? 'Guardado en historial' : 'Guardar en historial'}
                </span>
              </button>
            </article>
          )}
        </div>
      )}
    </div>
  );
};
