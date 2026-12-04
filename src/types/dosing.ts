export type PresentationType = 'Jarabe' | 'Gotas' | 'Ampolla';
export type CalculationMode = 'weight' | 'age';
export type UserRole = 'Médico' | 'Practicante' | 'Salud';

export interface UserSession {
  name: string;
  credential: string;
  initials: string;
  role: UserRole;
  isGuest: boolean;
}

export interface WeightScheme {
  id: string;
  drugName: string;
  presentation: PresentationType;
  dosePerKg: number;
  doseUnit: string; // e.g. 'mg/kg' or 'mcg/kg'
  concAmount: number;
  concUnit: string; // e.g. 'mg' or 'mcg'
  concVolumeMl: number;
  presentationLabel: string; // e.g. '2 mg / 5 mL'
  frequency: string; // e.g. 'C/24 x 1-3 d'
  maxVolumeMl?: number;
  pendingValidation?: boolean;
  note?: string;
  indication?: string;
}

export interface AgeBracket {
  minAge: number;
  maxAge: number;
  ageLabel: string;
  doseRangeText: string;
  volumeRangeText: string;
  frequency: string;
  duration: string;
}

export interface AgeScheme {
  id: string;
  drugName: string;
  presentation: 'Jarabe';
  presentationLabel: string;
  indication: string;
  mechanism: string;
  note?: string;
  brackets: AgeBracket[];
}

export interface WeightCalculationResult {
  kind: 'weight';
  scheme: WeightScheme;
  weightKg: number;
  totalDoseAmount: number;
  volumeMl: number;
  exceedsMax: boolean;
  formulaText: string;
  historyFormulaText: string;
  summaryText: string;
}

export interface AgeCalculationResult {
  kind: 'age';
  scheme: AgeScheme;
  ageYears: number;
  bracket: AgeBracket | null;
  formulaText: string;
  summaryText: string;
}

export type CalculationResult = WeightCalculationResult | AgeCalculationResult;

export interface HistoryRecord {
  id: string;
  timestamp: number;
  mode: CalculationMode;
  drugName: string;
  presentation: string;
  patientLabel: string; // e.g. '30 kg' or '5 años'
  resultValue: string; // e.g. '22,50 mL' or '0,83 – 2,5 mL'
  formula: string;
  hasAlert: boolean;
  weightKg?: number;
  ageYears?: number;
  schemeId: string;
}

export interface VerificationTestCase {
  code: string;
  description: string;
  expected: string;
  obtained: string;
  passed: boolean;
}
