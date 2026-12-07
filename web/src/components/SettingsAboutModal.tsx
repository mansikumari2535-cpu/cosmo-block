import React, { useState } from 'react';
import { Info, RotateCcw, Save, Sliders, X } from 'lucide-react';
import type { CommanderProfileApi, GraphicsQuality } from '../types/cosmo';

interface SettingsModalProps {
  profile: CommanderProfileApi;
  onSave: (settings: {
    graphicsQuality: GraphicsQuality;
    musicVolume: number;
    sfxVolume: number;
    lookSensitivity: number;
    touchControlsEnabled: boolean;
    thirdPersonCamera: boolean;
  }) => void;
  onClose: () => void;
}

export const SettingsModal: React.FC<SettingsModalProps> = ({ profile, onSave, onClose }) => {
  const [quality, setQuality] = useState<GraphicsQuality>(profile.graphicsQuality || 'MEDIUM');
  const [musicVol, setMusicVol] = useState<number>(profile.musicVolume ?? (profile.musicEnabled ? 0.7 : 0));
  const [sfxVol, setSfxVol] = useState<number>(profile.sfxVolume ?? (profile.sfxEnabled ? 0.85 : 0));
  const [lookSens, setLookSens] = useState<number>(profile.lookSensitivity ?? 1.0);
  const [touchControls, setTouchControls] = useState<boolean>(profile.touchControlsEnabled ?? true);
  const [thirdPerson, setThirdPerson] = useState<boolean>(profile.thirdPersonCamera);

  const handleReset = () => {
    setQuality('MEDIUM');
    setMusicVol(0.7);
    setSfxVol(0.85);
    setLookSens(1.0);
    setTouchControls(true);
    setThirdPerson(false);
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-3 backdrop-blur-sm"
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="flex max-h-[90dvh] w-full max-w-lg flex-col rounded-2xl border border-[#24325C] bg-[#0B1126] shadow-2xl">
        <div className="flex items-center justify-between border-b border-[#24325C] px-4 py-3">
          <div className="flex items-center gap-2">
            <Sliders className="h-5 w-5 text-cyan-400" />
            <h2 className="text-base font-extrabold text-cyan-400">GAME SETTINGS</h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close settings"
            className="flex h-9 w-9 items-center justify-center rounded-xl text-slate-300 hover:bg-white/10"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="cosmo-scroll flex-1 space-y-4 overflow-y-auto p-4 text-sm">
          {/* Graphics Quality */}
          <div>
            <p className="mb-1.5 text-xs font-bold tracking-wider text-slate-300">GRAPHICS QUALITY</p>
            <div className="grid grid-cols-3 gap-2">
              {(['LOW', 'MEDIUM', 'HIGH'] as const).map((q) => (
                <button
                  key={q}
                  type="button"
                  onClick={() => setQuality(q)}
                  data-testid={`settings_quality_${q}`}
                  className={`rounded-xl border py-2 text-xs font-extrabold transition ${
                    quality === q
                      ? 'border-cyan-400 bg-cyan-500/20 text-cyan-300'
                      : 'border-[#24325C] bg-[#111A36] text-slate-300 hover:border-cyan-400/50'
                  }`}
                >
                  {q}
                </button>
              ))}
            </div>
          </div>

          {/* Music Volume */}
          <div>
            <div className="mb-1 flex items-center justify-between text-xs font-bold">
              <span className="text-slate-300">AMBIENT MUSIC VOLUME</span>
              <span className="text-cyan-400">{Math.round(musicVol * 100)}%</span>
            </div>
            <input
              type="range"
              min={0}
              max={100}
              value={Math.round(musicVol * 100)}
              onChange={(e) => setMusicVol(Number(e.target.value) / 100)}
              className="w-full accent-cyan-400"
            />
          </div>

          {/* SFX Volume */}
          <div>
            <div className="mb-1 flex items-center justify-between text-xs font-bold">
              <span className="text-slate-300">SFX VOLUME</span>
              <span className="text-cyan-400">{Math.round(sfxVol * 100)}%</span>
            </div>
            <input
              type="range"
              min={0}
              max={100}
              value={Math.round(sfxVol * 100)}
              onChange={(e) => setSfxVol(Number(e.target.value) / 100)}
              className="w-full accent-cyan-400"
            />
          </div>

          {/* Look Sensitivity */}
          <div>
            <div className="mb-1 flex items-center justify-between text-xs font-bold">
              <span className="text-slate-300">CAMERA LOOK SENSITIVITY</span>
              <span className="text-amber-300">{lookSens.toFixed(2)}×</span>
            </div>
            <input
              type="range"
              min={25}
              max={300}
              step={5}
              value={Math.round(lookSens * 100)}
              onChange={(e) => setLookSens(Number(e.target.value) / 100)}
              className="w-full accent-amber-400"
            />
          </div>

          {/* Toggles */}
          <div className="space-y-2 rounded-xl border border-[#24325C] bg-[#111A36] p-3">
            <label className="flex cursor-pointer items-center justify-between gap-3">
              <div>
                <p className="text-xs font-bold text-white">On-Screen Touch Controls</p>
                <p className="text-[11px] text-slate-400">Show mobile joystick & action buttons</p>
              </div>
              <input
                type="checkbox"
                checked={touchControls}
                onChange={(e) => setTouchControls(e.target.checked)}
                className="h-5 w-5 accent-cyan-400"
              />
            </label>
            <div className="border-t border-[#24325C]" />
            <label className="flex cursor-pointer items-center justify-between gap-3">
              <div>
                <p className="text-xs font-bold text-white">Third-Person Camera</p>
                <p className="text-[11px] text-slate-400">Orbit camera behind your 3D character</p>
              </div>
              <input
                type="checkbox"
                checked={thirdPerson}
                onChange={(e) => setThirdPerson(e.target.checked)}
                className="h-5 w-5 accent-cyan-400"
              />
            </label>
          </div>
        </div>

        <div className="flex items-center justify-between gap-2 border-t border-[#24325C] px-4 py-3">
          <button
            type="button"
            onClick={handleReset}
            className="flex h-10 items-center gap-1.5 rounded-xl border border-[#24325C] bg-[#111A36] px-3 text-xs font-bold text-slate-300 hover:border-amber-400 hover:text-amber-300"
          >
            <RotateCcw className="h-4 w-4" /> Reset Defaults
          </button>
          <button
            type="button"
            onClick={() => {
              onSave({
                graphicsQuality: quality,
                musicVolume: musicVol,
                sfxVolume: sfxVol,
                lookSensitivity: lookSens,
                touchControlsEnabled: touchControls,
                thirdPersonCamera: thirdPerson,
              });
              onClose();
            }}
            data-testid="settings_save_button"
            className="flex h-10 items-center gap-1.5 rounded-xl bg-cyan-400 px-5 text-xs font-extrabold text-[#050816] hover:bg-cyan-300"
          >
            <Save className="h-4 w-4" /> Save Settings
          </button>
        </div>
      </div>
    </div>
  );
};

