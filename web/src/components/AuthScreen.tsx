import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  Compass,
  Eye,
  EyeOff,
  Globe,
  Lock,
  LogIn,
  Rocket,
  User,
  UserPlus,
} from 'lucide-react';
import { cosmoApi, type AuthPayload } from '../api/client';
import { getSharedCatalog } from '../bridge/sharedBridge';

type AuthMode = 'CHOICE' | 'CREATE_ACCOUNT' | 'LOGIN';

interface AuthScreenProps {
  onAuthenticated: (payload: AuthPayload) => void;
}

export const AuthScreen: React.FC<AuthScreenProps> = ({ onAuthenticated }) => {
  const catalog = useMemo(() => getSharedCatalog(), []);
  const [mode, setMode] = useState<AuthMode>('CHOICE');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const resetToMode = (nextMode: AuthMode) => {
    setErrorMessage(null);
    setPassword('');
    setConfirmPassword('');
    setMode(nextMode);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);
    const trimmed = username.trim();
    if (trimmed.length < 3 || trimmed.length > 24 || !/^[A-Za-z0-9_.-]+$/.test(trimmed)) {
      setErrorMessage('Username must be 3-24 letters, digits, or _ . -');
      return;
    }
    if (password.length < 6) {
      setErrorMessage('Password must be at least 6 characters.');
      return;
    }
    if (mode === 'CREATE_ACCOUNT' && password !== confirmPassword) {
      setErrorMessage('Passwords do not match.');
      return;
    }

    setIsLoading(true);
    try {
      const payload =
        mode === 'CREATE_ACCOUNT'
          ? await cosmoApi.register(trimmed, password, confirmPassword)
          : await cosmoApi.login(trimmed, password);
      setPassword('');
      setConfirmPassword('');
      onAuthenticated(payload);
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Authentication failed.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="cosmo-scroll relative flex h-[100dvh] w-full items-center justify-center overflow-y-auto bg-[#050816] px-4 py-6">
      <img
        src="/img_space_hero.jpg"
        alt="Cosmo Block deep space backdrop"
        className="pointer-events-none fixed inset-0 h-full w-full object-cover opacity-40"
      />
      <div
        className="pointer-events-none fixed inset-0"
        style={{
          background:
            'linear-gradient(180deg, rgba(5,8,22,0.62) 0%, rgba(11,17,38,0.86) 50%, rgba(5,8,22,0.96) 100%)',
        }}
      />

      <div className="relative z-10 w-full max-w-[460px] rounded-3xl border border-cyan-400/50 bg-[#111A36]/95 p-6 shadow-2xl shadow-cyan-950/50 backdrop-blur-md">
        {mode !== 'CHOICE' ? (
          <div className="mb-4 flex items-center gap-2">
            <button
              type="button"
              onClick={() => resetToMode('CHOICE')}
              aria-label="Back"
              data-testid="auth_back_button"
              className="flex h-12 w-12 items-center justify-center rounded-xl text-cyan-400 transition hover:bg-cyan-400/10"
            >
              <ArrowLeft className="h-5 w-5" />
            </button>
            <h2 className="text-xl font-bold tracking-wide text-cyan-400">
              {mode === 'CREATE_ACCOUNT' ? 'CREATE ACCOUNT' : 'COMMANDER LOGIN'}
            </h2>
          </div>
        ) : (
          <div className="mb-6 flex flex-col items-center text-center">
            <img
              src="/img_cosmo_icon.jpg"
              alt="Cosmo Block Emblem"
              className="h-20 w-20 rounded-2xl border-2 border-cyan-400 object-cover shadow-lg shadow-cyan-500/20"
            />
            <h1 className="mt-4 text-3xl font-extrabold tracking-wider text-cyan-400">
              COSMO BLOCK
            </h1>
            <p className="mt-1 text-base font-semibold text-slate-100">
              3D Voxel Solar System Adventure
            </p>
            <p className="mt-2 text-sm text-slate-400">
              Create your explorer account or log in to resume your worlds, inventory, suits, and planetary progress.
            </p>
            <div className="mt-4 flex flex-wrap justify-center gap-2">
              <span className="inline-flex items-center gap-1.5 rounded-xl border border-[#24325C] bg-[#0B1126] px-3 py-1.5 text-xs font-semibold text-white">
                <Globe className="h-4 w-4 text-cyan-400" />
                {catalog.planets.length} Worlds
              </span>
              <span className="inline-flex items-center gap-1.5 rounded-xl border border-[#24325C] bg-[#0B1126] px-3 py-1.5 text-xs font-semibold text-white">
                <Compass className="h-4 w-4 text-cyan-400" />
                3D WebGL
              </span>
              <span className="inline-flex items-center gap-1.5 rounded-xl border border-[#24325C] bg-[#0B1126] px-3 py-1.5 text-xs font-semibold text-white">
                <Rocket className="h-4 w-4 text-cyan-400" />
                {catalog.planets.length} Bosses
              </span>
            </div>
          </div>
        )}

        {mode === 'CHOICE' ? (
          <div className="flex flex-col gap-3">
            <button
              type="button"
              onClick={() => resetToMode('CREATE_ACCOUNT')}
              data-testid="choice_create_account_button"
              className="flex h-13 w-full items-center justify-center gap-2.5 rounded-2xl bg-cyan-400 px-4 font-bold text-[#050816] transition hover:bg-cyan-300"
            >
              <UserPlus className="h-5 w-5" />
              CREATE ACCOUNT
            </button>
            <button
              type="button"
              onClick={() => resetToMode('LOGIN')}
              data-testid="choice_login_button"
              className="flex h-13 w-full items-center justify-center gap-2.5 rounded-2xl border border-[#24325C] bg-[#0B1126]/80 px-4 font-bold text-slate-100 transition hover:border-violet-400 hover:bg-[#162247]"
            >
              <LogIn className="h-5 w-5 text-violet-400" />
              LOGIN
            </button>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="flex flex-col gap-3.5">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {mode === 'CREATE_ACCOUNT' ? 'Username (3-24 chars)' : 'Username'}
              </label>
              <div className="relative flex items-center">
                <User className="pointer-events-none absolute left-3.5 h-4 w-4 text-cyan-400" />
                <input
                  type="text"
                  autoComplete="username"
                  value={username}
                  onChange={(e) => {
                    setUsername(e.target.value);
                    setErrorMessage(null);
                  }}
                  placeholder="Commander name"
                  data-testid={mode === 'CREATE_ACCOUNT' ? 'register_username_input' : 'login_username_input'}
                  className="h-12 w-full rounded-xl border border-[#24325C] bg-[#0B1126] pl-10 pr-3 text-sm text-white outline-none transition focus:border-cyan-400"
                />
              </div>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {mode === 'CREATE_ACCOUNT' ? 'Password (min 6 chars)' : 'Password'}
              </label>
              <div className="relative flex items-center">
                <Lock className="pointer-events-none absolute left-3.5 h-4 w-4 text-violet-400" />
                <input
                  type={showPassword ? 'text' : 'password'}
                  autoComplete={mode === 'CREATE_ACCOUNT' ? 'new-password' : 'current-password'}
                  value={password}
                  onChange={(e) => {
                    setPassword(e.target.value);
                    setErrorMessage(null);
                  }}
                  placeholder="Enter password"
                  data-testid={mode === 'CREATE_ACCOUNT' ? 'register_password_input' : 'login_password_input'}
                  className="h-12 w-full rounded-xl border border-[#24325C] bg-[#0B1126] pl-10 pr-12 text-sm text-white outline-none transition focus:border-violet-400"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((v) => !v)}
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                  className="absolute right-1 flex h-10 w-10 items-center justify-center rounded-lg text-slate-400 hover:text-white"
                >
                  {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </div>
            </div>

            {mode === 'CREATE_ACCOUNT' && (
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-300">
                  Confirm Password
                </label>
                <div className="relative flex items-center">
                  <Lock className="pointer-events-none absolute left-3.5 h-4 w-4 text-violet-400" />
                  <input
                    type={showConfirmPassword ? 'text' : 'password'}
                    autoComplete="new-password"
                    value={confirmPassword}
                    onChange={(e) => {
                      setConfirmPassword(e.target.value);
                      setErrorMessage(null);
                    }}
                    placeholder="Re-enter password"
                    data-testid="register_confirm_password_input"
                    className="h-12 w-full rounded-xl border border-[#24325C] bg-[#0B1126] pl-10 pr-12 text-sm text-white outline-none transition focus:border-violet-400"
                  />
                  <button
                    type="button"
                    onClick={() => setShowConfirmPassword((v) => !v)}
                    aria-label={showConfirmPassword ? 'Hide password' : 'Show password'}
                    className="absolute right-1 flex h-10 w-10 items-center justify-center rounded-lg text-slate-400 hover:text-white"
                  >
                    {showConfirmPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                  </button>
                </div>
              </div>
            )}

            {errorMessage && (
              <p className="rounded-xl border border-rose-500/40 bg-rose-950/50 px-3 py-2 text-center text-xs font-medium text-rose-300">
                {errorMessage}
              </p>
            )}

            <button
              type="submit"
              disabled={isLoading}
              data-testid={mode === 'CREATE_ACCOUNT' ? 'register_submit_button' : 'login_submit_button'}
              className={`mt-2 flex h-13 w-full items-center justify-center rounded-2xl font-bold transition disabled:opacity-60 ${
                mode === 'CREATE_ACCOUNT'
                  ? 'bg-cyan-400 text-[#050816] hover:bg-cyan-300'
                  : 'bg-violet-500 text-white hover:bg-violet-400'
              }`}
            >
              {isLoading ? 'AUTHENTICATING...' : mode === 'CREATE_ACCOUNT' ? 'CREATE ACCOUNT' : 'LOGIN'}
            </button>

            <button
              type="button"
              onClick={() => resetToMode(mode === 'CREATE_ACCOUNT' ? 'LOGIN' : 'CREATE_ACCOUNT')}
              className="mt-1 h-10 text-sm font-medium text-cyan-400 hover:text-cyan-300"
            >
              {mode === 'CREATE_ACCOUNT'
                ? 'Already have an account? Login'
                : 'New explorer? Create Account'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
};
