import React, { useEffect, useState } from 'react';
import {
  ArrowLeft,
  Calculator,
  History,
  Pill,
  User,
} from 'lucide-react';
import { BrandMark } from './components/BrandMark';
import { CalculatorScreen } from './components/CalculatorScreen';
import { DrugDetailScreen } from './components/DrugDetailScreen';
import { DrugsScreen, GroupedDrugItem } from './components/DrugsScreen';
import { HistoryScreen } from './components/HistoryScreen';
import { LoginScreen } from './components/LoginScreen';
import { ProfileScreen } from './components/ProfileScreen';
import { ResultScreen } from './components/ResultScreen';
import { AGE_SCHEMES, INITIAL_HISTORY, WEIGHT_SCHEMES } from './data/medications';
import {
  AgeCalculationResult,
  AgeScheme,
  CalculationMode,
  HistoryRecord,
  PresentationType,
  UserRole,
  UserSession,
  WeightCalculationResult,
  WeightScheme,
} from './types/dosing';
import {
  calculateWeightDose,
  consultAgeDose,
  formatCleanEs,
  formatEs,
} from './utils/calculator';

type TabId = 'calcular' | 'historial' | 'farmacos' | 'perfil';
type SubView = 'main' | 'result' | 'drug-detail';

const STORAGE_KEYS = {
  SESSION: 'midosis_session_v1',
  HISTORY: 'midosis_history_v1',
};

function loadSession(): UserSession | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.SESSION);
    if (!raw) return null;
    return JSON.parse(raw) as UserSession;
  } catch {
    return null;
  }
}

function loadHistory(): HistoryRecord[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.HISTORY);
    if (!raw) return INITIAL_HISTORY;
    const parsed = JSON.parse(raw) as HistoryRecord[];
    return Array.isArray(parsed) ? parsed : INITIAL_HISTORY;
  } catch {
    return INITIAL_HISTORY;
  }
}