export const AboutModal: React.FC<{ onClose: () => void }> = ({ onClose }) => (
  <div
    className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-3 backdrop-blur-sm"
    onMouseDown={(e) => {
      if (e.target === e.currentTarget) onClose();
    }}
  >
    <div className="flex max-h-[90dvh] w-full max-w-lg flex-col rounded-2xl border border-[#24325C] bg-[#0B1126] shadow-2xl">
      <div className="flex items-center justify-between border-b border-[#24325C] px-4 py-3">
        <div className="flex items-center gap-2">
          <Info className="h-5 w-5 text-cyan-400" />
          <h2 className="text-base font-extrabold text-cyan-400">ABOUT COSMO BLOCK</h2>
        </div>
        <button
          type="button"
          onClick={onClose}
          aria-label="Close about"
          className="flex h-9 w-9 items-center justify-center rounded-xl text-slate-300 hover:bg-white/10"
        >
          <X className="h-5 w-5" />
        </button>
      </div>
      <div className="cosmo-scroll flex-1 space-y-3 overflow-y-auto p-4 text-xs leading-relaxed text-slate-300">
        <p className="text-sm font-extrabold text-white">COSMO BLOCK — 3D Voxel Space Survival & Sandbox</p>
        <p>
          Explore 12 independent procedural 3D planets & dimensions (from Earth, Moon, and Mars through the Nether, End,
          and Sun), each with unique terrain biomes, gravity, sky shaders, atmospheric hazards, and planetary bosses.
        </p>
        <div className="rounded-xl border border-[#24325C] bg-[#111A36] p-3 space-y-1.5">
          <p className="font-bold text-cyan-300">HIGHLIGHTS</p>
          <p>• 20 original playable 3D characters + Create Your Own 3D Character (Key [K] or ABILITY button).</p>
          <p>• Minetest-inspired hotbar, 9×4 inventory grid, 2×2 & 3×3 crafting, Blast Furnace, Chest & Upgrade Forge.</p>
          <p>• Arcade energy blasters, reloads [R], physics-arc throwable bottles & stones [X], Redstone circuits & NPCs.</p>
          <p>• 6 original Cosmic Beasts in The End (Lumifox, Voidling, Magmox, Crysthorn, Florabeast, Void Titan) + Verity Warden.</p>
        </div>
        <div className="rounded-xl border border-[#24325C] bg-[#111A36] p-3 space-y-1">
          <p className="font-bold text-amber-300">CONTROLS</p>
          <p>Desktop: Click viewport to lock mouse • WASD Move • Left-Click Mine/Fire • Right-Click/E Place/Use • X Throw • R Reload/Sprint • K Ability • V 1st/3rd Camera • F Fly • Tab Inventory • Esc Pause.</p>
          <p>Mobile: Drag right side to look • Left analog stick to move • Action cluster for Mine/Fire, Place/Throw, Reload, Ability & Jump.</p>
        </div>
      </div>
      <div className="border-t border-[#24325C] px-4 py-3 text-right">
        <button
          type="button"
          onClick={onClose}
          className="h-10 rounded-xl bg-cyan-400 px-5 text-xs font-extrabold text-[#050816] hover:bg-cyan-300"
        >
          Close
        </button>
      </div>
    </div>
  </div>
);
