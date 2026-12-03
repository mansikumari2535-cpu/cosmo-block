import React, { useMemo, useState } from 'react';
import {
  Globe,
  Hammer,
  LogOut,
  Music,
  Play,
  Shield,
  Volume2,
  VolumeX,
  X,
} from 'lucide-react';
import { getSharedCatalog } from '../bridge/sharedBridge';
import { decodeCsvList, type CommanderProfileApi } from '../types/cosmo';

interface MainMenuProps {
  profile: CommanderProfileApi;
  onPlay: (mode: 'SURVIVAL' | 'CREATIVE', overridePlanetId?: string) => void;
  onToggleMusic: () => void;
  onToggleSfx: () => void;
  onLogout: () => void;
}

export const MainMenu: React.FC<MainMenuProps> = ({
  profile,
  onPlay,
  onToggleMusic,
  onToggleSfx,
  onLogout,
}) => {
  const catalog = useMemo(() => getSharedCatalog(), []);
  const [selectedMode, setSelectedMode] = useState<'SURVIVAL' | 'CREATIVE'>(
    profile.gameMode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL'
  );
  const [showWorldMap, setShowWorldMap] = useState(false);

  const activePlanet = useMemo(
    () => catalog.planets.find((p) => p.id === profile.activePlanetId) || catalog.planets[0],
    [catalog.planets, profile.activePlanetId]
  );
  const equippedSuit = useMemo(
    () => catalog.items.find((i) => i.id === profile.equippedSuitId),
    [catalog.items, profile.equippedSuitId]
  );
  const unlockedPlanets = useMemo(
    () => decodeCsvList(profile.unlockedPlanetsCsv),
    [profile.unlockedPlanetsCsv]
  );
  const defeatedBosses = useMemo(
    () => decodeCsvList(profile.defeatedBossesCsv),
    [profile.defeatedBossesCsv]
  );

  return (
    <div className="relative flex min-h-screen w-full flex-col items-center overflow-y-auto bg-[#050816] px-4 py-6">
      <img
        src="/img_space_hero.jpg"
        alt="Space exploration backdrop"
        className="pointer-events-none fixed inset-0 h-full w-full object-cover opacity-35"
      />
      <div
        className="pointer-events-none fixed inset-0"
        style={{
          background:
            'linear-gradient(180deg, rgba(5,8,22,0.55) 0%, rgba(11,17,38,0.88) 50%, rgba(5,8,22,0.96) 100%)',
        }}
      />

      <div className="relative z-10 flex w-full max-w-[620px] flex-col items-center">
        {/* Top Utility Row */}
        <div className="flex w-full items-center justify-between gap-3">
          <div className="flex items-center gap-3 rounded-2xl border border-[#24325C] bg-[#111A36]/90 px-3.5 py-2">
            <span className="text-xs font-bold tracking-wider text-cyan-400">
              CMDR {profile.commanderName.toUpperCase()}
            </span>
            <span className="text-xs font-bold text-amber-400">LVL {profile.level}</span>
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onToggleMusic}
              aria-label="Toggle Music"
              data-testid="menu_music_toggle"
              className="flex h-11 w-11 items-center justify-center rounded-xl border border-[#24325C] bg-[#111A36]/90 transition hover:border-cyan-400"
            >
              <Music className={`h-5 w-5 ${profile.musicEnabled ? 'text-cyan-400' : 'text-slate-500'}`} />
            </button>
            <button
              type="button"
              onClick={onToggleSfx}
              aria-label="Toggle Sound Effects"
              data-testid="menu_sfx_toggle"
              className="flex h-11 w-11 items-center justify-center rounded-xl border border-[#24325C] bg-[#111A36]/90 transition hover:border-cyan-400"
            >
              {profile.sfxEnabled ? (
                <Volume2 className="h-5 w-5 text-cyan-400" />
              ) : (
                <VolumeX className="h-5 w-5 text-slate-500" />
              )}
            </button>
            <button
              type="button"
              onClick={onLogout}
              aria-label="Logout"
              data-testid="menu_logout_button"
              className="flex h-11 w-11 items-center justify-center rounded-xl border border-[#24325C] bg-[#111A36]/90 text-rose-400 transition hover:border-rose-400"
            >
              <LogOut className="h-5 w-5" />
            </button>
          </div>
        </div>

        {/* Hero Title */}
        <div className="mt-5 flex flex-col items-center text-center">
          <img
            src="/img_cosmo_icon.jpg"
            alt="Cosmo Block Logo"
            className="h-18 w-18 rounded-2xl border-2 border-cyan-400 object-cover shadow-lg shadow-cyan-500/20"
          />
          <h1 className="mt-3 text-4xl font-black tracking-wider text-white">COSMO BLOCK</h1>
          <p className="mt-1 text-xs font-bold tracking-[0.2em] text-cyan-400">
            EXPLORE • MINE • CRAFT • CONQUER THE SUN
          </p>
        </div>

        {/* Status Card */}
        <div className="mt-5 flex w-full items-center justify-between rounded-2xl border border-[#24325C] bg-[#111A36]/90 p-4">
          <div>
            <p className="text-[11px] font-bold tracking-wider text-slate-400">CURRENT LOCATION</p>
            <p className="text-xl font-extrabold" style={{ color: activePlanet?.themeHex || '#38BDF8' }}>
              {(activePlanet?.name || 'Earth').toUpperCase()}
            </p>
            <p className="text-sm text-slate-200">{equippedSuit?.name || 'Basic Space Suit'}</p>
          </div>
          <div className="text-right">
            <p className="text-[11px] font-bold tracking-wider text-slate-400">WORLD PROGRESS</p>
            <p className="text-base font-bold text-cyan-400">
              {unlockedPlanets.length} / {catalog.planets.length} Worlds
            </p>
            <p className="text-sm font-semibold text-violet-400">
              {defeatedBosses.length} / {catalog.planets.length} Bosses
            </p>
          </div>
        </div>

        {/* Game Mode Cards */}
        <div className="mt-4 grid w-full grid-cols-1 gap-3 sm:grid-cols-2">
          <button
            type="button"
            onClick={() => setSelectedMode('SURVIVAL')}
            data-testid="mode_survival_card"
            className={`flex flex-col items-start rounded-2xl border p-4 text-left transition ${
              selectedMode === 'SURVIVAL'
                ? 'border-2 border-cyan-400 bg-[#111A36]'
                : 'border-[#24325C] bg-[#0B1126]/85 hover:border-cyan-400/50'
            }`}
          >
            <div className="flex items-center gap-2 text-cyan-400">
              <Shield className="h-5 w-5" />
              <span className="text-base font-bold">SURVIVAL</span>
            </div>
            <p className="mt-1.5 text-sm text-slate-400">
              Mine ores, manage health & hunger, craft gear & defeat bosses.
            </p>
            {selectedMode === 'SURVIVAL' && (
              <span className="mt-2 text-xs font-bold text-emerald-400">SELECTED</span>
            )}
          </button>

          <button
            type="button"
            onClick={() => setSelectedMode('CREATIVE')}
            data-testid="mode_creative_card"
            className={`flex flex-col items-start rounded-2xl border p-4 text-left transition ${
              selectedMode === 'CREATIVE'
                ? 'border-2 border-violet-400 bg-[#111A36]'
                : 'border-[#24325C] bg-[#0B1126]/85 hover:border-violet-400/50'
            }`}
          >
            <div className="flex items-center gap-2 text-violet-400">
              <Hammer className="h-5 w-5" />
              <span className="text-base font-bold">CREATIVE</span>
            </div>
            <p className="mt-1.5 text-sm text-slate-400">
              Unlimited blocks, flight & all {catalog.planets.length} infinite worlds unlocked.
            </p>
            {selectedMode === 'CREATIVE' && (
              <span className="mt-2 text-xs font-bold text-emerald-400">SELECTED</span>
            )}
          </button>
        </div>

        {/* Primary Launch CTA */}
        <button
          type="button"
          onClick={() => onPlay(selectedMode)}
          data-testid="play_button"
          className={`mt-5 flex h-14 w-full items-center justify-center gap-2 rounded-2xl font-extrabold tracking-wide shadow-lg transition ${
            selectedMode === 'SURVIVAL'
              ? 'bg-cyan-400 text-[#050816] hover:bg-cyan-300'
              : 'bg-violet-500 text-white hover:bg-violet-400'
          }`}
        >
          <Play className="h-6 w-6 fill-current" />
          LAUNCH 3D WORLD ({selectedMode})
        </button>

        <button
          type="button"
          onClick={() => setShowWorldMap(true)}
          data-testid="solar_map_preview_button"
          className="mt-3 flex h-12 w-full items-center justify-center gap-2 rounded-2xl border border-[#24325C] bg-[#111A36]/75 font-semibold text-slate-100 transition hover:border-cyan-400"
        >
          <Globe className="h-5 w-5 text-cyan-400" />
          VIEW INFINITE WORLDS & DIMENSIONS ({catalog.planets.length})
        </button>

        <p className="mt-4 text-center text-xs text-slate-400">
          Desktop: Click viewport for Mouse Look • WASD Move • Left-Click Mine/Attack • Right-Click/E Place/Use • 1-9 Hotbar • Tab Bag
        </p>
      </div>

      {/* Solar System Preview Modal */}
      {showWorldMap && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4 backdrop-blur-sm">
          <div className="flex max-h-[88vh] w-full max-w-2xl flex-col rounded-2xl border border-[#24325C] bg-[#111A36] p-5 shadow-2xl">
            <div className="mb-3 flex items-center justify-between">
              <h2 className="text-lg font-extrabold text-cyan-400">
                SOLAR SYSTEM & DIMENSIONS
              </h2>
              <button
                type="button"
                onClick={() => setShowWorldMap(false)}
                className="flex h-10 w-10 items-center justify-center rounded-xl text-slate-400 hover:bg-white/10 hover:text-white"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <div className="cosmo-scroll flex-1 space-y-2.5 overflow-y-auto pr-1">
              {catalog.planets.map((p) => {
                const isUnlocked =
                  selectedMode === 'CREATIVE' || unlockedPlanets.includes(p.id);
                const bossDefeated = defeatedBosses.includes(p.id) || defeatedBosses.includes(p.boss.id);
                const unlockKeyName = p.unlockKeyItemId
                  ? catalog.items.find((it) => it.id === p.unlockKeyItemId)?.name
                  : undefined;
                return (
                  <div
                    key={p.id}
                    className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-[#24325C] bg-[#0B1126] p-3.5"
                  >
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center gap-2">
                        <span
                          className="h-3 w-3 rounded-full"
                          style={{ backgroundColor: p.themeHex }}
                        />
                        <span className="font-bold text-white">{p.name}</span>
                        <span className="rounded bg-white/10 px-1.5 py-0.5 text-[10px] font-bold text-slate-300">
                          {p.subtitle}
                        </span>
                        {bossDefeated && (
                          <span className="rounded bg-emerald-500/20 px-1.5 py-0.5 text-[10px] font-bold text-emerald-300">
                            BOSS CLEARED
                          </span>
                        )}
                      </div>
                      <p className="mt-1 text-xs text-slate-400">{p.description}</p>
                      <p className="mt-1 text-[11px] font-medium text-amber-300">
                        Boss: {p.boss.name} • Hazard: {p.hazardLabel}
                      </p>
                      {!isUnlocked && unlockKeyName && (
                        <p className="mt-0.5 text-[11px] font-semibold text-cyan-300">
                          Unlock: Craft {unlockKeyName}
                        </p>
                      )}
                    </div>
                    <button
                      type="button"
                      disabled={!isUnlocked}
                      onClick={() => {
                        setShowWorldMap(false);
                        onPlay(selectedMode, p.id);
                      }}
                      className={`h-10 rounded-xl px-4 text-xs font-bold transition ${
                        isUnlocked
                          ? 'bg-cyan-400 text-[#050816] hover:bg-cyan-300'
                          : 'cursor-not-allowed bg-slate-800 text-slate-500'
                      }`}
                    >
                      {isUnlocked ? 'LAUNCH' : 'LOCKED'}
                    </button>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
