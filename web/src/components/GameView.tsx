import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { WebGameSession } from 'cosmo-shared';
import {
  ArrowDown,
  ArrowUp,
  Camera,
  Crosshair,
  Flag,
  Gamepad2,
  Globe,
  Hammer,
  Heart,
  Moon,
  Pause,
  Pickaxe,
  Plane,
  RefreshCw,
  RotateCw,
  Send,
  Settings,
  Skull,
  Sparkles,
  Sun,
  Sunrise,
  Swords,
  Users,
  Utensils,
  X,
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
import { requestLandscapeGameplay, useLandscapeGuard } from '../utils/orientation';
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

interface ChatLogEntry {
  id: number;
  text: string;
  tone: 'sys' | 'chat' | 'warn';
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
  fastMode: false,
  noclipMode: false,
  interactRange: 5.5,
  entityCount: 0,
  targetBlockLight: 15,
  worldSeed: 133742,
  yawDeg: 0,
  pitchDeg: 0,
  sprintMode: false,
  sneakMode: false,
  thirdPerson: false,
  heldItemId: '',
  heldItemName: '',
  isHeldBlaster: false,
  isHeldThrowable: false,
  isHeldSpecialUsable: false,
  heldClipAmmo: 0,
  heldClipMax: 0,
  reserveAmmoCount: 0,
  isReloading: false,
  reloadProgress: 0,
  selectedCharacterId: 'alex_nova',
  characterName: 'Alex Nova',
  abilityName: 'Balanced Survival',
  hasActiveAbility: false,
  abilityCooldownRemaining: 0,
  cloakActive: false,
  scannedTargetInfo: null,
  ambientVisionBoost: 0,
  graphicsQuality: 'MEDIUM',
};

const TouchJoystick: React.FC<{
  onMove: (mx: number, my: number) => void;
}> = ({ onMove }) => {
  const padRef = useRef<HTMLDivElement | null>(null);
  const pointerIdRef = useRef<number | null>(null);
  const [knobOffset, setKnobOffset] = useState<{ x: number; y: number }>({ x: 0, y: 0 });

  const updateStick = useCallback(
    (clientX: number, clientY: number) => {
      const el = padRef.current;
      if (!el) return;
      const rect = el.getBoundingClientRect();
      const cx = rect.left + rect.width / 2;
      const cy = rect.top + rect.height / 2;
      const maxR = rect.width * 0.36;
      const rawDx = clientX - cx;
      const rawDy = clientY - cy;
      const dist = Math.hypot(rawDx, rawDy);
      const scale = dist > maxR && dist > 0.001 ? maxR / dist : 1;
      const kx = rawDx * scale;
      const ky = rawDy * scale;
      setKnobOffset({ x: kx, y: ky });
      const nx = Math.max(-1, Math.min(1, kx / maxR));
      const ny = Math.max(-1, Math.min(1, -ky / maxR)); // Up = +1 forward
      onMove(nx, ny);
    },
    [onMove]
  );

  const resetStick = useCallback(() => {
    pointerIdRef.current = null;
    setKnobOffset({ x: 0, y: 0 });
    onMove(0, 0);
  }, [onMove]);

  return (
    <div
      ref={padRef}
      role="group"
      aria-label="Movement Joystick"
      onPointerDown={(e) => {
        e.stopPropagation();
        pointerIdRef.current = e.pointerId;
        e.currentTarget.setPointerCapture(e.pointerId);
        updateStick(e.clientX, e.clientY);
      }}
      onPointerMove={(e) => {
        if (pointerIdRef.current !== e.pointerId) return;
        e.stopPropagation();
        updateStick(e.clientX, e.clientY);
      }}
      onPointerUp={(e) => {
        if (pointerIdRef.current !== e.pointerId) return;
        e.stopPropagation();
        resetStick();
      }}
      onPointerCancel={(e) => {
        if (pointerIdRef.current !== e.pointerId) return;
        resetStick();
      }}
      className="cosmo-touch-left cosmo-short-joystick fixed z-30 flex h-24 w-24 sm:h-28 sm:w-28 touch-none select-none items-center justify-center rounded-full border-2 border-white/35 bg-black/45 shadow-lg backdrop-blur-[1px]"
    >
      <div className="pointer-events-none h-12 w-12 sm:h-14 sm:w-14 rounded-full border border-white/15 bg-white/5" />
      <div
        className="pointer-events-none absolute h-9 w-9 sm:h-11 sm:w-11 rounded-full border-2 border-white/80 bg-white/30 shadow-md"
        style={{ transform: `translate(${knobOffset.x}px, ${knobOffset.y}px)` }}
      />
    </div>
  );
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
  const minimapCanvasRef = useRef<HTMLCanvasElement | null>(null);
  const audioRef = useRef<WebAudioEngine | null>(null);
  const sessionRef = useRef<WebGameSession | null>(null);
  const rendererRef = useRef<WebGLVoxelRenderer | null>(null);

  const [profile, setProfile] = useState<CommanderProfileApi>(initialProfile);
  const [hud, setHud] = useState<HudSnapshot>(DEFAULT_HUD);
  const [fps, setFps] = useState<number>(60);
  const [selectedHotbar, setSelectedHotbar] = useState<number>(initialProfile.selectedHotbarIndex ?? 0);
  const [activeModal, setActiveModal] = useState<ActiveModalType>('NONE');
  const [toast, setToast] = useState<string | null>(null);
  const [pointerLocked, setPointerLocked] = useState(false);
  const [touchOverlay, setTouchOverlay] = useState<boolean>(() => {
    if (initialProfile.touchControlsEnabled === false) return false;
    return typeof window !== 'undefined' && ('ontouchstart' in window || navigator.maxTouchPoints > 0);
  });
  const [debugEnabled, setDebugEnabled] = useState<boolean>(false);
  const [minimapEnabled, setMinimapEnabled] = useState<boolean>(true);
  const [chatLogEnabled, setChatLogEnabled] = useState<boolean>(true);
  const [chatOpen, setChatOpen] = useState<boolean>(false);
  const [chatInput, setChatInput] = useState<string>('');
  const [chatLog, setChatLog] = useState<ChatLogEntry[]>([
    { id: 1, text: '[Cosmo] Ready! Type /help for commands.', tone: 'sys' },
  ]);
  const chatIdRef = useRef<number>(2);
  const [webglError, setWebglError] = useState<string | null>(null);
  const [warpingPlanetName, setWarpingPlanetName] = useState<string | null>(null);
  const [saveWarning, setSaveWarning] = useState<string | null>(null);
  const { needsLandscapeRotate } = useLandscapeGuard();

  const activeModalRef = useRef<ActiveModalType>('NONE');
  activeModalRef.current = activeModal;
  const chatOpenRef = useRef<boolean>(false);
  chatOpenRef.current = chatOpen;
  const needsLandscapeRotateRef = useRef<boolean>(false);
  needsLandscapeRotateRef.current = needsLandscapeRotate;
  const hudRef = useRef<HudSnapshot>(DEFAULT_HUD);
  hudRef.current = hud;
  const toastTimerRef = useRef<number | null>(null);
  const canvasResizeFnRef = useRef<(() => void) | null>(null);
  const latestProfileRef = useRef<CommanderProfileApi>(initialProfile);
  latestProfileRef.current = profile;
  const travelPlanetFnRef = useRef<((planetId: string) => void) | null>(null);

  const appendChatLog = useCallback((text: string, tone: ChatLogEntry['tone'] = 'sys') => {
    setChatLog((prev) => [...prev.slice(-14), { id: chatIdRef.current++, text, tone }]);
  }, []);

  const showToast = useCallback(
    (msg: string) => {
      setToast(msg);
      if (toastTimerRef.current !== null) window.clearTimeout(toastTimerRef.current);
      toastTimerRef.current = window.setTimeout(() => setToast(null), 2600);
      appendChatLog(msg, 'sys');
    },
    [appendChatLog]
  );

  const activeWorldIdRef = useRef<string>(initialWorld.worldId || 'default');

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
        await cosmoApi.saveWorldDelta(planetId, seed, deltas, activeWorldIdRef.current);
      }
      session.clearDirtyFlags();
      setSaveWarning(null);
    } catch {
      setSaveWarning('Cloud save pending — retrying sync');
    }
  }, []);

  useEffect(() => {
    if ((activeModal !== 'NONE' || chatOpen) && document.pointerLockElement) {
      document.exitPointerLock?.();
    }
    if ((activeModal !== 'NONE' || chatOpen) && sessionRef.current) {
      sessionRef.current.setMoveInput(0, 0);
      sessionRef.current.setMiningHeld(false);
      sessionRef.current.setJumpPressed(false);
      sessionRef.current.setFlyDownPressed(false);
    }
  }, [activeModal, chatOpen]);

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
          const prevTouch = latestProfileRef.current.touchControlsEnabled;
          latestProfileRef.current = parsed;
          setProfile(parsed);
          if (typeof parsed.touchControlsEnabled === 'boolean' && parsed.touchControlsEnabled !== prevTouch) {
            setTouchOverlay(parsed.touchControlsEnabled);
          }
          audioRef.current?.setVolumes(
            parsed.musicVolume ?? 0.7,
            parsed.sfxVolume ?? 0.85,
            parsed.musicEnabled,
            parsed.sfxEnabled
          );
          onProfileSync(parsed);
        } else if (kind === 'hotbarChanged') {
          setSelectedHotbar(parseInt(payload, 10) || 0);
        } else if (kind === 'toast') {
          showToast(payload);
        } else if (kind === 'modal') {
          const valid = payload as ActiveModalType;
          setActiveModal(valid);
        } else if (kind === 'activateEndPortal') {
          travelPlanetFnRef.current?.(payload || 'end');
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
      dVals,
      initialProfile.selectedCharacterId || 'alex_nova',
      initialProfile.unlockedCharactersCsv || 'alex_nova,luna_star,orion,blaze',
      initialProfile.graphicsQuality || 'MEDIUM',
      initialProfile.musicVolume ?? (initialProfile.musicEnabled ? 0.7 : 0),
      initialProfile.sfxVolume ?? (initialProfile.sfxEnabled ? 0.85 : 0),
      initialProfile.lookSensitivity ?? 1.0,
      initialProfile.touchControlsEnabled ?? true,
      initialProfile.customCharacterEncoded || ''
    );
    audio.setVolumes(
      initialProfile.musicVolume ?? (initialProfile.musicEnabled ? 0.7 : 0),
      initialProfile.sfxVolume ?? (initialProfile.sfxEnabled ? 0.85 : 0),
      initialProfile.musicEnabled,
      initialProfile.sfxEnabled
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
      const cssW = canvas.clientWidth || window.innerWidth;
      const cssH = canvas.clientHeight || window.innerHeight;
      const w = Math.max(320, Math.floor(cssW * dpr));
      const h = Math.max(200, Math.floor(cssH * dpr));
      if (canvas.width !== w || canvas.height !== h) {
        canvas.width = w;
        canvas.height = h;
      }
    };
    const resizeTimers: number[] = [];
    let resizeRaf = 0;
    const scheduleCanvasResize = () => {
      resizeCanvas();
      if (resizeRaf) cancelAnimationFrame(resizeRaf);
      resizeRaf = requestAnimationFrame(resizeCanvas);
      resizeTimers.push(window.setTimeout(resizeCanvas, 120));
      resizeTimers.push(window.setTimeout(resizeCanvas, 320));
    };
    canvasResizeFnRef.current = scheduleCanvasResize;
    resizeCanvas();

    const ro = new ResizeObserver(scheduleCanvasResize);
    ro.observe(canvas);
    window.addEventListener('resize', scheduleCanvasResize);
    window.addEventListener('orientationchange', scheduleCanvasResize);
    window.visualViewport?.addEventListener('resize', scheduleCanvasResize);

    let rafId = 0;
    let lastMs = performance.now();
    let lastHudSyncMs = 0;
    let fpsFrames = 0;
    let fpsLastSample = performance.now();

    const frame = (now: number) => {
      const dt = Math.min(0.05, Math.max(0.001, (now - lastMs) / 1000));
      lastMs = now;
      fpsFrames += 1;
      if (now - fpsLastSample >= 500) {
        setFps(Math.max(1, Math.round((fpsFrames * 1000) / (now - fpsLastSample))));
        fpsFrames = 0;
        fpsLastSample = now;
      }
      if (canvas && renderer && sessionRef.current) {
        const paused = activeModalRef.current !== 'NONE' || needsLandscapeRotateRef.current;
        const effectiveDt = paused ? 0.0001 : dt;
        const json = sessionRef.current.stepAndRenderData(effectiveDt, canvas.width, canvas.height);
        const parsed = JSON.parse(json) as { hud: HudSnapshot; atmos: AtmosphereState };
        renderer.render(
          sessionRef.current,
          parsed.atmos,
          parsed.hud.dayTimeNormalized,
          parsed.hud.miningProgress,
          canvas.width,
          canvas.height,
          parsed.hud.ambientVisionBoost ?? 0,
          parsed.hud.graphicsQuality ?? latestProfileRef.current.graphicsQuality ?? 'MEDIUM'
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
      if (resizeRaf) cancelAnimationFrame(resizeRaf);
      for (const t of resizeTimers) window.clearTimeout(t);
      canvasResizeFnRef.current = null;
      canvas.removeEventListener('webglcontextlost', onContextLost);
      canvas.removeEventListener('webglcontextrestored', onContextRestored);
      ro.disconnect();
      window.removeEventListener('resize', scheduleCanvasResize);
      window.removeEventListener('orientationchange', scheduleCanvasResize);
      window.visualViewport?.removeEventListener('resize', scheduleCanvasResize);
      void flushCloudSave();
      audio.stopAmbientMusic();
      renderer?.dispose();
      rendererRef.current = null;
      sessionRef.current = null;
    };
    // Run only once on GameView mount
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Trigger clean resize and release stuck inputs whenever orientation flips
  useEffect(() => {
    if (needsLandscapeRotate) {
      sessionRef.current?.setMoveInput(0, 0);
      sessionRef.current?.setMiningHeld(false);
      sessionRef.current?.setJumpPressed(false);
      sessionRef.current?.setFlyDownPressed(false);
      touchLookRef.current.id = null;
    } else {
      canvasResizeFnRef.current?.();
    }
  }, [needsLandscapeRotate]);

  // Minimap live canvas draw
  useEffect(() => {
    if (!minimapEnabled || activeModal !== 'NONE') return;
    const interval = window.setInterval(() => {
      const mc = minimapCanvasRef.current;
      const s = sessionRef.current;
      if (!mc || !s) return;
      const ctx = mc.getContext('2d');
      if (!ctx) return;

      const gridSize = 33;
      const rgba = s.getMinimapRgba(gridSize);
      const imgData = ctx.createImageData(gridSize, gridSize);
      const data = imgData.data;
      for (let i = 0; i < data.length && i < rgba.length; i++) {
        data[i] = rgba[i] & 0xff;
      }
      ctx.putImageData(imgData, 0, 0);

      // Draw enemies
      try {
        const markers = JSON.parse(s.getMinimapMarkersJson()) as Array<{ dx: number; dz: number }>;
        const half = gridSize / 2;
        ctx.fillStyle = '#ff4b5c';
        for (const m of markers) {
          const px = Math.round(half + m.dx);
          const pz = Math.round(half + m.dz);
          if (px >= 1 && px < gridSize - 1 && pz >= 1 && pz < gridSize - 1) {
            ctx.fillRect(px, pz, 2, 2);
          }
        }
      } catch {
        // Ignore transient parse errors
      }
    }, 240);
    return () => window.clearInterval(interval);
  }, [minimapEnabled, activeModal]);

  // Desktop Keyboard + Pointer Lock + Wheel controls
  useEffect(() => {
    const keysDown = new Set<string>();
    let lastSpaceUpMs = 0;
    let spaceWasDown = false;

    const updateMoveVector = () => {
      const s = sessionRef.current;
      if (!s || activeModalRef.current !== 'NONE' || chatOpenRef.current) return;
      let mx = 0;
      let my = 0;
      if (keysDown.has('KeyW') || keysDown.has('ArrowUp')) my += 1;
      if (keysDown.has('KeyS') || keysDown.has('ArrowDown')) my -= 1;
      if (keysDown.has('KeyD') || keysDown.has('ArrowRight')) mx += 1;
      if (keysDown.has('KeyA') || keysDown.has('ArrowLeft')) mx -= 1;
      s.setMoveInput(mx, my);
    };

    const onKeyDown = (e: KeyboardEvent) => {
      const tag = (e.target as HTMLElement | null)?.tagName;
      if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') {
        if (e.code === 'Escape' && chatOpenRef.current) {
          setChatOpen(false);
        }
        return;
      }

      if (e.code === 'Escape') {
        if (chatOpenRef.current) {
          setChatOpen(false);
          return;
        }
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

      if (e.code === 'F3' || e.code === 'Backquote') {
        e.preventDefault();
        setDebugEnabled((v) => !v);
        return;
      }

      if (e.code === 'KeyT' && activeModalRef.current === 'NONE') {
        e.preventDefault();
        setChatOpen(true);
        return;
      }

      if (activeModalRef.current !== 'NONE' || chatOpenRef.current) return;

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
        } else if (e.code === 'KeyX') {
          s.triggerThrow();
        } else if (e.code === 'KeyQ') {
          s.eatHeldItem();
        } else if (e.code === 'KeyF') {
          s.toggleFlyMode();
        } else if (e.code === 'KeyG') {
          s.dropSelectedHotbar(false);
        } else if (e.code === 'KeyR') {
          if (hudRef.current.isHeldBlaster) {
            s.reloadWeapon();
          } else {
            s.toggleSprint();
          }
        } else if (e.code === 'ControlLeft') {
          s.toggleSprint();
        } else if (e.code === 'KeyV') {
          s.toggleCameraMode();
        } else if (e.code === 'KeyM') {
          setActiveModal('PLANETS');
        } else if (e.code === 'KeyU') {
          setActiveModal('UPGRADE_FORGE');
        } else if (e.code === 'KeyK') {
          s.triggerCharacterAbility();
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
    if (activeModal !== 'NONE' || chatOpen) return;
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
      canvasRef.current?.requestPointerLock?.();
      dragRef.current = { active: true, x: e.clientX, y: e.clientY, moved: false };
      if (e.button === 0) {
        s.setMiningHeld(true);
      }
    }
  };

  const handleCanvasMouseMove = (e: React.MouseEvent<HTMLCanvasElement>) => {
    if (activeModal !== 'NONE' || chatOpen) return;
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
    if (activeModal !== 'NONE' || chatOpen || touchLookRef.current.id !== null) return;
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

  const handleSendChat = (e: React.FormEvent) => {
    e.preventDefault();
    const raw = chatInput.trim();
    setChatInput('');
    setChatOpen(false);
    if (!raw) return;

    const s = sessionRef.current;
    if (raw.startsWith('/')) {
      const parts = raw.slice(1).trim().split(/\s+/);
      const cmd = (parts[0] || '').toLowerCase();
      if (cmd === 'help') {
        appendChatLog('Commands: /fly, /fast, /noclip, /range <5.5|10|16>, /time <day|night>, /clear', 'sys');
      } else if (cmd === 'fly') {
        s?.toggleFlyMode();
      } else if (cmd === 'fast') {
        s?.toggleFastMode();
      } else if (cmd === 'noclip') {
        s?.toggleNoclipMode();
      } else if (cmd === 'range') {
        s?.cycleRange();
      } else if (cmd === 'time') {
        const arg = (parts[1] || '').toLowerCase();
        if (arg === 'day') {
          s?.setTimeOfDay(0.25);
        } else if (arg === 'night') {
          s?.setTimeOfDay(0.75);
        } else {
          appendChatLog('Usage: /time day OR /time night', 'warn');
        }
      } else if (cmd === 'clear') {
        setChatLog([]);
      } else {
        appendChatLog(`Unknown command "/${cmd}". Try /help.`, 'warn');
      }
    } else {
      appendChatLog(`<${profile.commanderName}> ${raw}`, 'chat');
    }
  };

  const handleTravelPlanet = async (planetId: string) => {
    const s = sessionRef.current;
    if (!s || warpingPlanetName) return;
    const targetName = catalog.planets.find((p) => p.id === planetId)?.name || planetId;
    setWarpingPlanetName(targetName);
    await flushCloudSave();
    try {
      const worldData = await cosmoApi.loadWorldDelta(planetId, activeWorldIdRef.current);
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
  travelPlanetFnRef.current = (planetId: string) => {
    void handleTravelPlanet(planetId);
  };

  const handleSaveAndMenu = async () => {
    await flushCloudSave();
    onExitToMenu(latestProfileRef.current);
  };

  const handleLogoutClick = async () => {
    await flushCloudSave();
    onLogout();
  };

  const handleJoystickMove = useCallback((mx: number, my: number) => {
    sessionRef.current?.setMoveInput(mx, my);
  }, []);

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
    if (target === 'End Portal') {
      return activePlanet.id === 'sun' ? 'Enter The End [E]' : 'Sun Required to Activate [E]';
    }
    return null;
  }, [hud.targetBlockName, hud.nearChest, hud.nearLaunchpad, activePlanet.id]);

  if (webglError) {
    return (
      <div className="flex h-[100dvh] w-full flex-col items-center justify-center bg-[#050816] p-6 text-center">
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
    <div className="relative h-[100dvh] w-screen overflow-hidden bg-black">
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
            <span className="mb-1 rounded-sm bg-black/65 px-2 py-0.5 text-[11px] font-semibold text-white">
              {hud.targetBlockName}
            </span>
          )}
          <div className="relative h-4 w-4">
            <span className="absolute top-0 left-1/2 h-4 w-0.5 -translate-x-1/2 bg-white/90" />
            <span className="absolute top-1/2 left-0 h-0.5 w-4 -translate-y-1/2 bg-white/90" />
          </div>
          {hud.miningProgress > 0.02 && (
            <div className="mt-1.5 h-1.5 w-16 overflow-hidden rounded-full bg-black/75">
              <div
                className="h-full bg-white transition-all duration-75"
                style={{ width: `${Math.min(100, Math.round(hud.miningProgress * 100))}%` }}
              />
            </div>
          )}
        </div>
      </div>

      {/* Top HUD Bar */}
      <div className="cosmo-hud-topbar pointer-events-none fixed z-30 flex items-start justify-between gap-2">
        {/* Top-Left: Debug Telemetry, Planet Info & Chat Log */}
        <div className="pointer-events-auto flex max-w-[46vw] flex-col gap-1 sm:max-w-sm">
          {debugEnabled ? (
            <div className="rounded-sm border border-white/25 bg-black/75 px-2.5 py-1.5 font-mono text-[10px] leading-snug text-slate-100">
              <p className="font-bold text-white">
                Cosmo Block • {fps} FPS • {activePlanet.name} ({dayPhase})
              </p>
              <p>
                Pos: ({hud.playerX.toFixed(1)}, {hud.playerY.toFixed(1)}, {hud.playerZ.toFixed(1)}) | Yaw{' '}
                {Math.round(hud.yawDeg ?? 0)}° Pitch {Math.round(hud.pitchDeg ?? 0)}°
              </p>
              <p>
                Biome: {hud.biomeName} | Node: {hud.targetBlockName || 'Air'} (L:{hud.targetBlockLight ?? 15})
              </p>
              <p>
                Entities: {hud.entityCount ?? 0} | Seed: {hud.worldSeed ?? 133742}
              </p>
              <p className="text-emerald-300">
                Fly:{hud.flyMode ? 'ON' : 'OFF'} Fast:{hud.fastMode ? 'ON' : 'OFF'} Noclip:
                {hud.noclipMode ? 'ON' : 'OFF'} Range:{(hud.interactRange ?? 5.5).toFixed(1)}m
              </p>
            </div>
          ) : (
            <div className="rounded-sm border border-white/15 bg-black/55 px-2.5 py-1.5 backdrop-blur-[1px]">
              <div className="flex items-center gap-1.5">
                {hud.isNight ? (
                  <Moon className="h-3.5 w-3.5 text-violet-300" />
                ) : dayPhase === 'Dawn' || dayPhase === 'Dusk' ? (
                  <Sunrise className="h-3.5 w-3.5 text-amber-300" />
                ) : (
                  <Sun className="h-3.5 w-3.5 text-amber-400" />
                )}
                <span className="text-[11px] font-extrabold tracking-wide" style={{ color: activePlanet.themeHex }}>
                  {activePlanet.name.toUpperCase()}
                </span>
                <span className="rounded-sm bg-white/10 px-1 py-0.5 text-[9px] font-bold text-slate-200">
                  {dayPhase}
                </span>
              </div>
              <p className="mt-0.5 text-[10px] text-slate-200">
                {hud.biomeName} • {Math.floor(hud.playerX)}, {Math.floor(hud.playerY)}, {Math.floor(hud.playerZ)}
              </p>
              {hud.characterName && (
                <p className="mt-0.5 text-[10px] font-bold text-cyan-300">
                  {hud.characterName}
                  {hud.cloakActive
                    ? ' • CLOAKED'
                    : hud.hasActiveAbility
                    ? (hud.abilityCooldownRemaining ?? 0) > 0
                      ? ` • ${hud.abilityName} (${Math.ceil(hud.abilityCooldownRemaining ?? 0)}s)`
                      : ` • ${hud.abilityName} [K]`
                    : ` • ${hud.abilityName || 'Active'}`}
                </p>
              )}
              {hud.scannedTargetInfo && (
                <p className="mt-0.5 text-[10px] font-semibold text-emerald-300">
                  SCAN: {hud.scannedTargetInfo}
                </p>
              )}
              {hud.hazardActive && (
                <p className="mt-0.5 text-[10px] font-bold text-rose-400">
                  ⚠ {activePlanet.hazardLabel}
                </p>
              )}
            </div>
          )}

          {saveWarning && (
            <div className="rounded-sm border border-amber-400/50 bg-black/75 px-2 py-0.5 text-[10px] font-semibold text-amber-300">
              {saveWarning}
            </div>
          )}

          {!pointerLocked && activeModal === 'NONE' && !touchOverlay && (
            <div className="hidden rounded-sm border border-white/20 bg-black/60 px-2 py-0.5 text-[10px] text-slate-200 sm:block">
              Click 3D world to look • WASD Move • T Chat • Tab Inventory • Esc Pause
            </div>
          )}

          {/* Minetest Chat Log */}
          {chatLogEnabled && chatLog.length > 0 && activeModal === 'NONE' && (
            <div className="cosmo-short-hide pointer-events-none mt-0.5 flex flex-col gap-0.5 rounded-sm bg-black/45 px-2 py-1 text-[10px] leading-tight sm:text-[11px]">
              {chatLog.slice(-5).map((entry) => (
                <span
                  key={entry.id}
                  className={
                    entry.tone === 'warn'
                      ? 'text-amber-300'
                      : entry.tone === 'chat'
                      ? 'text-white'
                      : 'text-slate-200'
                  }
                >
                  {entry.text}
                </span>
              ))}
            </div>
          )}
        </div>

        {/* Top-Center: Active Boss Bar */}
        {hud.activeBossName && hud.activeBossMaxHp > 0 && (
          <div className="flex min-w-[180px] max-w-sm flex-col items-center rounded-sm border border-rose-500/70 bg-black/80 px-3 py-1.5">
            <div className="flex items-center gap-1.5 text-xs font-extrabold text-rose-300">
              <Skull className="h-3.5 w-3.5 text-rose-400" />
              <span>{hud.activeBossName}</span>
            </div>
            <div className="mt-1 h-2 w-full overflow-hidden bg-slate-800">
              <div
                className="h-full bg-rose-500 transition-all duration-150"
                style={{ width: `${Math.min(100, Math.max(0, (hud.activeBossHp / hud.activeBossMaxHp) * 100))}%` }}
              />
            </div>
            <span className="mt-0.5 text-[10px] text-slate-200">
              {hud.activeBossHp} / {hud.activeBossMaxHp} HP
              {hud.bossAbilityBanner ? ` • ${hud.bossAbilityBanner}` : ''}
            </span>
          </div>
        )}

        {/* Top-Right: Vitals + Quick Controls + Minimap */}
        <div className="pointer-events-auto flex flex-col items-end gap-1.5">
          <VitalHud hud={hud} isCreative={isCreative} />
          <div className="flex flex-wrap justify-end gap-1">
            <button
              type="button"
              onClick={() => setActiveModal('CRAFTING_TABLE')}
              title="3×3 Crafting"
              className="flex h-8 w-8 items-center justify-center rounded-sm border border-white/25 bg-black/60 text-amber-300 hover:border-white"
            >
              <Hammer className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setActiveModal('UPGRADE_FORGE')}
              title="Upgrade Forge & Redstone (U)"
              className="flex h-8 w-8 items-center justify-center rounded-sm border border-white/25 bg-black/60 text-amber-400 hover:border-white"
            >
              <Zap className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setActiveModal('PLANETS')}
              title="Worlds, Bosses & Dimensions (M)"
              className="flex h-8 w-8 items-center justify-center rounded-sm border border-white/25 bg-black/60 text-cyan-300 hover:border-white"
            >
              <Globe className="h-4 w-4" />
            </button>
            <button
              type="button"
              data-testid="hud_beasts_button"
              onClick={() => setActiveModal('COSMIC_BEASTS')}
              title="Cosmic Beasts & Bosses (6)"
              className="flex h-8 w-8 items-center justify-center rounded-sm border border-white/25 bg-black/60 text-violet-300 hover:border-white"
            >
              <Sparkles className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => sessionRef.current?.toggleCameraMode()}
              title="Change Camera (V)"
              className="hidden h-8 w-8 items-center justify-center rounded-sm border border-white/25 bg-black/60 text-white hover:border-white sm:flex"
            >
              <Camera className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => sessionRef.current?.toggleFlyMode()}
              title="Toggle Fly (F)"
              className={`hidden h-8 w-8 items-center justify-center rounded-sm border bg-black/60 sm:flex ${
                hud.flyMode ? 'border-white text-white' : 'border-white/25 text-slate-400'
              }`}
            >
              <Plane className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setTouchOverlay((v) => !v)}
              title="Toggle Touch Controls"
              className={`flex h-8 w-8 items-center justify-center rounded-sm border bg-black/60 ${
                touchOverlay ? 'border-white text-white' : 'border-white/25 text-slate-400'
              }`}
            >
              <Gamepad2 className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setActiveModal('CHARACTERS')}
              title="Switch Character (20 Heroes)"
              data-testid="hud_characters_button"
              className="flex h-8 w-8 items-center justify-center rounded-sm border border-white/25 bg-black/60 text-cyan-300 hover:border-white"
            >
              <Users className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setActiveModal('SETTINGS')}
              title="Game Settings"
              data-testid="hud_settings_button"
              className="hidden h-8 w-8 items-center justify-center rounded-sm border border-white/25 bg-black/60 text-slate-200 hover:border-white sm:flex"
            >
              <Settings className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setActiveModal('MISSIONS')}
              title="Missions & Trophies"
              className="hidden h-8 w-8 items-center justify-center rounded-sm border border-white/25 bg-black/60 text-emerald-400 hover:border-white sm:flex"
            >
              <Flag className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setActiveModal('PAUSE')}
              title="Pause Menu (Esc)"
              className="flex h-8 w-8 items-center justify-center rounded-sm border border-white/40 bg-black/70 text-white hover:bg-white/20"
            >
              <Pause className="h-4 w-4" />
            </button>
          </div>

          {/* Minetest Live Terrain Minimap */}
          {minimapEnabled && activeModal === 'NONE' && (
            <div className="relative overflow-hidden rounded-sm border-2 border-t-[#0c0d10] border-l-[#0c0d10] border-r-[#555a66] border-b-[#555a66] bg-[#161920]/90 p-0.5 shadow-lg">
              <canvas
                ref={minimapCanvasRef}
                width={33}
                height={33}
                className="cosmo-short-minimap block h-[72px] w-[72px] sm:h-[96px] sm:w-[96px]"
                style={{ imageRendering: 'pixelated' }}
              />
              {/* Center Player Direction Arrow */}
              <div
                className="pointer-events-none absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2"
                style={{ transform: `translate(-50%, -50%) rotate(${Math.round(hud.yawDeg ?? 0)}deg)` }}
              >
                <div className="h-0 w-0 border-r-[4px] border-b-[8px] border-l-[4px] border-r-transparent border-b-white border-l-transparent drop-shadow-[0_1px_1px_#000]" />
              </div>
              <span className="pointer-events-none absolute top-0.5 left-1 text-[8px] font-bold text-white/90 drop-shadow-[0_1px_1px_#000]">
                N
              </span>
            </div>
          )}
        </div>
      </div>

      {/* Chat Input Bar */}
      {chatOpen && activeModal === 'NONE' && (
        <form
          onSubmit={handleSendChat}
          className="fixed top-14 right-2 left-2 z-40 mx-auto flex max-w-xl items-center gap-1.5 rounded-sm border border-white/35 bg-black/85 p-1.5 shadow-2xl"
        >
          <input
            type="text"
            autoFocus
            value={chatInput}
            onChange={(e) => setChatInput(e.target.value)}
            placeholder="Message or command (/help, /fly, /fast, /noclip, /range, /time day|night)..."
            className="h-9 flex-1 bg-transparent px-2 text-xs text-white outline-none placeholder:text-slate-400"
          />
          <button
            type="submit"
            className="flex h-9 items-center gap-1 rounded-sm bg-white/20 px-3 text-xs font-bold text-white hover:bg-white/30"
          >
            <Send className="h-3.5 w-3.5" /> Send
          </button>
          <button
            type="button"
            onClick={() => setChatOpen(false)}
            className="flex h-9 w-9 items-center justify-center rounded-sm bg-white/10 text-slate-300 hover:text-white"
            aria-label="Close chat"
          >
            <X className="h-4 w-4" />
          </button>
        </form>
      )}

      {/* Toast, Ammo HUD, Eat/Throw/Heal & Interact Prompts */}
      <div className="cosmo-toast-anchor pointer-events-none fixed left-1/2 z-30 flex -translate-x-1/2 flex-col items-center gap-1.5">
        {toast && (
          <div className="rounded-sm border border-white/30 bg-black/80 px-3 py-1.5 text-xs font-semibold text-white shadow-lg">
            {toast}
          </div>
        )}
        {hud.isHeldBlaster && (
          <div
            className={`pointer-events-auto flex flex-col items-center rounded-sm border px-3 py-1 text-[11px] font-extrabold shadow-lg ${
              hud.isReloading
                ? 'border-amber-400/80 bg-black/85 text-amber-300'
                : (hud.heldClipAmmo ?? 0) <= 1
                ? 'border-rose-400/80 bg-black/85 text-rose-300'
                : 'border-cyan-400/75 bg-black/85 text-cyan-200'
            }`}
          >
            <div className="flex items-center gap-2">
              <Crosshair className="h-3.5 w-3.5" />
              <span>
                {hud.isReloading
                  ? `RELOADING ${Math.round((hud.reloadProgress ?? 0) * 100)}%`
                  : `AMMO ${hud.heldClipAmmo ?? 0}/${hud.heldClipMax ?? 0} • ${
                      isCreative ? '∞' : hud.reserveAmmoCount ?? 0
                    } RES`}
              </span>
              {!hud.isReloading && (
                <button
                  type="button"
                  onClick={() => sessionRef.current?.reloadWeapon()}
                  className="rounded-sm border border-white/25 bg-white/10 px-1.5 py-0.5 text-[9px] text-white hover:bg-white/20"
                >
                  [R]
                </button>
              )}
            </div>
            {hud.isReloading && (
              <div className="mt-1 h-1 w-28 overflow-hidden rounded-full bg-slate-800">
                <div
                  className="h-full bg-amber-400 transition-all duration-75"
                  style={{ width: `${Math.min(100, Math.round((hud.reloadProgress ?? 0) * 100))}%` }}
                />
              </div>
            )}
          </div>
        )}
        {heldItem?.category === 'FOOD' && (
          <button
            type="button"
            onClick={() => sessionRef.current?.eatHeldItem()}
            className="pointer-events-auto flex items-center gap-1.5 rounded-sm border border-amber-400/70 bg-black/80 px-3 py-1 text-xs font-bold text-amber-300 hover:bg-amber-500/20"
          >
            <Utensils className="h-3.5 w-3.5" /> Eat {heldItem.name}
          </button>
        )}
        {hud.isHeldSpecialUsable && (
          <button
            type="button"
            onClick={() => sessionRef.current?.useSpecialHeldItem()}
            className="pointer-events-auto flex items-center gap-1.5 rounded-sm border border-emerald-400/70 bg-black/80 px-3 py-1 text-xs font-bold text-emerald-300 hover:bg-emerald-500/20"
          >
            <Heart className="h-3.5 w-3.5" /> Use {heldItem?.name || 'Heal Spray'} [E]
          </button>
        )}
        {interactPrompt && (
          <button
            type="button"
            onClick={() => sessionRef.current?.triggerSecondaryAction()}
            className="pointer-events-auto rounded-sm border border-amber-400/70 bg-black/85 px-3 py-1 text-xs font-bold text-amber-300 shadow hover:bg-amber-400/20"
          >
            {interactPrompt}
          </button>
        )}
      </div>

      {/* Mobile Touch Controls: Left Analog Joystick + Right Action Cluster (clear of bottom hotbar) */}
      {touchOverlay && activeModal === 'NONE' && !needsLandscapeRotate && (
        <>
          <TouchJoystick onMove={handleJoystickMove} />

          <div className="cosmo-touch-right fixed z-30 flex flex-col items-end gap-1.5 sm:gap-2">
            {/* Contextual Combat / Throwable / Reload / Character Ability Row */}
            {(hud.isHeldThrowable || hud.isHeldBlaster || hud.isHeldSpecialUsable || hud.hasActiveAbility) && (
              <div className="flex items-center gap-1.5 sm:gap-2">
                {hud.hasActiveAbility && (
                  <button
                    type="button"
                    aria-label="Trigger Character Ability"
                    onClick={(e) => {
                      e.stopPropagation();
                      sessionRef.current?.triggerCharacterAbility();
                    }}
                    className={`cosmo-short-ctx-btn flex h-12 w-12 sm:h-13 sm:w-13 flex-col items-center justify-center rounded-full border-2 bg-black/65 text-[9px] font-bold active:bg-violet-500/35 ${
                      (hud.abilityCooldownRemaining ?? 0) > 0
                        ? 'border-slate-500 text-slate-400'
                        : 'border-violet-400 text-violet-200'
                    }`}
                  >
                    <Zap className="h-4 w-4" />
                    {(hud.abilityCooldownRemaining ?? 0) > 0
                      ? `${Math.ceil(hud.abilityCooldownRemaining ?? 0)}s`
                      : 'SKILL'}
                  </button>
                )}
                {hud.isHeldThrowable && (
                  <button
                    type="button"
                    aria-label="Throw Held Item"
                    onClick={(e) => {
                      e.stopPropagation();
                      sessionRef.current?.triggerThrow();
                    }}
                    className="cosmo-short-ctx-btn flex h-12 w-12 sm:h-13 sm:w-13 flex-col items-center justify-center rounded-full border-2 border-amber-300/80 bg-black/65 text-[9px] font-bold text-amber-200 active:bg-amber-500/35"
                  >
                    <Send className="h-4 w-4" />
                    THROW
                  </button>
                )}
                {hud.isHeldBlaster && (
                  <button
                    type="button"
                    aria-label="Reload Weapon"
                    onClick={(e) => {
                      e.stopPropagation();
                      sessionRef.current?.reloadWeapon();
                    }}
                    className={`cosmo-short-ctx-btn flex h-12 w-12 sm:h-13 sm:w-13 flex-col items-center justify-center rounded-full border-2 bg-black/65 text-[9px] font-bold active:bg-cyan-500/35 ${
                      hud.isReloading
                        ? 'border-amber-400 text-amber-300'
                        : 'border-cyan-300/80 text-cyan-200'
                    }`}
                  >
                    <RefreshCw className={`h-4 w-4 ${hud.isReloading ? 'animate-spin' : ''}`} />
                    RELOAD
                  </button>
                )}
                {hud.isHeldSpecialUsable && (
                  <button
                    type="button"
                    aria-label="Use Heal Spray"
                    onClick={(e) => {
                      e.stopPropagation();
                      sessionRef.current?.useSpecialHeldItem();
                    }}
                    className="cosmo-short-ctx-btn flex h-12 w-12 sm:h-13 sm:w-13 flex-col items-center justify-center rounded-full border-2 border-emerald-300/80 bg-black/65 text-[9px] font-bold text-emerald-200 active:bg-emerald-500/35"
                  >
                    <Heart className="h-4 w-4" />
                    HEAL
                  </button>
                )}
              </div>
            )}

            {/* Primary Action Row */}
            <div className="flex items-end gap-1.5 sm:gap-2">
              {(hud.flyMode || hud.noclipMode) && (
                <button
                  type="button"
                  aria-label="Fly Down"
                  onPointerDown={(e) => {
                    e.stopPropagation();
                    sessionRef.current?.setFlyDownPressed(true);
                  }}
                  onPointerUp={() => sessionRef.current?.setFlyDownPressed(false)}
                  onPointerLeave={() => sessionRef.current?.setFlyDownPressed(false)}
                  onPointerCancel={() => sessionRef.current?.setFlyDownPressed(false)}
                  className="cosmo-short-action-btn flex h-12 w-12 flex-col items-center justify-center rounded-full border-2 border-white/35 bg-black/55 text-[9px] font-bold text-white active:bg-white/25"
                >
                  <ArrowDown className="h-4 w-4" />
                  DOWN
                </button>
              )}
              <button
                type="button"
                aria-label="Fire, Attack or Mine"
                onPointerDown={(e) => {
                  e.stopPropagation();
                  sessionRef.current?.triggerPrimaryAction();
                  sessionRef.current?.setMiningHeld(true);
                }}
                onPointerUp={() => sessionRef.current?.setMiningHeld(false)}
                onPointerLeave={() => sessionRef.current?.setMiningHeld(false)}
                onPointerCancel={() => sessionRef.current?.setMiningHeld(false)}
                className="cosmo-short-action-btn flex h-12 w-12 sm:h-14 sm:w-14 flex-col items-center justify-center rounded-full border-2 border-rose-300/75 bg-black/60 text-[9px] font-bold text-rose-100 active:bg-rose-500/35"
              >
                {hud.isHeldBlaster ? (
                  <Crosshair className="h-4 w-4 sm:h-5 sm:w-5" />
                ) : heldItem?.category === 'WEAPON' ? (
                  <Swords className="h-4 w-4 sm:h-5 sm:w-5" />
                ) : (
                  <Pickaxe className="h-4 w-4 sm:h-5 sm:w-5" />
                )}
                {hud.isHeldBlaster ? 'FIRE' : heldItem?.category === 'WEAPON' ? 'HIT' : 'MINE'}
              </button>
              <button
                type="button"
                aria-label="Throw, Place or Interact"
                onClick={() => sessionRef.current?.triggerSecondaryAction()}
                className="cosmo-short-action-btn flex h-12 w-12 sm:h-14 sm:w-14 flex-col items-center justify-center rounded-full border-2 border-cyan-300/65 bg-black/60 text-[9px] font-bold text-cyan-100 active:bg-cyan-500/35"
              >
                {hud.isHeldThrowable ? (
                  <Send className="h-4 w-4 sm:h-5 sm:w-5 text-amber-300" />
                ) : (
                  <Hammer className="h-4 w-4 sm:h-5 sm:w-5" />
                )}
                {hud.isHeldThrowable ? 'THROW' : hud.isHeldSpecialUsable ? 'HEAL' : 'USE'}
              </button>
              <button
                type="button"
                aria-label="Jump or Fly Up"
                onPointerDown={(e) => {
                  e.stopPropagation();
                  sessionRef.current?.setJumpPressed(true);
                }}
                onPointerUp={() => sessionRef.current?.setJumpPressed(false)}
                onPointerLeave={() => sessionRef.current?.setJumpPressed(false)}
                onPointerCancel={() => sessionRef.current?.setJumpPressed(false)}
                className="cosmo-short-jump-btn flex h-14 w-12 sm:h-16 sm:w-14 flex-col items-center justify-center rounded-full border-2 border-white/50 bg-black/55 text-[9px] font-bold text-white active:bg-white/30"
              >
                <ArrowUp className="h-5 w-5" />
                {hud.flyMode || hud.noclipMode ? 'UP' : 'JUMP'}
              </button>
            </div>
          </div>
        </>
      )}

      {/* Minetest-Style Bottom Hotbar (9 rectangular bevelled recessed slots + [...] inventory button) */}
      <div className="cosmo-hud-hotbar fixed z-30 flex items-center justify-center">
        <div className="flex items-center gap-0.5 rounded-[2px] border border-[#0c0d10] bg-[#161920]/90 p-1 shadow-xl sm:gap-1 sm:p-1.5">
          {hotbarSlots.map((slot, idx) => {
            const active = selectedHotbar === idx;
            return (
              <button
                key={idx}
                type="button"
                onClick={() => sessionRef.current?.selectHotbar(idx)}
                title={slot.itemId ? itemById.get(slot.itemId)?.name || slot.itemId : `Slot ${idx + 1}`}
                className={`cosmo-short-hotbar-slot relative flex h-8 w-8 sm:h-11 sm:w-11 items-center justify-center rounded-[2px] border-2 transition-colors ${
                  active
                    ? 'border-white bg-[#444c5c] shadow-[inset_0_0_0_1px_#ffffff]'
                    : 'border-t-[#0c0d10] border-l-[#0c0d10] border-b-[#555a66] border-r-[#555a66] bg-[#242831] hover:bg-[#313643]'
                }`}
              >
                {slot.itemId && <ItemIcon itemId={slot.itemId} className="cosmo-short-hotbar-icon h-6 w-6 sm:h-8 sm:w-8" />}
                {slot.count > 1 && (
                  <span className="pointer-events-none absolute right-0.5 bottom-0 text-[9px] sm:text-[11px] font-bold leading-none text-white drop-shadow-[0_1px_1px_#000]">
                    {slot.count}
                  </span>
                )}
              </button>
            );
          })}

          <button
            type="button"
            onClick={() => setActiveModal('INVENTORY')}
            title="Open Inventory (Tab / I)"
            aria-label="Open Inventory"
            className="cosmo-short-hotbar-slot flex h-8 w-8 sm:h-11 sm:w-11 items-center justify-center rounded-[2px] border-2 border-t-[#555a66] border-l-[#555a66] border-b-[#0c0d10] border-r-[#0c0d10] bg-[#2d323e] text-xs font-extrabold tracking-widest text-white hover:bg-[#3a4152]"
          >
            ...
          </button>
        </div>
      </div>

      {/* Interactive Modals */}
      {sessionRef.current && (
        <GameModals
          modal={activeModal}
          profile={profile}
          hud={hud}
          session={sessionRef.current}
          debugEnabled={debugEnabled}
          minimapEnabled={minimapEnabled}
          chatLogEnabled={chatLogEnabled}
          onClose={() => setActiveModal('NONE')}
          onOpenModal={(next) => setActiveModal(next)}
          onOpenChat={() => {
            setActiveModal('NONE');
            setChatOpen(true);
          }}
          onDropHeld={() => {
            sessionRef.current?.dropSelectedHotbar(false);
            setActiveModal('NONE');
          }}
          onToggleFly={() => sessionRef.current?.toggleFlyMode()}
          onToggleFast={() => sessionRef.current?.toggleFastMode()}
          onToggleNoclip={() => sessionRef.current?.toggleNoclipMode()}
          onToggleDebug={() => {
            setDebugEnabled((v) => {
              const next = !v;
              appendChatLog(`Debug HUD ${next ? 'ON' : 'OFF'}`, 'sys');
              return next;
            });
          }}
          onCycleRange={() => sessionRef.current?.cycleRange()}
          onToggleMinimap={() => {
            setMinimapEnabled((v) => {
              const next = !v;
              appendChatLog(`Minimap ${next ? 'ON' : 'OFF'}`, 'sys');
              return next;
            });
          }}
          onToggleChatLog={() => {
            setChatLogEnabled((v) => !v);
          }}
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

      {/* Mobile Portrait Rotation Prompt (auto-hides on Landscape; never shown on Desktop) */}
      {needsLandscapeRotate && (
        <div
          data-testid="rotate_landscape_overlay"
          role="dialog"
          aria-modal="true"
          aria-label="Rotate Device to Landscape"
          className="fixed inset-0 z-[70] flex flex-col items-center justify-center bg-[#18202B] px-6 py-8 text-center text-white"
        >
          <div className="flex max-w-sm flex-col items-center border border-[#0A0B0D] bg-[#2D3846] p-6 shadow-2xl">
            <div className="mb-4 flex h-16 w-24 items-center justify-center border-2 border-[#6DA4D9] bg-[#14181F]">
              <RotateCw className="h-9 w-9 animate-pulse text-[#9CD0FF]" />
            </div>
            <h2 className="text-base font-bold text-white">
              Rotate your device to Landscape to play Cosmo Block.
            </h2>
            <p className="mt-2 text-xs text-[#C2CBD6]">
              Gameplay controls and 3D viewport resize automatically once your screen turns horizontally.
            </p>
            <div className="mt-5 flex w-full flex-col gap-2">
              <button
                type="button"
                data-testid="retry_landscape_button"
                onClick={() => void requestLandscapeGameplay()}
                className="min-h-[44px] w-full border border-[#1B1E23] bg-[#345675] px-4 text-xs font-semibold text-white hover:bg-[#3F678B]"
                style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.22)' }}
              >
                Enter Fullscreen & Landscape
              </button>
              <button
                type="button"
                data-testid="rotate_overlay_menu_button"
                onClick={() => void handleSaveAndMenu()}
                className="min-h-[44px] w-full border border-[#1B1E23] bg-[#3E4249] px-4 text-xs text-[#E2E8F0] hover:bg-[#494E57]"
                style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.18)' }}
              >
                Back to Main Menu
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
