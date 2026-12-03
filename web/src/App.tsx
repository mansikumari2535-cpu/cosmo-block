import React, { useCallback, useEffect, useState } from 'react';
import { cosmoApi, type AuthPayload, type WorldDeltaPayload } from './api/client';
import { AuthScreen } from './components/AuthScreen';
import { GameView } from './components/GameView';
import { MainMenu } from './components/MainMenu';
import type { CommanderProfileApi } from './types/cosmo';

type AppScreen = 'LOADING' | 'AUTH' | 'MENU' | 'GAME';

export const App: React.FC = () => {
  const [screen, setScreen] = useState<AppScreen>('LOADING');
  const [profile, setProfile] = useState<CommanderProfileApi | null>(null);
  const [activeWorld, setActiveWorld] = useState<WorldDeltaPayload | null>(null);
  const [launching, setLaunching] = useState(false);

  useEffect(() => {
    let alive = true;
    cosmoApi
      .me()
      .then((payload) => {
        if (!alive) return;
        if (payload?.profile) {
          setProfile(payload.profile);
          setScreen('MENU');
        } else {
          setScreen('AUTH');
        }
      })
      .catch(() => {
        if (alive) setScreen('AUTH');
      });
    return () => {
      alive = false;
    };
  }, []);

  const handleAuthenticated = useCallback((payload: AuthPayload) => {
    setProfile(payload.profile);
    setScreen('MENU');
  }, []);

  const handleToggleMusic = useCallback(async () => {
    if (!profile) return;
    const next = { ...profile, musicEnabled: !profile.musicEnabled };
    setProfile(next);
    await cosmoApi.saveProfile(next).catch(() => {});
  }, [profile]);

  const handleToggleSfx = useCallback(async () => {
    if (!profile) return;
    const next = { ...profile, sfxEnabled: !profile.sfxEnabled };
    setProfile(next);
    await cosmoApi.saveProfile(next).catch(() => {});
  }, [profile]);

  const handleLogout = useCallback(async () => {
    await cosmoApi.logout();
    setProfile(null);
    setActiveWorld(null);
    setScreen('AUTH');
  }, []);

  const handlePlay = useCallback(
    async (mode: 'SURVIVAL' | 'CREATIVE', overridePlanetId?: string) => {
      if (!profile || launching) return;
      setLaunching(true);
      try {
        const targetPlanet = overridePlanetId || profile.activePlanetId || 'earth';
        let fallbackSeed = 1337;
        for (let i = 0; i < targetPlanet.length; i++) {
          fallbackSeed = ((fallbackSeed * 31 + targetPlanet.charCodeAt(i)) & 0x7fffffff) >>> 0;
        }
        const unlockedCsv =
          mode === 'CREATIVE'
            ? 'earth,moon,mercury,venus,mars,jupiter,saturn,uranus,neptune,nether,end,sun'
            : profile.unlockedPlanetsCsv || 'earth';
        const updated: CommanderProfileApi = {
          ...profile,
          gameMode: mode,
          activePlanetId: targetPlanet,
          unlockedPlanetsCsv: unlockedCsv,
        };
        setProfile(updated);
        await cosmoApi.saveProfile(updated).catch(() => {});
        const worldPayload = await cosmoApi
          .loadWorldDelta(targetPlanet)
          .catch((): WorldDeltaPayload => ({ planetId: targetPlanet, seed: fallbackSeed + 1337, deltas: {} }));
        setActiveWorld(worldPayload);
        setScreen('GAME');
      } finally {
        setLaunching(false);
      }
    },
    [profile, launching]
  );

  if (screen === 'LOADING' || launching) {
    return (
      <div className="flex h-screen w-screen flex-col items-center justify-center bg-[#050816] text-slate-200">
        <div className="h-10 w-10 animate-spin rounded-full border-4 border-cyan-400 border-t-transparent" />
        <p className="mt-4 text-sm font-bold tracking-widest text-cyan-400">
          {launching ? 'GENERATING 3D PLANETARY CHUNKS...' : 'INITIALIZING COSMO BLOCK...'}
        </p>
      </div>
    );
  }

  if (screen === 'AUTH' || !profile) {
    return <AuthScreen onAuthenticated={handleAuthenticated} />;
  }

  if (screen === 'GAME' && activeWorld) {
    return (
      <GameView
        initialProfile={profile}
        initialWorld={activeWorld}
        onProfileSync={(next) => setProfile(next)}
        onExitToMenu={(latest) => {
          setProfile(latest);
          setActiveWorld(null);
          setScreen('MENU');
        }}
        onLogout={() => void handleLogout()}
      />
    );
  }

  return (
    <MainMenu
      profile={profile}
      onPlay={(mode, planetId) => void handlePlay(mode, planetId)}
      onToggleMusic={() => void handleToggleMusic()}
      onToggleSfx={() => void handleToggleSfx()}
      onLogout={() => void handleLogout()}
    />
  );
};
