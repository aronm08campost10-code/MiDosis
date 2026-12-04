import React from 'react';
import {
  Calculator,
  Droplet,
  FlaskConical,
  Info,
  Syringe,
} from 'lucide-react';
import { GroupedDrugItem } from './DrugsScreen';
import { AgeScheme, WeightScheme } from '../types/dosing';
import { formatCleanEs } from '../utils/calculator';

interface DrugDetailScreenProps {
  drug: GroupedDrugItem;
  onCalculateWeightScheme: (scheme: WeightScheme) => void;
  onCalculateAgeScheme: (scheme: AgeScheme) => void;
}

export const DrugDetailScreen: React.FC<DrugDetailScreenProps> = ({
  drug,
  onCalculateWeightScheme,
  onCalculateAgeScheme,
}) => {
  const primaryCat = drug.categories[0];
  const HeaderIcon =
    primaryCat === 'Ampolla'
      ? Syringe
      : primaryCat === 'Gotas'
      ? Droplet
      : FlaskConical;

  const collectedNotes = Array.from(
    new Set(
      [
        ...drug.weightSchemes.map((s) => s.note).filter(Boolean),
        ...drug.ageSchemes.map((s) => s.note).filter(Boolean),
      ] as string[]
    )
  );

  return (
    <div className="flex flex-col gap-4">
      {/* Tarjeta principal del medicamento */}
      <article className="bg-surface-card border border-outline rounded-xl p-4 flex items-center justify-between gap-3">
        <div className="flex items-center gap-3 min-w-0">
          <div
            className="w-11 h-11 rounded-[10px] bg-primary-container text-on-primary-container flex items-center justify-center shrink-0"
            aria-hidden="true"
          >
            <HeaderIcon className="w-6 h-6" />
          </div>
          <h2 className="text-[22px] leading-[28px] tracking-[-0.3px] font-bold text-on-surface truncate">
            {drug.displayName}
          </h2>
        </div>
        <div className="flex flex-wrap gap-1.5 justify-end shrink-0">
          {drug.categories.map((cat) => (
            <span
              key={cat}
              className="text-[12px] leading-[16px] font-semibold bg-primary-container text-on-primary-container px-3 py-1 rounded-full whitespace-nowrap"
            >
              {cat}
            </span>
          ))}
        </div>
      </article>

      {/* Tarjeta Esquemas registrados */}
      <article className="bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-3">
        <header>
          <h2 className="text-[16px] leading-[22px] tracking-[-0.1px] font-semibold text-on-surface">
            Esquemas registrados
          </h2>
        </header>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-3">
          {drug.weightSchemes.map((scheme) => (
            <div
              key={scheme.id}
              className="border border-outline rounded-[10px] p-4 flex flex-col gap-3 justify-between"
            >
              <div className="flex flex-col gap-2">
                <div className="flex items-baseline justify-between gap-2">
                  <span className="text-[18px] leading-[24px] font-semibold text-on-surface tabular-nums">
                    {formatCleanEs(scheme.dosePerKg)} {scheme.doseUnit}
                  </span>
                  <span className="text-[12px] leading-[16px] font-semibold bg-surface-muted text-on-surface px-2.5 py-0.5 rounded-full whitespace-nowrap">
                    {scheme.presentation}
                  </span>
                </div>
                <p className="text-[14px] leading-[20px] text-on-surface-muted">
                  {scheme.presentationLabel} · Frecuencia {scheme.frequency}
                </p>
                {scheme.indication && (
                  <p className="text-[13px] leading-[18px] text-on-surface-muted">
                    {scheme.indication}
                  </p>
                )}
              </div>

              <button
                type="button"
                onClick={() => onCalculateWeightScheme(scheme)}
                className="w-full h-[52px] px-6 rounded-[10px] bg-primary text-on-primary inline-flex items-center justify-center gap-2 transition-colors duration-100 hover:opacity-95 cursor-pointer"
              >
                <Calculator className="w-5 h-5" aria-hidden="true" />
                <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
                  Calcular
                </span>
              </button>
            </div>
          ))}

          {drug.ageSchemes.map((scheme) => (
            <div
              key={scheme.id}
              className="border border-outline rounded-[10px] p-4 flex flex-col gap-3 justify-between"
            >
              <div className="flex flex-col gap-2">
                <div className="flex items-baseline justify-between gap-2">
                  <span className="text-[18px] leading-[24px] font-semibold text-on-surface">
                    Consulta por edad
                  </span>
                  <span className="text-[12px] leading-[16px] font-semibold bg-surface-muted text-on-surface px-2.5 py-0.5 rounded-full whitespace-nowrap">
                    {scheme.presentation}
                  </span>
                </div>
                <p className="text-[14px] leading-[20px] text-on-surface-muted">
                  {scheme.presentationLabel} · {scheme.indication}
                </p>
                <p className="text-[13px] leading-[18px] text-on-surface-muted">
                  {scheme.brackets.length} rangos etarios · {scheme.mechanism}
                </p>
              </div>

              <button
                type="button"
                onClick={() => onCalculateAgeScheme(scheme)}
                className="w-full h-[52px] px-6 rounded-[10px] bg-primary text-on-primary inline-flex items-center justify-center gap-2 transition-colors duration-100 hover:opacity-95 cursor-pointer"
              >
                <Calculator className="w-5 h-5" aria-hidden="true" />
                <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
                  Calcular
                </span>
              </button>
            </div>
          ))}
        </div>
      </article>

      {/* Aviso gris con límites o notas */}
      {collectedNotes.length > 0 && (
        <div className="bg-surface-muted border border-outline rounded-xl p-4 flex items-start gap-2.5 text-on-surface">
          <Info className="w-5 h-5 text-on-surface-muted shrink-0 mt-0.5" aria-hidden="true" />
          <div className="flex flex-col gap-1">
            {collectedNotes.map((note) => (
              <span key={note} className="text-[14px] leading-[20px] font-medium">
                {note}
              </span>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};
