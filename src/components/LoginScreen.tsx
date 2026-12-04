import React, { useState } from 'react';
import { Eye, EyeOff } from 'lucide-react';
import { BrandMark } from './BrandMark';
import { UserSession } from '../types/dosing';

interface LoginScreenProps {
  onLogin: (session: UserSession) => void;
}

function deriveUserFromCredential(credential: string): UserSession {
  const trimmed = credential.trim();
  if (!trimmed || trimmed.toLowerCase().includes('64821') || trimmed.toLowerCase().includes('valeria')) {
    return {
      name: 'Dra. Valeria Paredes',
      credential: trimmed || 'CMP 64821',
      initials: 'VP',
      role: 'Médico',
      isGuest: false,
    };
  }

  if (trimmed.includes('@')) {
    const localPart = trimmed.split('@')[0].replace(/[._-]+/g, ' ').trim();
    const parts = localPart.split(/\s+/).filter(Boolean);
    const displayName = parts
      .map((p) => p.charAt(0).toUpperCase() + p.slice(1).toLowerCase())
      .join(' ');
    const initials =
      parts.length >= 2
        ? (parts[0][0] + parts[1][0]).toUpperCase()
        : localPart.slice(0, 2).toUpperCase() || 'MD';
    return {
      name: displayName || 'Personal de salud',
      credential: trimmed,
      initials,
      role: 'Médico',
      isGuest: false,
    };
  }

  return {
    name: 'Dra. Valeria Paredes',
    credential: trimmed.toUpperCase(),
    initials: 'VP',
    role: 'Médico',
    isGuest: false,
  };
}

export const LoginScreen: React.FC<LoginScreenProps> = ({ onLogin }) => {
  const [credential, setCredential] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!credential.trim() && !password.trim()) {
      // Allow quick demo sign-in or prompt gently if blank? Wait: let's require at least credential or fill demo if user wants, or show clear helper!
      setErrorMsg('Ingresa tu colegiatura o correo para iniciar sesión, o continúa como invitado.');
      return;
    }
    setErrorMsg(null);
    onLogin(deriveUserFromCredential(credential));
  };

  const handleGuest = () => {
    setErrorMsg(null);
    onLogin({
      name: 'Usuario invitado',
      credential: 'Acceso local de demostración',
      initials: 'IN',
      role: 'Salud',
      isGuest: true,
    });
  };

  return (
    <main className="min-h-screen bg-surface max-w-md mx-auto px-4 py-6 flex flex-col justify-center gap-6">
      {/* Logo y título centrado */}
      <div className="flex flex-col items-center text-center gap-2">
        <BrandMark size="lg" />
        <h1 className="font-display text-[32px] leading-[38px] tracking-[-0.5px] font-bold text-on-surface">
          MiDosis
        </h1>
        <p className="text-[14px] leading-[20px] text-on-surface-muted max-w-xs text-pretty">
          Cálculo de dosis de medicamentos por peso y edad
        </p>
      </div>

      {/* Tarjeta Acceso del personal de salud */}
      <article className="bg-surface-card border border-outline rounded-xl p-6 flex flex-col gap-4">
        <header>
          <h2 className="text-[18px] leading-[24px] tracking-[-0.2px] font-semibold text-on-surface">
            Acceso del personal de salud
          </h2>
        </header>

        <form className="flex flex-col gap-4" onSubmit={handleSubmit} noValidate>
          <label className="flex flex-col gap-1.5">
            <span className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface">
              Colegiatura o correo
            </span>
            <input
              type="text"
              value={credential}
              onChange={(e) => {
                setCredential(e.target.value);
                if (errorMsg) setErrorMsg(null);
              }}
              placeholder="CMP 12345 o correo"
              autoComplete="username"
              className="h-12 px-3.5 rounded-[10px] bg-surface-card border border-outline-strong text-[14px] text-on-surface placeholder:text-on-surface-muted focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
            />
          </label>

          <div className="flex flex-col gap-1.5">
            <label
              htmlFor="login-password"
              className="text-[12px] leading-[16px] tracking-[0.1px] font-semibold text-on-surface"
            >
              Contraseña
            </label>
            <div className="relative flex items-center">
              <input
                id="login-password"
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  if (errorMsg) setErrorMsg(null);
                }}
                placeholder="Ingresa tu contraseña"
                autoComplete="current-password"
                className="w-full h-12 pl-3.5 pr-12 rounded-[10px] bg-surface-card border border-outline-strong text-[14px] text-on-surface placeholder:text-on-surface-muted focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary"
              />
              <button
                type="button"
                onClick={() => setShowPassword((prev) => !prev)}
                aria-label={showPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'}
                className="absolute right-1.5 w-10 h-10 rounded-[10px] flex items-center justify-center text-on-surface-muted hover:text-on-surface hover:bg-surface-muted transition-colors"
              >
                {showPassword ? <EyeOff className="w-5 h-5" /> : <Eye className="w-5 h-5" />}
              </button>
            </div>
          </div>

          {errorMsg && (
            <p role="alert" className="text-[13px] leading-[18px] text-error-text bg-error-surface border border-error rounded-[10px] px-3 py-2">
              {errorMsg}
            </p>
          )}

          <button
            type="submit"
            className="w-full h-[52px] px-6 rounded-[10px] bg-primary text-on-primary inline-flex items-center justify-center gap-2 transition-all duration-100 hover:opacity-95 active:scale-[0.99] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary cursor-pointer"
          >
            <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
              Iniciar sesión
            </span>
          </button>
        </form>
      </article>

      {/* Separador o + Continuar como invitado */}
      <div className="flex flex-col gap-3">
        <div className="flex items-center gap-3">
          <div className="flex-1 h-px bg-outline" />
          <span className="text-[13px] leading-[18px] text-on-surface-muted">o</span>
          <div className="flex-1 h-px bg-outline" />
        </div>

        <button
          type="button"
          onClick={handleGuest}
          className="w-full h-[52px] px-6 rounded-[10px] bg-surface-card text-on-surface border border-outline-strong inline-flex items-center justify-center gap-2 transition-all duration-100 hover:bg-surface-muted active:scale-[0.99] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary cursor-pointer"
        >
          <span className="text-[15px] leading-[20px] font-semibold whitespace-nowrap">
            Continuar como invitado
          </span>
        </button>
      </div>

      {/* Nota académica */}
      <p className="text-[13px] leading-[18px] text-on-surface-muted text-center text-pretty">
        Prototipo académico. El acceso es de demostración y aún no se verifica con un servidor.
      </p>
    </main>
  );
};
