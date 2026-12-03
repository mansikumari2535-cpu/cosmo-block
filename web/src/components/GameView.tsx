import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { WebGameSession } from 'cosmo-shared';
import {
  ArrowDown,
  ArrowLeft,
  ArrowRight,
  ArrowUp,
  Backpack,
  Camera,
  Flag,
  Gamepad2,
  Globe,
  Hammer,
  Moon,
  Pause,
  Pickaxe,
  Plane,
  Skull,
  Sparkles,
  Sun,
  Sunrise,
  Utensils,
  Zap,
} from 'lucide-react';
import { cosmoApi, type WorldDeltaPayload } from '../api/client';
import { WebAudioEngine } from '../audio/WebAudioEngine';
import { getSharedCatalog } from '../bridge/sharedBridge';
import { WebGLVoxelRenderer } from '../engine/WebGLVoxelRenderer';
import {
  decodeSlotsString,
  type AtmosphereState,
  type CommanderProfileApi,
  type HudSnapshot,
} from '../types/cosmo';
import { ItemIcon } from './ItemIcon';
import { GameModals, type ActiveModalType } from './Modals';
import { VitalHud } from './VitalHud';

interface GameViewProps {
  initialProfile: CommanderProfileApi;
  initialWorld: WorldDeltaPayload;
  onProfileSync: (next: CommanderProfileApi) => void;
  onExitToMenu: (latestProfile: CommanderProfileApi) => void;
  onLogout: () => void;
}

const DEFAULT_HUD: HudSnapshot = {
  health: 20,
  maxHealth: 20,
  hunger: 20,
  oxygen: 20,
  maxOxygen: 20,
  armorPoints: 0,
  isSubmerged: false,
  oxygenDraining: false,
  activeBossName: null,
  activeBossTitle: null,
  activeBossHp: 0,
  activeBossMaxHp: 0,
  bossAbilityBanner: null,
  targetBlockName: null,
  miningProgress: 0,
  nearLaunchpad: false,
  nearChest: false,
  hazardActive: false,
  dayTimeNormalized: 0.25,
  dayPhaseLabel: 'Day',
  isNight: false,
  biomeName: 'Landing Plain',
  playerX: 0,
  playerY: 40,
  playerZ: 0,
  flyMode: false,
  sprintMode: false,
  sneakMode: false,
  thirdPerson: false,
};

