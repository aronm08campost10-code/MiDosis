import React, { useState } from 'react';
import { LogOut, Play } from 'lucide-react';
import { DATABASE_COUNTS } from '../data/medications';
import { UserRole, UserSession, VerificationTestCase } from '../types/dosing';
import { runVerificationSuite } from '../utils/calculator';

interface ProfileScreenProps {
  session: UserSession;
  onChangeRole: (role: UserRole) => void;
  onLogout: () => void;
}

const ROLES: UserRole[] = ['Médico', 'Practicante', 'Salud'];

export const ProfileScreen: React.FC<ProfileScreenProps> = ({
  session,
  onChangeRole,
  onLogout,
}) => {
  const [hasExecutedAll, setHasExecutedAll] = useState(false);
  const [testResults, setTestResults] = useState<VerificationTestCase[]>(() =>
    runVerificationSuite().slice(0, 3)
  );

  const handleRunTests = () => {
    const fullResults = runVerificationSuite();
    setTestResults(fullResults);
    setHasExecutedAll(true);
  };

  const passedCount = testResults.filter((t) => t.passed).length;

  return (
    <div className="flex flex-col gap-4">
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
        <div className="lg:col-span-5 flex flex-col gap-4">
          {/* Tarjeta usuario */}
          <article className="bg-surface-card border border-outline rounded-xl p-4 flex items-center justify-between gap-3">
            <div className="flex items-center gap-3 min-w-0">
              <div className="w-12 h-12 rounded-full bg-primary-container text-on-primary-container flex items-center justify-center text-[16px] leading-[22px] font-semibold shrink-0">
                {session.initials}
              </div>
              <div className="min-w-0">
                <h2 className="text-[16px] leading-[22px] font-semibold text-on-surface truncate">
                  {session.name}
                </h2>
                <p className="text-[13px] leading-[18px] text-on-surface-muted truncate">
                  {session.credential}
                </p>
              </div>
            </div>
            <span className="text-[12px] leading-[16px] font-semibold bg-primary-container text-on-primary-container px-3 py-1 rounded-full shrink-0 whitespace-nowrap">
              {session.role}
            </span>
          </article>

          {/* Tarjeta Rol de uso */}
          <article className="bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-3">
            <h2 className="text-[16px] leading-[22px] tracking-[-0.1px] font-semibold text-on-surface">
              Rol de uso
            </h2>
            <div
              role="radiogroup"
              aria-label="Rol de uso"
              className="bg-surface-muted p-1 rounded-xl border border-outline grid grid-cols-3 gap-1"
            >
              {ROLES.map((role) => {
                const active = session.role === role;
                return (
                  <button
                    key={role}
                    type="button"
                    role="radio"
                    aria-checked={active}
                    onClick={() => onChangeRole(role)}
                    className={`rounded-lg py-2 px-2 text-center text-[12px] leading-[16px] font-semibold transition-colors cursor-pointer whitespace-nowrap ${
                      active
                        ? 'bg-primary text-on-primary'
                        : 'bg-transparent text-on-surface-muted hover:text-on-surface'
                    }`}
                  >
                    {role}
                  </button>
                );
              })}
            </div>
          </article>

          {/* Tarjeta Base de datos - iR_Calculate */}
          <article className="bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-2">
            <h2 className="text-[16px] leading-[22px] tracking-[-0.1px] font-semibold text-on-surface">
              Base de datos – iR_Calculate
            </h2>
            <dl className="divide-y divide-outline">
              <div className="py-2 flex items-center justify-between">
                <dt className="text-[14px] leading-[20px] text-on-surface-muted">
                  Jarabe por peso
                </dt>
                <dd className="text-[14px] leading-[20px] text-on-surface font-medium tabular-nums">
                  {DATABASE_COUNTS.jarabePeso}
                </dd>
              </div>
              <div className="py-2 flex items-center justify-between">
                <dt className="text-[14px] leading-[20px] text-on-surface-muted">
                  Jarabe por edad
                </dt>
                <dd className="text-[14px] leading-[20px] text-on-surface font-medium tabular-nums">
                  {DATABASE_COUNTS.jarabeEdad}
                </dd>
              </div>
              <div className="py-2 flex items-center justify-between">
                <dt className="text-[14px] leading-[20px] text-on-surface-muted">
                  Gotas
                </dt>
                <dd className="text-[14px] leading-[20px] text-on-surface font-medium tabular-nums">
                  {DATABASE_COUNTS.gotas}
                </dd>
              </div>
              <div className="py-2 flex items-center justify-between">
                <dt className="text-[14px] leading-[20px] text-on-surface-muted">
                  Ampolla
                </dt>
                <dd className="text-[14px] leading-[20px] text-on-surface font-medium tabular-nums">
                  {DATABASE_COUNTS.ampolla}
                </dd>
              </div>
              <div className="pt-2.5 flex items-center justify-between">
                <dt className="text-[16px] leading-[22px] font-semibold text-on-surface">
                  Total
                </dt>
                <dd className="text-[16px] leading-[22px] font-semibold text-on-primary-container tabular-nums">
                  {DATABASE_COUNTS.total}
                </dd>
              </div>
            </dl>
          </article>
        </div>

        <div className="lg:col-span-7 flex flex-col gap-4">
          {/* Tarjeta Verificación del sistema (CP01-CP08) */}
          <article className="bg-surface-card border border-outline rounded-xl p-4 flex flex-col gap-3">
            <div className="flex items-center justify-between gap-2">
              <h2 className="text-[16px] leading-[22px] tracking-[-0.1px] font-semibold text-on-surface">
                Verificación del sistema (CP01–CP08)
              </h2>
              {hasExecutedAll && (
                <span className="text-[12px] leading-[16px] font-semibold bg-success-surface text-success-text px-2.5 py-0.5 rounded-full whitespace-nowrap">
                  {passedCount}/{testResults.length} aprobadas
                </span>
              )}
            </div>

            <button
              type="button"
              onClick={handleRunTests}
              className="w-full h-11 px-4 rounded-[10px] bg-primary-container text-on-primary-container text-[13px] font-semibold inline-flex items-center justify-center gap-2 hover:opacity-90 transition-opacity cursor-pointer"
            >
              <Play className="w-[18px] h-[18px] fill-current" aria-hidden="true" />
              <span>Ejecutar pruebas</span>
            </button>

            <div className="overflow-x-auto border border-outline rounded-[10px]">
              <table className="w-full text-left border-collapse">
                <thead className="bg-surface-muted border-b border-outline">
                  <tr>
                    <th className="py-2 px-2.5 text-[11px] leading-[14px] font-semibold text-on-surface-muted">
                      Caso
                    </th>
                    <th className="py-2 px-2.5 text-[11px] leading-[14px] font-semibold text-on-surface-muted">
                      Esperado
                    </th>
                    <th className="py-2 px-2.5 text-[11px] leading-[14px] font-semibold text-on-surface-muted">
                      Obtenido
                    </th>
                    <th className="py-2 px-2.5 text-[11px] leading-[14px] font-semibold text-on-surface-muted">
                      Estado
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-outline">
                  {testResults.map((row) => (
                    <tr key={row.code}>
                      <td
                        className="py-2 px-2.5 font-mono text-[13px] leading-[18px] font-medium text-on-surface"
                        title={row.description}
                      >
                        {row.code}
                      </td>
                      <td className="py-2 px-2.5 text-[13px] leading-[18px] text-on-surface tabular-nums">
                        {row.expected}
                      </td>
                      <td className="py-2 px-2.5 text-[13px] leading-[18px] text-on-surface tabular-nums">
                        {row.obtained}
                      </td>
                      <td className="py-2 px-2.5">
                        {row.passed ? (
                          <span className="px-2 py-0.5 rounded-full bg-success-surface text-success-text text-[11px] leading-[14px] font-semibold">
                            OK
                          </span>
                        ) : (
                          <span className="px-2 py-0.5 rounded-full bg-error-surface text-error-text text-[11px] leading-[14px] font-semibold">
                            Error
                          </span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </article>

          {/* Botón secundario Cerrar sesión */}
          <button
            type="button"
            onClick={onLogout}
            className="w-full h-[52px] px-6 rounded-[10px] bg-surface-card text-on-surface border border-outline-strong inline-flex items-center justify-center gap-2 transition-colors duration-100 hover:bg-surface-muted cursor-pointer"
          >
            <LogOut className="w-5 h-5" aria-hidden="true" />
            <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
              Cerrar sesión
            </span>
          </button>

          {/* Pie */}
          <p className="text-[13px] leading-[18px] text-on-surface-muted text-center">
            MiDosis · Prototipo académico
          </p>
        </div>
      </div>
    </div>
  );
};
