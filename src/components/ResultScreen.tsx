import React, { useState } from 'react';
import {
  AlertTriangle,
  BookmarkCheck,
  BookmarkPlus,
  Check,
  Copy,
  Droplet,
  FlaskConical,
  Info,
  Syringe,
} from 'lucide-react';
import { WeightCalculationResult } from '../types/dosing';
import { formatCleanEs, formatEs } from '../utils/calculator';

interface ResultScreenProps {
  result: WeightCalculationResult;
  isSaved: boolean;
  onSaveToHistory: () => void;
  onNewCalculation: () => void;
}

export const ResultScreen: React.FC<ResultScreenProps> = ({
  result,
  isSaved,
  onSaveToHistory,
  onNewCalculation,
}) => {
  const [copied, setCopied] = useState(false);

  const { scheme, weightKg, totalDoseAmount, volumeMl, exceedsMax, formulaText, summaryText } =
    result;

  const PresentationIcon =
    scheme.presentation === 'Ampolla'
      ? Syringe
      : scheme.presentation === 'Gotas'
      ? Droplet
      : FlaskConical;

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(summaryText);
      setCopied(true);
      setTimeout(() => setCopied(false), 2200);
    } catch {
      setCopied(true);
      setTimeout(() => setCopied(false), 2200);
    }
  };

  const limitRatioPct =
    scheme.maxVolumeMl && scheme.maxVolumeMl > 0
      ? Math.min(100, Math.round((volumeMl / scheme.maxVolumeMl) * 100))
      : 0;

  return (
    <div className="flex flex-col gap-4">
      {/* Banner rojo arriba cuando excede el máximo */}
      {exceedsMax && scheme.maxVolumeMl && (
        <div
          role="alert"
          className="bg-error-surface border-[1.5px] border-error rounded-xl p-4 flex items-start gap-3 text-error-text"
        >
          <AlertTriangle className="w-[22px] h-[22px] text-error shrink-0 mt-0.5" />
          <span className="text-[14px] leading-[20px] font-medium text-pretty">
            ALERTA DE DOSIS MÁXIMA – {formatEs(volumeMl, 2)} mL supera el máximo registrado de{' '}
            {formatCleanEs(scheme.maxVolumeMl)} mL para este medicamento.
          </span>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
        {/* Tarjeta principal */}
        <article className="lg:col-span-7 bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-4">
          <header className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-3">
              <div
                className="w-10 h-10 rounded-[10px] bg-primary-container text-on-primary-container flex items-center justify-center shrink-0"
                aria-hidden="true"
              >
                <PresentationIcon className="w-[22px] h-[22px]" />
              </div>
              <div>
                <span className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface-muted block">
                  {scheme.presentation}
                </span>
                <h2 className="text-[18px] leading-[24px] tracking-[-0.2px] font-semibold text-on-surface">
                  {scheme.drugName}
                </h2>
              </div>
            </div>

            {exceedsMax ? (
              <span className="text-[12px] leading-[16px] font-semibold bg-error-surface text-error-text border border-error px-2.5 py-1 rounded-full shrink-0 whitespace-nowrap">
                Sobre el máximo
              </span>
            ) : (
              <span className="text-[12px] leading-[16px] font-semibold bg-success-surface text-success-text px-2.5 py-1 rounded-full shrink-0 whitespace-nowrap">
                Calculado
              </span>
            )}
          </header>

          {/* Caja azul clara con dosis calculada */}
          <div className="bg-primary-container rounded-xl p-4 flex flex-col gap-2">
            <div className="flex items-center justify-between gap-2">
              <span className="text-[12px] leading-[16px] font-semibold text-on-primary-container">
                Dosis calculada
              </span>
              <span className="text-[12px] leading-[16px] font-semibold bg-surface-card text-on-surface px-2.5 py-0.5 rounded-full border border-outline whitespace-nowrap">
                {scheme.frequency}
              </span>
            </div>
            <span className="font-display text-[32px] leading-[38px] tracking-[-0.5px] font-bold text-on-primary-container tabular-nums">
              {formatEs(volumeMl, 2)} mL
            </span>
          </div>

          {/* Barra de límite si tiene máximo y lo excede (o si está definido para referencia) */}
          {exceedsMax && scheme.maxVolumeMl && (
            <div className="flex flex-col gap-1.5">
              <div className="flex items-center justify-between">
                <span className="text-[12px] leading-[16px] font-semibold text-on-surface">
                  Límite registrado: {formatCleanEs(scheme.maxVolumeMl)} mL
                </span>
              </div>
              <div className="w-full h-2.5 rounded-full bg-error-surface overflow-hidden">
                <div
                  className="h-full bg-error rounded-full"
                  style={{ width: `${limitRatioPct}%` }}
                />
              </div>
              <span className="text-[13px] leading-[18px] text-error-text tabular-nums">
                0 mL – {formatEs(volumeMl, 2)} mL calculado – {formatCleanEs(scheme.maxVolumeMl)} mL
              </span>
            </div>
          )}

          {/* Tres cuadros: Peso, Dosis, Total */}
          <div className="grid grid-cols-3 gap-2">
            <div className="bg-surface-muted rounded-[10px] p-3 flex flex-col gap-0.5">
              <span className="text-[11px] leading-[14px] font-medium text-on-surface-muted">
                Peso
              </span>
              <span className="text-[16px] leading-[22px] font-semibold text-on-surface tabular-nums">
                {formatCleanEs(weightKg)} kg
              </span>
            </div>
            <div className="bg-surface-muted rounded-[10px] p-3 flex flex-col gap-0.5">
              <span className="text-[11px] leading-[14px] font-medium text-on-surface-muted">
                Dosis
              </span>
              <span className="text-[16px] leading-[22px] font-semibold text-on-surface tabular-nums">
                {formatCleanEs(scheme.dosePerKg)} {scheme.doseUnit}
              </span>
            </div>
            <div className="bg-surface-muted rounded-[10px] p-3 flex flex-col gap-0.5">
              <span className="text-[11px] leading-[14px] font-medium text-on-surface-muted">
                Total
              </span>
              <span className="text-[16px] leading-[22px] font-semibold text-on-surface tabular-nums">
                {Number.isInteger(totalDoseAmount)
                  ? `${totalDoseAmount} ${scheme.concUnit}`
                  : `${formatEs(totalDoseAmount, 2)} ${scheme.concUnit}`}
              </span>
            </div>
          </div>

          {/* Filas de detalle */}
          <div className="divide-y divide-outline border-t border-outline">
            {!exceedsMax && (
              <div className="py-2.5 flex items-center justify-between">
                <span className="text-[13px] leading-[18px] text-on-surface-muted">
                  Dosis total
                </span>
                <span className="text-[14px] leading-[20px] text-on-surface font-medium tabular-nums">
                  {Number.isInteger(totalDoseAmount)
                    ? `${totalDoseAmount} ${scheme.concUnit}`
                    : `${formatEs(totalDoseAmount, 2)} ${scheme.concUnit}`}
                </span>
              </div>
            )}
            <div className="pt-2.5 flex items-center justify-between">
              <span className="text-[13px] leading-[18px] text-on-surface-muted">
                Presentación
              </span>
              <span className="text-[14px] leading-[20px] text-on-surface font-medium">
                {scheme.presentationLabel}
              </span>
            </div>
          </div>
        </article>

        {/* Columna derecha en desktop: Cómo se calculó + Avisos + Acciones */}
        <div className="lg:col-span-5 flex flex-col gap-4">
          {/* Tarjeta Cómo se calculó */}
          <article className="bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-2">
            <h2 className="text-[16px] leading-[22px] tracking-[-0.1px] font-semibold text-on-surface">
              Cómo se calculó
            </h2>
            <p className="font-mono text-[13px] leading-[18px] font-medium text-on-surface bg-surface-muted px-3 py-2.5 rounded-[6px] border border-outline break-words">
              {formulaText}
            </p>
          </article>

          {/* Aviso ámbar para medicamentos con esquemas múltiples pendientes */}
          {scheme.pendingValidation && (
            <div
              role="status"
              className="bg-warning-surface border border-warning rounded-xl p-4 flex items-start gap-3 text-warning-text"
            >
              <Info className="w-[22px] h-[22px] text-warning shrink-0 mt-0.5" />
              <span className="text-[14px] leading-[20px] font-medium text-pretty">
                Este medicamento tiene dos esquemas de dosis en la base de datos. Pendiente de
                validar con el médico asesor.
              </span>
            </div>
          )}

          {/* Botones de acción */}
          <div className="flex flex-col gap-3">
            <button
              type="button"
              onClick={onSaveToHistory}
              disabled={isSaved}
              className={`w-full h-[52px] px-6 rounded-[10px] inline-flex items-center justify-center gap-2 transition-all duration-100 cursor-pointer ${
                isSaved
                  ? 'bg-success-surface text-success-text border border-success'
                  : 'bg-primary text-on-primary hover:opacity-95 active:scale-[0.99]'
              }`}
            >
              {isSaved ? (
                <BookmarkCheck className="w-5 h-5" />
              ) : (
                <BookmarkPlus className="w-5 h-5" />
              )}
              <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
                {isSaved ? 'Guardado en historial' : 'Guardar en historial'}
              </span>
            </button>

            <button
              type="button"
              onClick={handleCopy}
              className="w-full h-[52px] px-6 rounded-[10px] bg-surface-card text-on-surface border border-outline-strong inline-flex items-center justify-center gap-2 transition-colors duration-100 hover:bg-surface-muted cursor-pointer"
            >
              {copied ? (
                <Check className="w-5 h-5 text-success" />
              ) : (
                <Copy className="w-5 h-5" />
              )}
              <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
                {copied ? 'Resumen copiado' : 'Copiar resumen'}
              </span>
            </button>

            <button
              type="button"
              onClick={onNewCalculation}
              className="w-full h-[44px] px-4 rounded-[10px] bg-transparent text-on-primary-container inline-flex items-center justify-center gap-2 transition-colors duration-100 hover:bg-primary-container cursor-pointer"
            >
              <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
                Hacer otro cálculo
              </span>
            </button>
          </div>

          <p className="text-[13px] leading-[18px] text-on-surface-muted text-center pb-2">
            Verifica siempre con tu criterio clínico.
          </p>
        </div>
      </div>
    </div>
  );
};
