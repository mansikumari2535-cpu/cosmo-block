import React, { useCallback, useEffect, useState } from 'react';
import { cosmoApi, type AuthPayload, type WorldDeltaPayload } from './api/client';
import { AuthScreen } from './components/AuthScreen';
import { GameView } from './components/GameView';
import { MainMenu } from './components/MainMenu';
import { exitLandscapeGameplay, requestLandscapeGameplay } from './utils/orientation';
import type { CommanderProfileApi, GraphicsQuality, SavedWorldMeta } from './types/cosmo';

type AppScreen = 'LOADING' | 'AUTH' | 'MENU' | 'GAME';

function resolveOptionalSeed(raw: string | undefined, salt: number): number {
  const trimmed = (raw || '').trim();
  if (!trimmed) {
    return (Math.abs(salt) % 8999999) + 100000;
  }
  if (/^-?\d+$/.test(trimmed)) {
    return Math.max(1, Math.abs(parseInt(trimmed, 10) || 133742));
  }
  let h = 2166136261;
  for (let i = 0; i < trimmed.length; i++) {
    h ^= trimmed.charCodeAt(i);
    h = Math.imul(h, 16777619) >>> 0;
  }
  return Math.max(1, h % 99999999);
}

function planetSeedForWorld(baseSeed: number, planetId: string): number {
  if (planetId === 'earth') return Math.max(1, Math.trunc(baseSeed));
  let h = (Math.trunc(baseSeed) ^ 0x9e3779b9) >>> 0;
  for (let i = 0; i < planetId.length; i++) {
    h = (Math.imul(h, 31) + planetId.charCodeAt(i)) & 0x7fffffff;
  }
  return ((h + 1337) & 0x7fffffff) || 133742;
}

function defaultWorldList(p: CommanderProfileApi): SavedWorldMeta[] {
  const now = Date.now();
  return [
    {
      worldId: 'default',
      name: 'Cosmo Earth',
      seed: 133742,
      gameMode: p.gameMode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL',
      activePlanetId: p.activePlanetId || 'earth',
      createdAtMs: now,
      lastPlayedAtMs: now,
    },
  ];
}

