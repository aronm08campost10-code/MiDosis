import React, { useMemo, useState } from 'react';
import {
  Droplet,
  FlaskConical,
  RotateCcw,
  Search,
  Syringe,
  Trash2,
} from 'lucide-react';
import { HistoryRecord } from '../types/dosing';

interface HistoryScreenProps {
  records: HistoryRecord[];
  onRecalculate: (record: HistoryRecord) => void;
  onDelete: (id: string) => void;
}

type DateFilter = 'today' | 'week' | 'month' | 'all';

function formatRelativeDateTime(timestamp: number): string {
  const d = new Date(timestamp);
  const now = new Date();
  const startOfToday = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime();
  const startOfYesterday = startOfToday - 24 * 60 * 60 * 1000;
  const hh = String(d.getHours()).padStart(2, '0');
  const mm = String(d.getMinutes()).padStart(2, '0');

  if (timestamp >= startOfToday) {
    return `Hoy, ${hh}:${mm}`;
  }
  if (timestamp >= startOfYesterday) {
    return `Ayer, ${hh}:${mm}`;
  }
  return `${d.getDate()}/${d.getMonth() + 1}, ${hh}:${mm}`;
}

export const HistoryScreen: React.FC<HistoryScreenProps> = ({
  records,
  onRecalculate,
  onDelete,
}) => {
  const [query, setQuery] = useState('');
  const [dateFilter, setDateFilter] = useState<DateFilter>('all');

  const filteredRecords = useMemo(() => {
    const now = new Date();
    const startOfToday = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime();
    const weekAgo = now.getTime() - 7 * 24 * 60 * 60 * 1000;
    const monthAgo = now.getTime() - 30 * 24 * 60 * 60 * 1000;
    const q = query.trim().toLowerCase();

    return records.filter((rec) => {
      if (dateFilter === 'today' && rec.timestamp < startOfToday) return false;
      if (dateFilter === 'week' && rec.timestamp < weekAgo) return false;
      if (dateFilter === 'month' && rec.timestamp < monthAgo) return false;

      if (q) {
        const haystack = `${rec.drugName} ${rec.presentation} ${rec.patientLabel} ${rec.formula}`.toLowerCase();
        if (!haystack.includes(q)) return false;
      }
      return true;
    });
  }, [records, query, dateFilter]);

  const alertCount = records.filter((r) => r.hasAlert).length;
  const ageCount = records.filter((r) => r.mode === 'age').length;

  const filterOptions: Array<{ id: DateFilter; label: string }> = [
    { id: 'today', label: 'Hoy' },
    { id: 'week', label: 'Esta semana' },
    { id: 'month', label: 'Mes' },
    { id: 'all', label: 'Todo' },
  ];

  return (
    <div className="flex flex-col gap-4">
      {/* Buscador */}
      <div className="relative flex items-center">
        <Search
          className="w-5 h-5 text-on-surface-muted absolute left-3.5 pointer-events-none"
          aria-hidden="true"
        />
        <input
          type="search"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          aria-label="Buscar medicamento o paciente"
          placeholder="Buscar medicamento o paciente…"
          className="w-full h-11 pl-10 pr-3.5 rounded-[10px] bg-surface-card border border-outline-strong text-[14px] text-on-surface placeholder:text-on-surface-muted focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
        />
      </div>

      {/* Chips de filtro */}
      <div
        className="flex flex-wrap items-center gap-2"
        role="group"
        aria-label="Filtrar por fecha"
      >
        {filterOptions.map((opt) => {
          const active = dateFilter === opt.id;
          return (
            <button
              key={opt.id}
              type="button"
              aria-pressed={active}
              onClick={() => setDateFilter(opt.id)}
              className={`px-3.5 py-2 min-h-[36px] rounded-full text-[12px] leading-[16px] font-semibold transition-colors cursor-pointer whitespace-nowrap ${
                active
                  ? 'bg-primary text-on-primary'
                  : 'bg-surface-card border border-outline text-on-surface-muted hover:bg-surface-muted'
              }`}
            >
              {opt.label}
            </button>
          );
        })}
      </div>

      {/* Tarjeta resumen azul clara */}
      <section className="bg-primary-container rounded-xl p-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2">
        <span className="text-[16px] leading-[22px] font-semibold text-on-primary-container">
          Registro local: {records.length} {records.length === 1 ? 'cálculo' : 'cálculos'}
        </span>
        <div className="flex flex-wrap items-center gap-2">
          <span className="text-[12px] leading-[16px] font-semibold bg-error-surface text-error-text border border-error px-2.5 py-0.5 rounded-full whitespace-nowrap">
            {alertCount} con alerta
          </span>
          <span className="text-[12px] leading-[16px] font-semibold bg-surface-card text-on-surface border border-outline px-2.5 py-0.5 rounded-full whitespace-nowrap">
            {ageCount} por edad
          </span>
        </div>
      </section>

      {/* Lista de cálculos */}
      {filteredRecords.length === 0 ? (
        <div className="bg-surface-card border border-outline rounded-xl p-8 text-center flex flex-col items-center gap-2">
          <p className="text-[15px] font-semibold text-on-surface">
            No se encontraron cálculos
          </p>
          <p className="text-[13px] text-on-surface-muted">
            {records.length === 0
              ? 'Guarda un cálculo desde la pestaña Calcular para verlo aquí.'
              : 'Prueba cambiando el filtro de fecha o el término de búsqueda.'}
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-3">
          {filteredRecords.map((rec) => {
            const Icon =
              rec.presentation === 'Ampolla'
                ? Syringe
                : rec.presentation === 'Gotas'
                ? Droplet
                : FlaskConical;

            return (
              <article
                key={rec.id}
                className="bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-3"
              >
                <header className="flex items-start justify-between gap-2">
                  <div className="flex items-center gap-3 min-w-0">
                    <div
                      className={`w-9 h-9 rounded-[10px] flex items-center justify-center shrink-0 ${
                        rec.hasAlert
                          ? 'bg-error-surface text-error-text'
                          : 'bg-primary-container text-on-primary-container'
                      }`}
                      aria-hidden="true"
                    >
                      <Icon className="w-5 h-5" />
                    </div>
                    <div className="min-w-0">
                      <h2 className="text-[16px] leading-[22px] font-semibold text-on-surface truncate">
                        {rec.drugName}
                      </h2>
                      <p className="text-[13px] leading-[18px] text-on-surface-muted truncate">
                        {formatRelativeDateTime(rec.timestamp)} · {rec.presentation} ·{' '}
                        {rec.patientLabel}
                      </p>
                    </div>
                  </div>
                  <span
                    className={`text-[18px] leading-[24px] font-semibold tabular-nums shrink-0 ${
                      rec.hasAlert ? 'text-error-text' : 'text-on-surface'
                    }`}
                  >
                    {rec.resultValue}
                  </span>
                </header>

                <p className="font-mono text-[13px] leading-[18px] font-medium text-on-surface-muted bg-surface-muted px-2.5 py-1.5 rounded-[6px] break-words">
                  {rec.formula}
                </p>

                <footer className="flex items-center justify-between pt-2 border-t border-outline mt-auto">
                  <button
                    type="button"
                    onClick={() => onRecalculate(rec)}
                    className="px-3 py-2 min-h-[40px] rounded-[10px] bg-primary-container text-on-primary-container inline-flex items-center gap-1.5 hover:opacity-90 transition-opacity cursor-pointer"
                  >
                    <RotateCcw className="w-[16px] h-[16px]" aria-hidden="true" />
                    <span className="text-[12px] leading-[16px] font-semibold whitespace-nowrap">
                      Recalcular
                    </span>
                  </button>
                  <button
                    type="button"
                    onClick={() => onDelete(rec.id)}
                    aria-label={`Eliminar registro de ${rec.drugName}`}
                    className="w-10 h-10 rounded-[10px] text-on-surface-muted hover:text-error-text hover:bg-error-surface inline-flex items-center justify-center transition-colors cursor-pointer"
                  >
                    <Trash2 className="w-5 h-5" aria-hidden="true" />
                  </button>
                </footer>
              </article>
            );
          })}
        </div>
      )}

      {/* Pie */}
      <p className="text-[13px] leading-[18px] text-on-surface-muted text-center pt-1">
        Los cálculos se guardan solo en este dispositivo.
      </p>
    </div>
  );
};
