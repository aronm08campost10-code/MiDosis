import React, { useMemo, useState } from 'react';
import {
  ChevronRight,
  Droplet,
  FlaskConical,
  Search,
  Syringe,
} from 'lucide-react';
import { AGE_SCHEMES, WEIGHT_SCHEMES } from '../data/medications';
import { AgeScheme, WeightScheme } from '../types/dosing';

export interface GroupedDrugItem {
  key: string;
  displayName: string;
  weightSchemes: WeightScheme[];
  ageSchemes: AgeScheme[];
  categories: Array<'Jarabe' | 'Por edad' | 'Gotas' | 'Ampolla'>;
  totalSchemes: number;
  subtitle: string;
}

interface DrugsScreenProps {
  onSelectDrug: (drug: GroupedDrugItem) => void;
}

type CatalogFilter = 'Todos' | 'Jarabe' | 'Por edad' | 'Gotas' | 'Ampolla';

function normalizeDrugGroupKey(name: string): string {
  // Group related variants cleanly while keeping distinct clinical entries readable
  return name
    .replace(/\s*\(200 mg\/5 mL\)/i, '')
    .replace(/\s*\(Meningitis\)/i, '')
    .replace(/\s*\(edad\)/i, '')
    .trim();
}

export function buildGroupedDrugs(): GroupedDrugItem[] {
  const map = new Map<
    string,
    {
      displayName: string;
      weightSchemes: WeightScheme[];
      ageSchemes: AgeScheme[];
    }
  >();

  for (const s of WEIGHT_SCHEMES) {
    const key = normalizeDrugGroupKey(s.drugName);
    const existing = map.get(key) || {
      displayName: key,
      weightSchemes: [],
      ageSchemes: [],
    };
    existing.weightSchemes.push(s);
    map.set(key, existing);
  }

  for (const s of AGE_SCHEMES) {
    const key = normalizeDrugGroupKey(s.drugName);
    const existing = map.get(key) || {
      displayName: key,
      weightSchemes: [],
      ageSchemes: [],
    };
    existing.ageSchemes.push(s);
    map.set(key, existing);
  }

  const list: GroupedDrugItem[] = [];
  for (const [key, entry] of map.entries()) {
    const cats = new Set<'Jarabe' | 'Por edad' | 'Gotas' | 'Ampolla'>();
    const labelParts: string[] = [];

    if (entry.ageSchemes.length > 0) {
      cats.add('Por edad');
      labelParts.push('Por edad');
    }
    if (entry.weightSchemes.some((w) => w.presentation === 'Jarabe')) {
      cats.add('Jarabe');
      labelParts.push('Jarabe');
    }
    if (entry.weightSchemes.some((w) => w.presentation === 'Gotas')) {
      cats.add('Gotas');
      labelParts.push('Gotas');
    }
    if (entry.weightSchemes.some((w) => w.presentation === 'Ampolla')) {
      cats.add('Ampolla');
      labelParts.push('Ampolla');
    }

    const totalSchemes = entry.weightSchemes.length + entry.ageSchemes.length;
    const schemeWord = totalSchemes === 1 ? 'esquema' : 'esquemas';

    list.push({
      key,
      displayName: entry.displayName,
      weightSchemes: entry.weightSchemes,
      ageSchemes: entry.ageSchemes,
      categories: Array.from(cats),
      totalSchemes,
      subtitle: `${labelParts.join(' · ')} · ${totalSchemes} ${schemeWord}`,
    });
  }

  return list.sort((a, b) => a.displayName.localeCompare(b.displayName, 'es'));
}

export const DrugsScreen: React.FC<DrugsScreenProps> = ({ onSelectDrug }) => {
  const [query, setQuery] = useState('');
  const [filter, setFilter] = useState<CatalogFilter>('Todos');

  const allDrugs = useMemo(() => buildGroupedDrugs(), []);

  const filteredDrugs = useMemo(() => {
    const q = query.trim().toLowerCase();
    return allDrugs.filter((drug) => {
      if (filter !== 'Todos' && !drug.categories.includes(filter)) {
        return false;
      }
      if (q) {
        const matchName = drug.displayName.toLowerCase().includes(q);
        const matchSub = drug.subtitle.toLowerCase().includes(q);
        return matchName || matchSub;
      }
      return true;
    });
  }, [allDrugs, query, filter]);

  const filterChips: CatalogFilter[] = [
    'Todos',
    'Jarabe',
    'Por edad',
    'Gotas',
    'Ampolla',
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
          aria-label="Buscar medicamento"
          placeholder="Buscar medicamento…"
          className="w-full h-11 pl-10 pr-3.5 rounded-[10px] bg-surface-card border border-outline-strong text-[14px] text-on-surface placeholder:text-on-surface-muted focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
        />
      </div>

      {/* Chips de filtro */}
      <div
        className="flex flex-wrap items-center gap-2"
        role="group"
        aria-label="Filtrar por presentación"
      >
        {filterChips.map((chip) => {
          const active = filter === chip;
          return (
            <button
              key={chip}
              type="button"
              aria-pressed={active}
              onClick={() => setFilter(chip)}
              className={`px-3.5 py-2 min-h-[36px] rounded-full text-[12px] leading-[16px] font-semibold transition-colors cursor-pointer whitespace-nowrap ${
                active
                  ? 'bg-primary text-on-primary'
                  : 'bg-surface-card border border-outline text-on-surface-muted hover:bg-surface-muted'
              }`}
            >
              {chip}
            </button>
          );
        })}
      </div>

      {/* Lista alfabética */}
      {filteredDrugs.length === 0 ? (
        <div className="bg-surface-card border border-outline rounded-xl p-8 text-center">
          <p className="text-[15px] font-semibold text-on-surface">
            Sin coincidencias para "{query}"
          </p>
          <p className="text-[13px] text-on-surface-muted mt-1">
            Intenta buscar otro principio activo o limpia el filtro.
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-2.5">
          {filteredDrugs.map((drug) => {
            const primaryCat = drug.categories[0];
            const Icon =
              primaryCat === 'Ampolla'
                ? Syringe
                : primaryCat === 'Gotas'
                ? Droplet
                : FlaskConical;

            return (
              <button
                key={drug.key}
                type="button"
                onClick={() => onSelectDrug(drug)}
                className="w-full text-left bg-surface-card border border-outline rounded-xl p-4 flex items-center justify-between gap-3 hover:bg-surface-muted transition-colors cursor-pointer"
              >
                <div className="flex items-center gap-3 min-w-0">
                  <div
                    className="w-9 h-9 rounded-[10px] bg-primary-container text-on-primary-container flex items-center justify-center shrink-0"
                    aria-hidden="true"
                  >
                    <Icon className="w-5 h-5" />
                  </div>
                  <div className="min-w-0">
                    <h2 className="text-[16px] leading-[22px] font-semibold text-on-surface truncate">
                      {drug.displayName}
                    </h2>
                    <p className="text-[13px] leading-[18px] text-on-surface-muted truncate">
                      {drug.subtitle}
                    </p>
                  </div>
                </div>
                <ChevronRight
                  className="w-5 h-5 text-on-surface-muted shrink-0"
                  aria-hidden="true"
                />
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
};