export const App: React.FC = () => {
  const [screen, setScreen] = useState<AppScreen>('LOADING');
  const [profile, setProfile] = useState<CommanderProfileApi | null>(null);
  const [savedWorlds, setSavedWorlds] = useState<SavedWorldMeta[]>([]);
  const [selectedWorldId, setSelectedWorldId] = useState<string>('default');
  const [activeWorld, setActiveWorld] = useState<WorldDeltaPayload | null>(null);
  const [launching, setLaunching] = useState(false);

  const loadWorldsForProfile = useCallback(async (loadedProfile: CommanderProfileApi) => {
    try {
      const worlds = await cosmoApi.listWorlds();
      const list = worlds.length > 0 ? worlds : defaultWorldList(loadedProfile);
      setSavedWorlds(list);
      setSelectedWorldId((prev) => (list.some((w) => w.worldId === prev) ? prev : list[0].worldId));
    } catch {
      const list = defaultWorldList(loadedProfile);
      setSavedWorlds(list);
      setSelectedWorldId(list[0].worldId);
    }
  }, []);

  useEffect(() => {
    let alive = true;
    cosmoApi
      .me()
      .then(async (payload) => {
        if (!alive) return;
        if (payload?.profile) {
          setProfile(payload.profile);
          await loadWorldsForProfile(payload.profile);
          if (alive) setScreen('MENU');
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
  }, [loadWorldsForProfile]);

  const handleAuthenticated = useCallback(
    async (payload: AuthPayload) => {
      setProfile(payload.profile);
      await loadWorldsForProfile(payload.profile);
      setScreen('MENU');
    },
    [loadWorldsForProfile]
  );

  const handleSelectCharacter = useCallback(
    async (characterId: string) => {
      if (!profile) return;
      const unlocked = new Set(
        (profile.unlockedCharactersCsv || 'alex_nova,luna_star,orion,blaze')
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean)
      );
      unlocked.add(characterId);
      const next: CommanderProfileApi = {
        ...profile,
        selectedCharacterId: characterId,
        unlockedCharactersCsv: Array.from(unlocked).join(','),
      };
      setProfile(next);
      await cosmoApi.saveProfile(next).catch(() => {});
    },
    [profile]
  );

  const handleSaveCustomCharacter = useCallback(
    async (encoded: string, selectNow: boolean) => {
      if (!profile) return;
      const next: CommanderProfileApi = {
        ...profile,
        customCharacterEncoded: encoded,
        selectedCharacterId: selectNow ? 'custom_player' : profile.selectedCharacterId || 'alex_nova',
      };
      setProfile(next);
      await cosmoApi.saveProfile(next).catch(() => {});
    },
    [profile]
  );

  const handleSaveSettings = useCallback(
    async (settings: {
      graphicsQuality: GraphicsQuality;
      musicVolume: number;
      sfxVolume: number;
      lookSensitivity: number;
      touchControlsEnabled: boolean;
      thirdPersonCamera: boolean;
    }) => {
      if (!profile) return;
      const next: CommanderProfileApi = {
        ...profile,
        graphicsQuality: settings.graphicsQuality,
        musicVolume: settings.musicVolume,
        sfxVolume: settings.sfxVolume,
        musicEnabled: settings.musicVolume > 0.01,
        sfxEnabled: settings.sfxVolume > 0.01,
        lookSensitivity: settings.lookSensitivity,
        touchControlsEnabled: settings.touchControlsEnabled,
        thirdPersonCamera: settings.thirdPersonCamera,
      };
      setProfile(next);
      await cosmoApi.saveProfile(next).catch(() => {});
    },
    [profile]
  );

  const handleLogout = useCallback(async () => {
    exitLandscapeGameplay();
    await cosmoApi.logout();
    setProfile(null);
    setSavedWorlds([]);
    setActiveWorld(null);
    setScreen('AUTH');
  }, []);

  const handleSelectWorld = useCallback(
    (worldId: string) => {
      setSelectedWorldId(worldId);
      const found = savedWorlds.find((w) => w.worldId === worldId);
      if (found && profile) {
        const mode = found.gameMode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL';
        setProfile({
          ...profile,
          gameMode: mode,
          activePlanetId: found.activePlanetId || 'earth',
        });
      }
    },
    [savedWorlds, profile]
  );

  const handlePlayWorld = useCallback(
    async (worldId: string, mode: 'SURVIVAL' | 'CREATIVE', overridePlanetId?: string) => {
      if (!profile || launching) return;
      // Trigger fullscreen & landscape orientation lock synchronously inside the Play click gesture
      void requestLandscapeGameplay();
      setLaunching(true);
      try {
        const targetMeta = savedWorlds.find((w) => w.worldId === worldId);
        const targetPlanet = overridePlanetId || targetMeta?.activePlanetId || profile.activePlanetId || 'earth';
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
        setSelectedWorldId(worldId);
        await cosmoApi.saveProfile(updated).catch(() => {});
        await cosmoApi.updateWorld(worldId, { gameMode: mode, activePlanetId: targetPlanet }).catch(() => {});

        const fallbackSeed = planetSeedForWorld(targetMeta?.seed || 133742, targetPlanet);
        const worldPayload = await cosmoApi
          .loadWorldDelta(targetPlanet, worldId)
          .catch((): WorldDeltaPayload => ({ worldId, planetId: targetPlanet, seed: fallbackSeed, deltas: {} }));
        setActiveWorld({ ...worldPayload, worldId });
        setScreen('GAME');
      } finally {
        setLaunching(false);
      }
    },
    [profile, launching, savedWorlds]
  );

  const handleCreateWorld = useCallback(
    async (input: {
      name: string;
      mode: 'SURVIVAL' | 'CREATIVE';
      optionalSeed?: string;
      planetId: string;
      launchImmediately: boolean;
    }) => {
      if (!profile || launching) return;
      if (input.launchImmediately) {
        // Trigger fullscreen & landscape orientation lock synchronously inside Create & Play click gesture
        void requestLandscapeGameplay();
      }
      const planetId = input.planetId || 'earth';
      const localFallbackSeed = resolveOptionalSeed(input.optionalSeed, Date.now() ^ savedWorlds.length);
      let created: SavedWorldMeta;
      try {
        created = await cosmoApi.createWorld({
          name: input.name,
          seed: input.optionalSeed,
          gameMode: input.mode,
          planetId,
        });
      } catch {
        const now = Date.now();
        created = {
          worldId: `w_${now.toString(36)}`,
          name: input.name.trim() || `Cosmo World ${savedWorlds.length + 1}`,
          seed: localFallbackSeed,
          gameMode: input.mode,
          activePlanetId: planetId,
          createdAtMs: now,
          lastPlayedAtMs: now,
        };
      }
      const nextWorlds = [created, ...savedWorlds];
      setSavedWorlds(nextWorlds);
      setSelectedWorldId(created.worldId);

      if (input.launchImmediately) {
        setLaunching(true);
        try {
          const unlockedCsv =
            input.mode === 'CREATIVE'
              ? 'earth,moon,mercury,venus,mars,jupiter,saturn,uranus,neptune,nether,end,sun'
              : profile.unlockedPlanetsCsv || 'earth';
          const updated: CommanderProfileApi = {
            ...profile,
            gameMode: input.mode,
            activePlanetId: created.activePlanetId,
            unlockedPlanetsCsv: unlockedCsv,
          };
          setProfile(updated);
          await cosmoApi.saveProfile(updated).catch(() => {});
          setActiveWorld({
            worldId: created.worldId,
            planetId: created.activePlanetId,
            seed: planetSeedForWorld(created.seed, created.activePlanetId),
            deltas: {},
          });
          setScreen('GAME');
        } finally {
          setLaunching(false);
        }
      }
    },
    [profile, launching, savedWorlds]
  );

  const handleDeleteWorld = useCallback(
    async (worldId: string) => {
      if (savedWorlds.length <= 1) return;
      await cosmoApi.deleteWorld(worldId).catch(() => {});
      const remaining = savedWorlds.filter((w) => w.worldId !== worldId);
      setSavedWorlds(remaining);
      if (selectedWorldId === worldId && remaining[0]) {
        handleSelectWorld(remaining[0].worldId);
      }
    },
    [savedWorlds, selectedWorldId, handleSelectWorld]
  );

  if (screen === 'LOADING' || launching) {
    return (
      <div className="flex h-[100dvh] w-screen flex-col items-center justify-center bg-[#232C37] text-slate-200">
        <div className="h-10 w-10 animate-spin rounded-full border-4 border-[#6DA4D9] border-t-transparent" />
        <p className="mt-4 text-sm font-semibold tracking-wider text-slate-100">
          {launching ? 'Loading World...' : 'Initializing Cosmo Block...'}
        </p>
      </div>
    );
  }

  if (screen === 'AUTH' || !profile) {
    return <AuthScreen onAuthenticated={(payload) => void handleAuthenticated(payload)} />;
  }

  if (screen === 'GAME' && activeWorld) {
    return (
      <GameView
        initialProfile={profile}
        initialWorld={activeWorld}
        onProfileSync={(next) => setProfile(next)}
        onExitToMenu={(latest) => {
          exitLandscapeGameplay();
          setProfile(latest);
          setActiveWorld(null);
          void loadWorldsForProfile(latest);
          setScreen('MENU');
        }}
        onLogout={() => void handleLogout()}
      />
    );
  }

  return (
    <MainMenu
      profile={profile}
      savedWorlds={savedWorlds}
      selectedWorldId={selectedWorldId}
      onSelectWorld={handleSelectWorld}
      onPlayWorld={(wId, mode, planetId) => void handlePlayWorld(wId, mode, planetId)}
      onCreateWorld={(input) => void handleCreateWorld(input)}
      onDeleteWorld={(wId) => void handleDeleteWorld(wId)}
      onSelectCharacter={(cid) => void handleSelectCharacter(cid)}
      onSaveCustomCharacter={(encoded, selectNow) => void handleSaveCustomCharacter(encoded, selectNow)}
      onSaveSettings={(s) => void handleSaveSettings(s)}
      onLogout={() => void handleLogout()}
    />
  );
};