export const GameView: React.FC<GameViewProps> = ({
  initialProfile,
  initialWorld,
  onProfileSync,
  onExitToMenu,
  onLogout,
}) => {
  const catalog = useMemo(() => getSharedCatalog(), []);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const audioRef = useRef<WebAudioEngine | null>(null);
  const sessionRef = useRef<WebGameSession | null>(null);
  const rendererRef = useRef<WebGLVoxelRenderer | null>(null);

  const [profile, setProfile] = useState<CommanderProfileApi>(initialProfile);
  const [hud, setHud] = useState<HudSnapshot>(DEFAULT_HUD);
  const [selectedHotbar, setSelectedHotbar] = useState<number>(initialProfile.selectedHotbarIndex ?? 0);
  const [activeModal, setActiveModal] = useState<ActiveModalType>('NONE');
  const [toast, setToast] = useState<string | null>(null);
  const [pointerLocked, setPointerLocked] = useState(false);
  const [touchOverlay, setTouchOverlay] = useState<boolean>(() =>
    typeof window !== 'undefined' && ('ontouchstart' in window || navigator.maxTouchPoints > 0)
  );
  const [webglError, setWebglError] = useState<string | null>(null);
  const [warpingPlanetName, setWarpingPlanetName] = useState<string | null>(null);
  const [saveWarning, setSaveWarning] = useState<string | null>(null);

  const activeModalRef = useRef<ActiveModalType>('NONE');
  activeModalRef.current = activeModal;
  const toastTimerRef = useRef<number | null>(null);
  const latestProfileRef = useRef<CommanderProfileApi>(initialProfile);
  latestProfileRef.current = profile;

  const showToast = useCallback((msg: string) => {
    setToast(msg);
    if (toastTimerRef.current !== null) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToast(null), 2800);
  }, []);

  const flushCloudSave = useCallback(async () => {
    const session = sessionRef.current;
    if (!session) return;
    const needProfile = session.isProfileDirty();
    const needWorld = session.isWorldDirty();
    if (!needProfile && !needWorld) return;

    try {
      if (needProfile) {
        const currentProfile = JSON.parse(session.getProfileJson()) as CommanderProfileApi;
        latestProfileRef.current = currentProfile;
        await cosmoApi.saveProfile(currentProfile);
      }
      if (needWorld) {
        const planetId = session.getActivePlanetId();
        const seed = session.getWorldSeed();
        const keys = session.getWorldDeltaKeys();
        const values = session.getWorldDeltaValues();
        const deltas: Record<string, number> = {};
        for (let i = 0; i < keys.length && i < values.length; i++) {
          deltas[keys[i]] = values[i];
        }
        await cosmoApi.saveWorldDelta(planetId, seed, deltas);
      }
      session.clearDirtyFlags();
      setSaveWarning(null);
    } catch {
      // Keep dirty flags intact so the next sync retries automatically
      setSaveWarning('Cloud save pending — retrying sync');
    }
  }, []);

  // Release pointer lock whenever any modal opens
  useEffect(() => {
    if (activeModal !== 'NONE' && document.pointerLockElement) {
      document.exitPointerLock?.();
    }
    if (activeModal !== 'NONE' && sessionRef.current) {
      sessionRef.current.setMoveInput(0, 0);
      sessionRef.current.setMiningHeld(false);
      sessionRef.current.setJumpPressed(false);
      sessionRef.current.setFlyDownPressed(false);
    }
  }, [activeModal]);

  // Initialize Kotlin/JS WebGameSession + WebGL Renderer + Audio + Frame Loop
  useEffect(() => {
    const audio = new WebAudioEngine();
    audioRef.current = audio;

    const session = new WebGameSession(
      initialProfile.commanderName,
      (ev, argInt, argBool) => audio.handleKotlinEvent(ev, argInt, argBool),
      (kind, payload) => {
        if (kind === 'profileChanged') {
          const parsed = JSON.parse(payload) as CommanderProfileApi;
          latestProfileRef.current = parsed;
          setProfile(parsed);
          onProfileSync(parsed);
        } else if (kind === 'hotbarChanged') {
          setSelectedHotbar(parseInt(payload, 10) || 0);
        } else if (kind === 'toast') {
          showToast(payload);
        } else if (kind === 'modal') {
          const valid = payload as ActiveModalType;
          setActiveModal(valid);
        }
      }
    );
    sessionRef.current = session;

    const dKeys = Object.keys(initialWorld.deltas || {});
    const dVals = dKeys.map((k) => initialWorld.deltas[k]);

    session.loadState(
      initialProfile.commanderName,
      initialProfile.gameMode,
      initialProfile.activePlanetId,
      initialProfile.equippedSuitId,
      initialProfile.equippedToolId,
      initialProfile.xp,
      initialProfile.level,
      initialProfile.health,
      initialProfile.maxHealth,
      initialProfile.hunger,
      initialProfile.helmetId,
      initialProfile.chestplateId,
      initialProfile.leggingsId,
      initialProfile.bootsId,
      initialProfile.unlockedPlanetsCsv,
      initialProfile.defeatedBossesCsv,
      initialProfile.completedMissionsCsv,
      initialProfile.unlockedAchievementsCsv,
      initialProfile.slotsEncoded,
      initialProfile.chestEncoded,
      initialProfile.furnaceInEncoded,
      initialProfile.furnaceFuelEncoded,
      initialProfile.furnaceOutEncoded,
      initialProfile.musicEnabled,
      initialProfile.sfxEnabled,
      initialProfile.thirdPersonCamera,
      initialProfile.pickaxeUpgrade,
      initialProfile.weaponUpgrade,
      initialProfile.armorUpgrade,
      initialProfile.suitUpgrade,
      initialProfile.furnaceUpgrade,
      initialWorld.seed || 133742,
      dKeys,
      dVals
    );
    if (typeof initialProfile.selectedHotbarIndex === 'number') {
      session.selectHotbar(initialProfile.selectedHotbarIndex);
    }

    const canvas = canvasRef.current;
    if (!canvas) return;

    let renderer: WebGLVoxelRenderer | null = null;
    try {
      renderer = new WebGLVoxelRenderer(canvas);
      rendererRef.current = renderer;
    } catch (err) {
      setWebglError(err instanceof Error ? err.message : 'Unable to initialize WebGL 3D context.');
      return;
    }

    const onContextLost = (e: Event) => {
      e.preventDefault();
      setWebglError('3D WebGL context was interrupted by the browser. Reload or return to Menu.');
    };
    const onContextRestored = () => {
      setWebglError(null);
    };
    canvas.addEventListener('webglcontextlost', onContextLost);
    canvas.addEventListener('webglcontextrestored', onContextRestored);

    const resizeCanvas = () => {
      if (!canvas) return;
      const dpr = Math.min(window.devicePixelRatio || 1, 1.5);
      const w = Math.max(320, Math.floor(canvas.clientWidth * dpr));
      const h = Math.max(240, Math.floor(canvas.clientHeight * dpr));
      if (canvas.width !== w || canvas.height !== h) {
        canvas.width = w;
        canvas.height = h;
      }
    };
    resizeCanvas();
    const ro = new ResizeObserver(resizeCanvas);
    ro.observe(canvas);

    let rafId = 0;
    let lastMs = performance.now();
    let lastHudSyncMs = 0;

    const frame = (now: number) => {
      const dt = Math.min(0.05, Math.max(0.001, (now - lastMs) / 1000));
      lastMs = now;
      if (canvas && renderer && sessionRef.current) {
        const paused = activeModalRef.current !== 'NONE';
        const effectiveDt = paused ? 0.0001 : dt;
        const json = sessionRef.current.stepAndRenderData(effectiveDt, canvas.width, canvas.height);
        const parsed = JSON.parse(json) as { hud: HudSnapshot; atmos: AtmosphereState };
        renderer.render(
          sessionRef.current,
          parsed.atmos,
          parsed.hud.dayTimeNormalized,
          parsed.hud.miningProgress,
          canvas.width,
          canvas.height
        );
        if (now - lastHudSyncMs > 65 || parsed.hud.miningProgress > 0) {
          lastHudSyncMs = now;
          setHud(parsed.hud);
        }
      }
      rafId = requestAnimationFrame(frame);
    };
    rafId = requestAnimationFrame(frame);

    const syncInterval = window.setInterval(() => {
      void flushCloudSave();
    }, 5000);

    return () => {
      window.clearInterval(syncInterval);
      cancelAnimationFrame(rafId);
      canvas.removeEventListener('webglcontextlost', onContextLost);
      canvas.removeEventListener('webglcontextrestored', onContextRestored);
      ro.disconnect();
      void flushCloudSave();
      audio.stopAmbientMusic();
      renderer?.dispose();
      rendererRef.current = null;
      sessionRef.current = null;
    };
    // Run only once on GameView mount
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Desktop Keyboard + Pointer Lock + Wheel controls
  useEffect(() => {
    const keysDown = new Set<string>();
    let lastSpaceUpMs = 0;
    let spaceWasDown = false;

    const updateMoveVector = () => {
      const s = sessionRef.current;
      if (!s || activeModalRef.current !== 'NONE') return;
      let mx = 0;
      let my = 0;
      if (keysDown.has('KeyW') || keysDown.has('ArrowUp')) my += 1;
      if (keysDown.has('KeyS') || keysDown.has('ArrowDown')) my -= 1;
      if (keysDown.has('KeyD') || keysDown.has('ArrowRight')) mx += 1;
      if (keysDown.has('KeyA') || keysDown.has('ArrowLeft')) mx -= 1;
      s.setMoveInput(mx, my);
    };

    const onKeyDown = (e: KeyboardEvent) => {
      // Do not intercept typing in modal inputs
      const tag = (e.target as HTMLElement | null)?.tagName;
      if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;

      if (e.code === 'Escape') {
        if (activeModalRef.current !== 'NONE') {
          setActiveModal('NONE');
        } else {
          setActiveModal('PAUSE');
        }
        return;
      }

      if (e.code === 'Tab' || e.code === 'KeyI') {
        e.preventDefault();
        setActiveModal((prev) => (prev === 'INVENTORY' ? 'NONE' : 'INVENTORY'));
        return;
      }

      if (activeModalRef.current !== 'NONE') return;

      const s = sessionRef.current;
      if (!s) return;

      if (e.code >= 'Digit1' && e.code <= 'Digit9') {
        const idx = parseInt(e.code.replace('Digit', ''), 10) - 1;
        s.selectHotbar(idx);
        return;
      }

      if (!e.repeat) {
        if (e.code === 'Space') {
          const now = performance.now();
          if (!spaceWasDown && now - lastSpaceUpMs < 260) {
            s.toggleFlyMode();
          }
          spaceWasDown = true;
          s.setJumpPressed(true);
        } else if (e.code === 'ShiftLeft' || e.code === 'ShiftRight' || e.code === 'KeyC') {
          s.setFlyDownPressed(true);
        } else if (e.code === 'KeyE') {
          s.triggerSecondaryAction();
        } else if (e.code === 'KeyQ') {
          s.eatHeldItem();
        } else if (e.code === 'KeyF') {
          s.toggleFlyMode();
        } else if (e.code === 'KeyR' || e.code === 'ControlLeft') {
          s.toggleSprint();
        } else if (e.code === 'KeyV') {
          s.toggleCameraMode();
        } else if (e.code === 'KeyM') {
          setActiveModal('PLANETS');
        } else if (e.code === 'KeyU') {
          setActiveModal('UPGRADE_FORGE');
        }
      }

      keysDown.add(e.code);
      updateMoveVector();
    };

    const onKeyUp = (e: KeyboardEvent) => {
      keysDown.delete(e.code);
      const s = sessionRef.current;
      if (s) {
        if (e.code === 'Space') {
          s.setJumpPressed(false);
          lastSpaceUpMs = performance.now();
          spaceWasDown = false;
        } else if (e.code === 'ShiftLeft' || e.code === 'ShiftRight' || e.code === 'KeyC') {
          s.setFlyDownPressed(false);
        }
      }
      updateMoveVector();
    };

    const onWheel = (e: WheelEvent) => {
      if (activeModalRef.current !== 'NONE' || !sessionRef.current) return;
      const cur = sessionRef.current.getSelectedHotbarIndex();
      const next = (cur + (e.deltaY > 0 ? 1 : -1) + 9) % 9;
      sessionRef.current.selectHotbar(next);
    };

    const onPointerLockChange = () => {
      setPointerLocked(document.pointerLockElement === canvasRef.current);
    };

    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    window.addEventListener('wheel', onWheel, { passive: true });
    document.addEventListener('pointerlockchange', onPointerLockChange);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
      window.removeEventListener('wheel', onWheel);
      document.removeEventListener('pointerlockchange', onPointerLockChange);
    };
  }, []);

  // Mouse Look + Drag Look fallback + Left/Right Click mining & placing
  const dragRef = useRef<{ active: boolean; x: number; y: number; moved: boolean }>({
    active: false,
    x: 0,
    y: 0,
    moved: false,
  });

  const handleCanvasMouseDown = (e: React.MouseEvent<HTMLCanvasElement>) => {
    audioRef.current?.unlock();
    if (activeModal !== 'NONE') return;
    const s = sessionRef.current;
    if (!s) return;

    if (e.button === 2) {
      e.preventDefault();
      s.triggerSecondaryAction();
      return;
    }

    if (document.pointerLockElement === canvasRef.current) {
      if (e.button === 0) {
        s.triggerPrimaryAction();
        s.setMiningHeld(true);
      }
    } else {
      // Request desktop pointer lock; also support drag-look if browser declines pointer lock
      canvasRef.current?.requestPointerLock?.();
      dragRef.current = { active: true, x: e.clientX, y: e.clientY, moved: false };
      if (e.button === 0) {
        s.setMiningHeld(true);
      }
    }
  };

  const handleCanvasMouseMove = (e: React.MouseEvent<HTMLCanvasElement>) => {
    if (activeModal !== 'NONE') return;
    const s = sessionRef.current;
    if (!s) return;
    if (document.pointerLockElement === canvasRef.current) {
      s.addLookDelta(e.movementX * 0.85, e.movementY * 0.85);
    } else if (dragRef.current.active) {
      const dx = e.clientX - dragRef.current.x;
      const dy = e.clientY - dragRef.current.y;
      if (Math.abs(dx) > 4 || Math.abs(dy) > 4) dragRef.current.moved = true;
      dragRef.current.x = e.clientX;
      dragRef.current.y = e.clientY;
      s.addLookDelta(dx, dy);
    }
  };

  const handleCanvasMouseUp = () => {
    const s = sessionRef.current;
    if (s) {
      s.setMiningHeld(false);
      if (dragRef.current.active && !dragRef.current.moved && document.pointerLockElement !== canvasRef.current) {
        s.triggerViewportTap();
      }
    }
    dragRef.current.active = false;
  };

  // Touch look handling on canvas
  const touchLookRef = useRef<{ id: number | null; x: number; y: number; moved: boolean }>({
    id: null,
    x: 0,
    y: 0,
    moved: false,
  });

  const handleCanvasTouchStart = (e: React.TouchEvent<HTMLCanvasElement>) => {
    audioRef.current?.unlock();
    if (activeModal !== 'NONE' || touchLookRef.current.id !== null) return;
    const t = e.changedTouches[0];
    if (!t) return;
    touchLookRef.current = { id: t.identifier, x: t.clientX, y: t.clientY, moved: false };
  };

  const handleCanvasTouchMove = (e: React.TouchEvent<HTMLCanvasElement>) => {
    const s = sessionRef.current;
    if (!s || touchLookRef.current.id === null) return;
    const t = Array.from(e.changedTouches).find((item) => item.identifier === touchLookRef.current.id);
    if (!t) return;
    const dx = t.clientX - touchLookRef.current.x;
    const dy = t.clientY - touchLookRef.current.y;
    if (Math.hypot(dx, dy) > 8) touchLookRef.current.moved = true;
    touchLookRef.current.x = t.clientX;
    touchLookRef.current.y = t.clientY;
    s.addLookDelta(dx * 1.4, dy * 1.4);
  };

  const handleCanvasTouchEnd = (e: React.TouchEvent<HTMLCanvasElement>) => {
    const s = sessionRef.current;
    const ended = Array.from(e.changedTouches).find((item) => item.identifier === touchLookRef.current.id);
    if (ended) {
      if (s && !touchLookRef.current.moved) s.triggerViewportTap();
      touchLookRef.current.id = null;
    }
  };

  const handleTravelPlanet = async (planetId: string) => {
    const s = sessionRef.current;
    if (!s || warpingPlanetName) return;
    const targetName = catalog.planets.find((p) => p.id === planetId)?.name || planetId;
    setWarpingPlanetName(targetName);
    await flushCloudSave();
    try {
      const worldData = await cosmoApi.loadWorldDelta(planetId);
      const keys = Object.keys(worldData.deltas || {});
      const vals = keys.map((k) => worldData.deltas[k]);
      s.setActivePlanet(planetId);
      s.switchWorldWithDeltas(planetId, worldData.seed || 133742, keys, vals);
      rendererRef.current?.clearChunks();
      showToast(`Warped to ${targetName}!`);
    } catch {
      showToast('Failed to load target dimension.');
    } finally {
      setWarpingPlanetName(null);
    }
  };

  const handleSaveAndMenu = async () => {
    await flushCloudSave();
    onExitToMenu(latestProfileRef.current);
  };

  const handleLogoutClick = async () => {
    await flushCloudSave();
    onLogout();
  };

  const activePlanet = useMemo(
    () => catalog.planets.find((p) => p.id === profile.activePlanetId) || catalog.planets[0],
    [catalog.planets, profile.activePlanetId]
  );
  const hotbarSlots = useMemo(() => decodeSlotsString(profile.slotsEncoded, 36).slice(0, 9), [profile.slotsEncoded]);
  const itemById = useMemo(() => new Map(catalog.items.map((i) => [i.id, i])), [catalog.items]);
  const heldItem = hotbarSlots[selectedHotbar]?.itemId ? itemById.get(hotbarSlots[selectedHotbar].itemId) : null;
  const isCreative = profile.gameMode === 'CREATIVE';
  const dayPhase = activePlanet.hasDayNight ? hud.dayPhaseLabel : 'Orbital';

  const interactPrompt = useMemo(() => {
    const target = hud.targetBlockName;
    if (target === 'Crafting Table') return 'Open 3×3 Workbench [E]';
    if (target === 'Furnace') return 'Open Furnace [E]';
    if (target === 'Chest' || hud.nearChest) return 'Open Chest [E]';
    if (target === 'Rocket Pad' || hud.nearLaunchpad) return 'Open Worlds & Bosses [E]';
    if (target === 'Upgrade Forge') return 'Open Upgrade Forge [E]';
    return null;
  }, [hud.targetBlockName, hud.nearChest, hud.nearLaunchpad]);

  if (webglError) {
    return (
      <div className="flex h-screen w-full flex-col items-center justify-center bg-[#050816] p-6 text-center">
        <h2 className="text-xl font-bold text-rose-400">3D WebGL Renderer Unavailable</h2>
        <p className="mt-2 max-w-md text-sm text-slate-300">{webglError}</p>
        <button
          type="button"
          onClick={() => onExitToMenu(latestProfileRef.current)}
          className="mt-5 rounded-xl bg-cyan-400 px-5 py-2.5 text-sm font-bold text-[#050816]"
        >
          Back to Menu
        </button>
      </div>
    );
  }

  return (
    <div className="relative h-screen w-screen overflow-hidden bg-black">
      {/* 3D WebGL Viewport */}
      <canvas
        ref={canvasRef}
        onMouseDown={handleCanvasMouseDown}
        onMouseMove={handleCanvasMouseMove}
        onMouseUp={handleCanvasMouseUp}
        onContextMenu={(e) => e.preventDefault()}
        onTouchStart={handleCanvasTouchStart}
        onTouchMove={handleCanvasTouchMove}
        onTouchEnd={handleCanvasTouchEnd}
        className="block h-full w-full cursor-crosshair touch-none"
      />

      {/* Crosshair + Target Block Tooltip */}
      <div className="pointer-events-none fixed inset-0 z-20 flex items-center justify-center">
        <div className="flex flex-col items-center">
          {hud.targetBlockName && (
            <span className="mb-1 rounded bg-[#050816]/75 px-2 py-0.5 text-[11px] font-semibold text-white">
              {hud.targetBlockName}
            </span>
          )}
          <div className="relative h-4 w-4">
            <span className="absolute top-0 left-1/2 h-4 w-0.5 -translate-x-1/2 bg-white/90" />
            <span className="absolute top-1/2 left-0 h-0.5 w-4 -translate-y-1/2 bg-white/90" />
          </div>
          {hud.miningProgress > 0.02 && (
            <div className="mt-1.5 h-1.5 w-16 overflow-hidden rounded-full bg-[#050816]/80">
              <div
                className="h-full bg-emerald-400 transition-all duration-75"
                style={{ width: `${Math.min(100, Math.round(hud.miningProgress * 100))}%` }}
              />
            </div>
          )}
        </div>
      </div>

      {/* Top HUD Bar */}
      <div className="pointer-events-none fixed top-2.5 right-3 left-3 z-30 flex items-start justify-between gap-2">
        {/* Top-Left: Planet / Biome / Time / Coords */}
        <div className="pointer-events-auto flex flex-col gap-1.5">
          <div className="rounded-xl border border-[#24325C] bg-[#0B1126]/80 px-3 py-2 backdrop-blur-sm">
            <div className="flex items-center gap-2">
              {hud.isNight ? (
                <Moon className="h-3.5 w-3.5 text-violet-300" />
              ) : dayPhase === 'Dawn' || dayPhase === 'Dusk' ? (
                <Sunrise className="h-3.5 w-3.5 text-amber-300" />
              ) : (
                <Sun className="h-3.5 w-3.5 text-amber-400" />
              )}
              <span className="text-xs font-extrabold tracking-wide" style={{ color: activePlanet.themeHex }}>
                {activePlanet.name.toUpperCase()}
              </span>
              <span className="rounded bg-white/10 px-1.5 py-0.5 text-[10px] font-bold text-cyan-300">
                {dayPhase}
              </span>
            </div>
            <p className="mt-0.5 text-[10px] text-slate-300">
              {hud.biomeName} • XYZ {Math.floor(hud.playerX)}, {Math.floor(hud.playerY)}, {Math.floor(hud.playerZ)}
            </p>
            {hud.hazardActive && (
              <p className="mt-0.5 text-[10px] font-bold text-rose-400">
                ⚠ HAZARD: {activePlanet.hazardLabel}
              </p>
            )}
          </div>

          {saveWarning && (
            <div className="rounded-lg border border-amber-400/50 bg-[#050816]/85 px-2.5 py-1 text-[10px] font-semibold text-amber-300">
              {saveWarning}
            </div>
          )}

          {!pointerLocked && activeModal === 'NONE' && (
            <div className="hidden rounded-lg border border-cyan-400/40 bg-[#050816]/85 px-2.5 py-1 text-[10px] font-semibold text-cyan-300 sm:block">
              Click 3D world for Mouse Look • WASD Move • LMB Mine • RMB/E Place • Esc Pause
            </div>
          )}
        </div>

        {/* Top-Center: Active Boss Bar */}
        {hud.activeBossName && hud.activeBossMaxHp > 0 && (
          <div className="flex min-w-[210px] max-w-sm flex-col items-center rounded-xl border border-rose-500/60 bg-[#050816]/88 px-3 py-1.5 backdrop-blur-sm">
            <div className="flex items-center gap-1.5 text-xs font-extrabold text-rose-300">
              <Skull className="h-3.5 w-3.5 text-rose-400" />
              <span>{hud.activeBossName}</span>
            </div>
            <div className="mt-1 h-2 w-full overflow-hidden rounded-full bg-slate-800">
              <div
                className="h-full bg-gradient-to-r from-rose-600 to-fuchsia-500 transition-all duration-150"
                style={{ width: `${Math.min(100, Math.max(0, (hud.activeBossHp / hud.activeBossMaxHp) * 100))}%` }}
              />
            </div>
            <span className="mt-0.5 text-[10px] text-slate-300">
              {hud.activeBossHp} / {hud.activeBossMaxHp} HP
              {hud.bossAbilityBanner ? ` • ${hud.bossAbilityBanner}` : ''}
            </span>
          </div>
        )}

        {/* Top-Right: Vitals + Quick System Buttons */}
        <div className="pointer-events-auto flex flex-col items-end gap-1.5">
          <VitalHud hud={hud} isCreative={isCreative} />
          <div className="flex flex-wrap justify-end gap-1.5">
            <button
              type="button"
              onClick={() => sessionRef.current?.toggleCameraMode()}
              title="Toggle 1st/3rd Person Camera (V)"
              className="flex h-9 w-9 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126]/85 text-slate-200 hover:border-cyan-400"
            >
              <Camera className="h-4 w-4 text-cyan-400" />
            </button>
            <button
              type="button"
              onClick={() => sessionRef.current?.toggleFlyMode()}
              title="Toggle Flight (F)"
              className={`flex h-9 w-9 items-center justify-center rounded-xl border bg-[#0B1126]/85 ${
                hud.flyMode ? 'border-cyan-400 text-cyan-300' : 'border-[#24325C] text-slate-400'
              }`}
            >
              <Plane className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setTouchOverlay((v) => !v)}
              title="Toggle On-Screen Gamepad"
              className={`flex h-9 w-9 items-center justify-center rounded-xl border bg-[#0B1126]/85 ${
                touchOverlay ? 'border-violet-400 text-violet-300' : 'border-[#24325C] text-slate-400'
              }`}
            >
              <Gamepad2 className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setActiveModal('MISSIONS')}
              title="Missions & Trophies"
              className="flex h-9 w-9 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126]/85 text-emerald-400 hover:border-emerald-400"
            >
              <Flag className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setActiveModal('PAUSE')}
              title="Pause (Esc)"
              className="flex h-9 w-9 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126]/85 text-white hover:border-cyan-400"
            >
              <Pause className="h-4 w-4" />
            </button>
          </div>
        </div>
      </div>

      {/* Toast & Interact Prompts */}
      <div className="pointer-events-none fixed bottom-24 left-1/2 z-30 flex -translate-x-1/2 flex-col items-center gap-2">
        {toast && (
          <div className="rounded-xl border border-cyan-400/70 bg-[#050816]/90 px-4 py-2 text-xs font-bold text-cyan-300 shadow-lg">
            {toast}
          </div>
        )}
        {interactPrompt && (
          <button
            type="button"
            onClick={() => sessionRef.current?.triggerSecondaryAction()}
            className="pointer-events-auto rounded-xl border border-amber-400/70 bg-[#0B1126]/90 px-3.5 py-1.5 text-xs font-extrabold text-amber-300 shadow hover:bg-amber-400/15"
          >
            {interactPrompt}
          </button>
        )}
      </div>

      {/* Optional On-Screen Touch / Pointer Controls */}
      {touchOverlay && activeModal === 'NONE' && (
        <>
          {/* Left D-Pad */}
          <div className="fixed bottom-28 left-3 z-30 grid grid-cols-3 gap-1.5 sm:bottom-20 sm:left-4">
            <div />
            <button
              type="button"
              aria-label="Move Forward"
              onPointerDown={() => sessionRef.current?.setMoveInput(0, 1)}
              onPointerUp={() => sessionRef.current?.setMoveInput(0, 0)}
              onPointerLeave={() => sessionRef.current?.setMoveInput(0, 0)}
              className="flex h-12 w-12 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126]/75 text-white active:bg-cyan-500/30"
            >
              <ArrowUp className="h-5 w-5" />
            </button>
            <div />
            <button
              type="button"
              aria-label="Strafe Left"
              onPointerDown={() => sessionRef.current?.setMoveInput(-1, 0)}
              onPointerUp={() => sessionRef.current?.setMoveInput(0, 0)}
              onPointerLeave={() => sessionRef.current?.setMoveInput(0, 0)}
              className="flex h-12 w-12 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126]/75 text-white active:bg-cyan-500/30"
            >
              <ArrowLeft className="h-5 w-5" />
            </button>
            <button
              type="button"
              aria-label="Move Backward"
              onPointerDown={() => sessionRef.current?.setMoveInput(0, -1)}
              onPointerUp={() => sessionRef.current?.setMoveInput(0, 0)}
              onPointerLeave={() => sessionRef.current?.setMoveInput(0, 0)}
              className="flex h-12 w-12 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126]/75 text-white active:bg-cyan-500/30"
            >
              <ArrowDown className="h-5 w-5" />
            </button>
            <button
              type="button"
              aria-label="Strafe Right"
              onPointerDown={() => sessionRef.current?.setMoveInput(1, 0)}
              onPointerUp={() => sessionRef.current?.setMoveInput(0, 0)}
              onPointerLeave={() => sessionRef.current?.setMoveInput(0, 0)}
              className="flex h-12 w-12 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126]/75 text-white active:bg-cyan-500/30"
            >
              <ArrowRight className="h-5 w-5" />
            </button>
          </div>

          {/* Right Action Cluster */}
          <div className="fixed right-3 bottom-28 z-30 flex items-end gap-2 sm:right-4 sm:bottom-20">
            <button
              type="button"
              onPointerDown={() => {
                sessionRef.current?.triggerPrimaryAction();
                sessionRef.current?.setMiningHeld(true);
              }}
              onPointerUp={() => sessionRef.current?.setMiningHeld(false)}
              onPointerLeave={() => sessionRef.current?.setMiningHeld(false)}
              className="flex h-14 w-14 flex-col items-center justify-center rounded-2xl border border-rose-400/60 bg-rose-950/70 text-[10px] font-bold text-rose-200 active:bg-rose-500/40"
            >
              <Pickaxe className="h-5 w-5" />
              MINE
            </button>
            <button
              type="button"
              onClick={() => sessionRef.current?.triggerSecondaryAction()}
              className="flex h-14 w-14 flex-col items-center justify-center rounded-2xl border border-cyan-400/60 bg-cyan-950/70 text-[10px] font-bold text-cyan-200 active:bg-cyan-500/40"
            >
              <Hammer className="h-5 w-5" />
              USE
            </button>
            <button
              type="button"
              onPointerDown={() => sessionRef.current?.setJumpPressed(true)}
              onPointerUp={() => sessionRef.current?.setJumpPressed(false)}
              onPointerLeave={() => sessionRef.current?.setJumpPressed(false)}
              className="flex h-16 w-14 flex-col items-center justify-center rounded-2xl border border-emerald-400/60 bg-emerald-950/70 text-[10px] font-bold text-emerald-200 active:bg-emerald-500/40"
            >
              <ArrowUp className="h-5 w-5" />
              JUMP
            </button>
          </div>
        </>
      )}

      {/* Bottom Hotbar & Quick Dock */}
      <div className="fixed right-2 bottom-2.5 left-2 z-30 flex items-center justify-center gap-1.5">
        <div className="flex flex-wrap items-center justify-center gap-1 rounded-2xl border border-[#24325C] bg-[#0B1126]/90 p-1.5 shadow-xl backdrop-blur-md">
          {hotbarSlots.map((slot, idx) => {
            const active = selectedHotbar === idx;
            return (
              <button
                key={idx}
                type="button"
                onClick={() => sessionRef.current?.selectHotbar(idx)}
                title={slot.itemId ? itemById.get(slot.itemId)?.name || slot.itemId : `Slot ${idx + 1}`}
                className={`relative flex h-11 w-11 items-center justify-center rounded-xl border transition ${
                  active
                    ? 'scale-105 border-2 border-cyan-400 bg-cyan-500/20'
                    : 'border-[#24325C] bg-[#111A36] hover:border-slate-500'
                }`}
              >
                <span className="absolute top-0.5 left-1 text-[8px] font-bold text-slate-400">{idx + 1}</span>
                {slot.itemId && <ItemIcon itemId={slot.itemId} className="h-7 w-7" />}
                {slot.count > 1 && (
                  <span className="absolute right-0.5 bottom-0 rounded bg-black/80 px-1 text-[9px] font-bold text-white">
                    {slot.count}
                  </span>
                )}
              </button>
            );
          })}

          {heldItem?.category === 'FOOD' && (
            <button
              type="button"
              onClick={() => sessionRef.current?.eatHeldItem()}
              className="flex h-11 items-center gap-1 rounded-xl bg-amber-500/25 px-2.5 text-xs font-bold text-amber-300 hover:bg-amber-500/40"
            >
              <Utensils className="h-4 w-4" /> EAT
            </button>
          )}

          <button
            type="button"
            onClick={() => setActiveModal('INVENTORY')}
            title="Inventory & Crafting (Tab)"
            className="flex h-11 items-center gap-1 rounded-xl border border-cyan-400/50 bg-cyan-500/15 px-2.5 text-xs font-bold text-cyan-300 hover:bg-cyan-500/25"
          >
            <Backpack className="h-4 w-4" />
            <span className="hidden sm:inline">BAG</span>
          </button>

          <button
            type="button"
            onClick={() => setActiveModal('CRAFTING_TABLE')}
            title="3×3 Crafting"
            className="flex h-11 items-center gap-1 rounded-xl border border-[#24325C] bg-[#111A36] px-2.5 text-xs font-bold text-slate-200 hover:border-cyan-400"
          >
            <Hammer className="h-4 w-4 text-amber-300" />
            <span className="hidden md:inline">CRAFT</span>
          </button>

          <button
            type="button"
            onClick={() => setActiveModal('UPGRADE_FORGE')}
            title="Upgrade Forge & Redstone (U)"
            className="flex h-11 items-center gap-1 rounded-xl border border-[#24325C] bg-[#111A36] px-2.5 text-xs font-bold text-amber-300 hover:border-amber-400"
          >
            <Zap className="h-4 w-4" />
            <span className="hidden md:inline">FORGE</span>
          </button>

          <button
            type="button"
            onClick={() => setActiveModal('PLANETS')}
            title="Worlds, Bosses & Verity Warden (M)"
            className="flex h-11 items-center gap-1 rounded-xl border border-[#24325C] bg-[#111A36] px-2.5 text-xs font-bold text-violet-300 hover:border-violet-400"
          >
            <Globe className="h-4 w-4" />
            <span className="hidden md:inline">WORLDS</span>
          </button>

          <button
            type="button"
            onClick={() => setActiveModal('ENDER_POKEDEX')}
            title="Ender Poké-Team (1,025)"
            className="flex h-11 items-center gap-1 rounded-xl border border-violet-500/40 bg-violet-500/15 px-2.5 text-xs font-bold text-violet-200 hover:bg-violet-500/30"
          >
            <Sparkles className="h-4 w-4" />
            <span className="hidden lg:inline">POKÉ-TEAM</span>
          </button>
        </div>
      </div>

      {/* Interactive Modals */}
      {sessionRef.current && (
        <GameModals
          modal={activeModal}
          profile={profile}
          session={sessionRef.current}
          onClose={() => setActiveModal('NONE')}
          onOpenModal={(next) => setActiveModal(next)}
          onTravelPlanet={(planetId) => void handleTravelPlanet(planetId)}
          onSaveAndMenu={() => void handleSaveAndMenu()}
          onLogout={() => void handleLogoutClick()}
        />
      )}

      {/* World Warp Loading Overlay */}
      {warpingPlanetName && (
        <div className="fixed inset-0 z-50 flex flex-col items-center justify-center bg-[#050816]/88 backdrop-blur-sm">
          <div className="h-10 w-10 animate-spin rounded-full border-4 border-cyan-400 border-t-transparent" />
          <p className="mt-4 text-sm font-extrabold tracking-widest text-cyan-300">
            WARPING TO {warpingPlanetName.toUpperCase()}...
          </p>
          <p className="mt-1 text-xs text-slate-400">
            Loading independent planetary terrain, chunks & entities
          </p>
        </div>
      )}
    </div>
  );
};