export default function App() {
  const [session, setSession] = useState<UserSession | null>(() => loadSession());
  const [activeTab, setActiveTab] = useState<TabId>('calcular');
  const [subView, setSubView] = useState<SubView>('main');

  // Calculator state
  const [calcMode, setCalcMode] = useState<CalculationMode>('weight');
  const [presentation, setPresentation] = useState<PresentationType>('Jarabe');
  const [weightKg, setWeightKg] = useState<number>(30);
  const [selectedWeightSchemeId, setSelectedWeightSchemeId] = useState<string>('dex-jar-1');
  const [ageYears, setAgeYears] = useState<number>(5);
  const [selectedAgeSchemeId, setSelectedAgeSchemeId] = useState<string>('dextro-edad-1');
  const [consultedAgeResult, setConsultedAgeResult] = useState<AgeCalculationResult | null>(
    () => consultAgeDose(AGE_SCHEMES[0], 5)
  );
  const [savedAgeResultKey, setSavedAgeResultKey] = useState<string | null>(null);

  // Result state
  const [activeWeightResult, setActiveWeightResult] =
    useState<WeightCalculationResult | null>(null);
  const [isCurrentResultSaved, setIsCurrentResultSaved] = useState(false);

  // History state
  const [history, setHistory] = useState<HistoryRecord[]>(() => loadHistory());

  // Drug detail state
  const [selectedDrug, setSelectedDrug] = useState<GroupedDrugItem | null>(null);

  useEffect(() => {
    try {
      if (session) {
        localStorage.setItem(STORAGE_KEYS.SESSION, JSON.stringify(session));
      } else {
        localStorage.removeItem(STORAGE_KEYS.SESSION);
      }
    } catch {
      // Ignore storage quota errors
    }
  }, [session]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.HISTORY, JSON.stringify(history));
    } catch {
      // Ignore storage quota errors
    }
  }, [history]);

  const handleLogin = (newSession: UserSession) => {
    setSession(newSession);
    setActiveTab('calcular');
    setSubView('main');
  };

  const handleLogout = () => {
    setSession(null);
    setActiveTab('calcular');
    setSubView('main');
  };

  const handleChangeRole = (role: UserRole) => {
    if (!session) return;
    setSession({ ...session, role });
  };

  const handlePresentationChange = (nextPres: PresentationType) => {
    setPresentation(nextPres);
    const firstForPres = WEIGHT_SCHEMES.find((s) => s.presentation === nextPres);
    if (firstForPres) {
      setSelectedWeightSchemeId(firstForPres.id);
    }
  };

  const handleCalculateWeight = (scheme: WeightScheme, weight: number) => {
    const res = calculateWeightDose(scheme, weight);
    setActiveWeightResult(res);
    setIsCurrentResultSaved(false);
    setSubView('result');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleSaveWeightResult = () => {
    if (!activeWeightResult || isCurrentResultSaved) return;
    const { scheme, weightKg: w, volumeMl, exceedsMax, historyFormulaText } =
      activeWeightResult;
    const newRecord: HistoryRecord = {
      id: `hist-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
      timestamp: Date.now(),
      mode: 'weight',
      drugName: scheme.drugName,
      presentation: scheme.presentation,
      patientLabel: `${formatCleanEs(w)} kg`,
      resultValue: `${formatEs(volumeMl, 2)} mL`,
      formula: historyFormulaText,
      hasAlert: exceedsMax,
      weightKg: w,
      schemeId: scheme.id,
    };
    setHistory((prev) => [newRecord, ...prev]);
    setIsCurrentResultSaved(true);
  };

  const handleConsultAge = () => {
    const scheme =
      AGE_SCHEMES.find((s) => s.id === selectedAgeSchemeId) || AGE_SCHEMES[0];
    setConsultedAgeResult(consultAgeDose(scheme, ageYears));
  };

  const handleSaveAgeResult = (res: AgeCalculationResult) => {
    if (!res.bracket) return;
    const key = `${res.scheme.id}-${res.ageYears}`;
    if (savedAgeResultKey === key) return;

    const newRecord: HistoryRecord = {
      id: `hist-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
      timestamp: Date.now(),
      mode: 'age',
      drugName: res.scheme.drugName,
      presentation: res.scheme.presentation,
      patientLabel: `${res.ageYears} años`,
      resultValue: res.bracket.volumeRangeText,
      formula: res.formulaText,
      hasAlert: false,
      ageYears: res.ageYears,
      schemeId: res.scheme.id,
    };
    setHistory((prev) => [newRecord, ...prev]);
    setSavedAgeResultKey(key);
  };

  const handleRecalculateFromHistory = (rec: HistoryRecord) => {
    if (rec.mode === 'weight') {
      const scheme = WEIGHT_SCHEMES.find((s) => s.id === rec.schemeId);
      if (scheme) {
        setCalcMode('weight');
        setPresentation(scheme.presentation);
        setSelectedWeightSchemeId(scheme.id);
        setWeightKg(rec.weightKg ?? 20);
      }
    } else {
      const scheme = AGE_SCHEMES.find((s) => s.id === rec.schemeId);
      if (scheme) {
        setCalcMode('age');
        setSelectedAgeSchemeId(scheme.id);
        const age = rec.ageYears ?? 5;
        setAgeYears(age);
        setConsultedAgeResult(consultAgeDose(scheme, age));
      }
    }
    setActiveTab('calcular');
    setSubView('main');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDeleteHistory = (id: string) => {
    setHistory((prev) => prev.filter((item) => item.id !== id));
  };

  const handleCalculateFromDrugDetailWeight = (scheme: WeightScheme) => {
    setCalcMode('weight');
    setPresentation(scheme.presentation);
    setSelectedWeightSchemeId(scheme.id);
    setActiveTab('calcular');
    setSubView('main');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCalculateFromDrugDetailAge = (scheme: AgeScheme) => {
    setCalcMode('age');
    setSelectedAgeSchemeId(scheme.id);
    setConsultedAgeResult(consultAgeDose(scheme, ageYears));
    setActiveTab('calcular');
    setSubView('main');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleSelectTab = (tab: TabId) => {
    setActiveTab(tab);
    setSubView('main');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  if (!session) {
    return <LoginScreen onLogin={handleLogin} />;
  }

  const navItems: Array<{
    id: TabId;
    label: string;
    icon: React.ComponentType<{ className?: string }>;
  }> = [
    { id: 'calcular', label: 'Calcular', icon: Calculator },
    { id: 'historial', label: 'Historial', icon: History },
    { id: 'farmacos', label: 'Fármacos', icon: Pill },
    { id: 'perfil', label: 'Perfil', icon: User },
  ];

  const isSubView = subView === 'result' || subView === 'drug-detail';

  const headerTitle =
    subView === 'result'
      ? 'Resultado del cálculo'
      : subView === 'drug-detail'
      ? 'Ficha de medicamento'
      : activeTab === 'calcular'
      ? 'Nuevo cálculo'
      : activeTab === 'historial'
      ? 'Historial'
      : activeTab === 'farmacos'
      ? 'Fármacos'
      : 'Perfil';

  return (
    <div className="min-h-screen bg-surface flex flex-col lg:flex-row">
      {/* Navegación lateral de escritorio */}
      <aside className="hidden lg:flex lg:flex-col lg:w-64 lg:shrink-0 bg-surface-card border-r border-outline sticky top-0 h-screen p-4 justify-between">
        <div className="flex flex-col gap-6">
          <div className="flex items-center gap-3 px-2 pt-1">
            <BrandMark size="sm" />
            <div className="min-w-0">
              <span className="font-display text-[18px] leading-[22px] font-bold text-on-surface block truncate">
                MiDosis
              </span>
              <span className="text-[12px] leading-[16px] text-on-surface-muted block truncate">
                Cálculo clínico
              </span>
            </div>
          </div>

          <nav aria-label="Navegación principal de escritorio" className="flex flex-col gap-1">
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => handleSelectTab(item.id)}
                  aria-current={isActive ? 'page' : undefined}
                  className={`w-full px-3 py-2.5 rounded-[10px] flex items-center gap-3 text-left transition-colors cursor-pointer whitespace-nowrap ${
                    isActive
                      ? 'bg-primary-container text-on-primary-container font-semibold'
                      : 'text-on-surface-muted hover:bg-surface-muted hover:text-on-surface font-medium'
                  }`}
                >
                  <Icon className="w-5 h-5 shrink-0" aria-hidden="true" />
                  <span className="text-[14px] leading-[20px]">{item.label}</span>
                </button>
              );
            })}
          </nav>
        </div>

        <button
          type="button"
          onClick={() => handleSelectTab('perfil')}
          className="flex items-center gap-3 p-2.5 rounded-[10px] border border-outline bg-surface hover:bg-surface-muted transition-colors text-left cursor-pointer"
        >
          <div className="w-9 h-9 rounded-full bg-primary-container text-on-primary-container flex items-center justify-center text-[13px] font-semibold shrink-0">
            {session.initials}
          </div>
          <div className="min-w-0 flex-1">
            <p className="text-[13px] leading-[18px] font-semibold text-on-surface truncate">
              {session.name}
            </p>
            <p className="text-[11px] leading-[14px] text-on-surface-muted truncate">
              {session.role} · {session.credential}
            </p>
          </div>
        </button>
      </aside>

      {/* Contenedor principal */}
      <div className="flex-1 flex flex-col min-w-0 max-w-md mx-auto w-full lg:max-w-5xl lg:mx-auto">
        {/* Encabezado */}
        <header className="bg-surface-card border-b border-outline px-4 lg:px-8 py-3 flex items-center gap-3 sticky top-0 z-10">
          {isSubView ? (
            <button
              type="button"
              onClick={() => setSubView('main')}
              aria-label="Volver"
              className="w-10 h-10 rounded-[10px] bg-transparent text-on-surface inline-flex items-center justify-center hover:bg-surface-muted transition-colors cursor-pointer shrink-0"
            >
              <ArrowLeft className="w-[22px] h-[22px]" aria-hidden="true" />
            </button>
          ) : (
            <div className="lg:hidden">
              <BrandMark size="sm" />
            </div>
          )}
          <h1
            className={`text-on-surface truncate ${
              isSubView
                ? 'text-[18px] leading-[24px] tracking-[-0.2px] font-semibold'
                : 'text-[22px] leading-[28px] tracking-[-0.3px] font-bold'
            }`}
          >
            {headerTitle}
          </h1>
        </header>

        {/* Contenido */}
        <main
          className={`flex-1 px-4 lg:px-8 py-4 lg:py-6 ${
            isSubView ? 'pb-8' : 'pb-24 lg:pb-8'
          }`}
        >
          {subView === 'result' && activeWeightResult ? (
            <ResultScreen
              result={activeWeightResult}
              isSaved={isCurrentResultSaved}
              onSaveToHistory={handleSaveWeightResult}
              onNewCalculation={() => setSubView('main')}
            />
          ) : subView === 'drug-detail' && selectedDrug ? (
            <DrugDetailScreen
              drug={selectedDrug}
              onCalculateWeightScheme={handleCalculateFromDrugDetailWeight}
              onCalculateAgeScheme={handleCalculateFromDrugDetailAge}
            />
          ) : activeTab === 'calcular' ? (
            <CalculatorScreen
              mode={calcMode}
              onModeChange={setCalcMode}
              presentation={presentation}
              onPresentationChange={handlePresentationChange}
              weightKg={weightKg}
              onWeightChange={setWeightKg}
              selectedWeightSchemeId={selectedWeightSchemeId}
              onSelectWeightScheme={setSelectedWeightSchemeId}
              onCalculateWeight={handleCalculateWeight}
              ageYears={ageYears}
              onAgeChange={(age) => {
                setAgeYears(age);
                const scheme =
                  AGE_SCHEMES.find((s) => s.id === selectedAgeSchemeId) ||
                  AGE_SCHEMES[0];
                setConsultedAgeResult(consultAgeDose(scheme, age));
              }}
              selectedAgeSchemeId={selectedAgeSchemeId}
              onSelectAgeScheme={(id) => {
                setSelectedAgeSchemeId(id);
                const scheme =
                  AGE_SCHEMES.find((s) => s.id === id) || AGE_SCHEMES[0];
                setConsultedAgeResult(consultAgeDose(scheme, ageYears));
              }}
              consultedAgeResult={consultedAgeResult}
              onConsultAge={handleConsultAge}
              onSaveAgeResult={handleSaveAgeResult}
              savedAgeResultKey={savedAgeResultKey}
            />
          ) : activeTab === 'historial' ? (
            <HistoryScreen
              records={history}
              onRecalculate={handleRecalculateFromHistory}
              onDelete={handleDeleteHistory}
            />
          ) : activeTab === 'farmacos' ? (
            <DrugsScreen
              onSelectDrug={(drug) => {
                setSelectedDrug(drug);
                setSubView('drug-detail');
                window.scrollTo({ top: 0, behavior: 'smooth' });
              }}
            />
          ) : (
            <ProfileScreen
              session={session}
              onChangeRole={handleChangeRole}
              onLogout={handleLogout}
            />
          )}
        </main>
      </div>

      {/* Barra inferior con 4 pestañas en móvil */}
      {!isSubView && (
        <nav
          aria-label="Navegación principal"
          className="lg:hidden fixed bottom-0 left-0 right-0 bg-surface-card border-t border-outline z-20"
        >
          <div className="max-w-md mx-auto grid grid-cols-4 py-2 px-2">
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => handleSelectTab(item.id)}
                  aria-current={isActive ? 'page' : undefined}
                  className={`flex flex-col items-center gap-1 py-1 cursor-pointer transition-colors ${
                    isActive
                      ? 'text-on-primary-container'
                      : 'text-on-surface-muted hover:text-on-surface'
                  }`}
                >
                  <span
                    className={`px-3 py-0.5 rounded-full inline-flex items-center justify-center ${
                      isActive ? 'bg-primary-container' : ''
                    }`}
                  >
                    <Icon className="w-5 h-5" aria-hidden="true" />
                  </span>
                  <span className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold whitespace-nowrap">
                    {item.label}
                  </span>
                </button>
              );
            })}
          </div>
        </nav>
      )}
    </div>
  );
}
