import React, { useMemo, useState } from 'react';
import { Check, Save, Sparkles, X } from 'lucide-react';
import { getCustomCharacterPresets } from '../bridge/sharedBridge';
import {
  CUSTOM_CHARACTER_ID,
  decodeCustomCharacterConfig,
  encodeCustomCharacterConfig,
  type CharacterDef,
  type CustomCharacterConfig,
  type CustomColorPreset,
} from '../types/cosmo';
import { CharacterPreview3D, type PreviewAnimMode } from './CharacterPreview3D';

interface CustomCharacterEditorProps {
  initialEncoded?: string;
  onSave: (encoded: string, selectNow: boolean) => void;
  onClose: () => void;
}

const ANIM_MODES: Array<{ id: PreviewAnimMode; label: string }> = [
  { id: 'IDLE', label: 'Idle' },
  { id: 'WALK', label: 'Walk' },
  { id: 'RUN', label: 'Run' },
  { id: 'JUMP', label: 'Jump' },
  { id: 'INTERACT', label: 'Action' },
];

const ColorSwatchRow: React.FC<{
  label: string;
  presets: CustomColorPreset[];
  selectedHex: string;
  onSelect: (hex: string) => void;
}> = ({ label, presets, selectedHex, onSelect }) => (
  <div className="space-y-1.5">
    <p className="text-[11px] font-bold tracking-wide text-slate-300">{label}</p>
    <div className="flex flex-wrap items-center gap-2">
      {presets.map((preset) => {
        const active = preset.hex.toLowerCase() === selectedHex.toLowerCase();
        return (
          <button
            key={preset.label + preset.hex}
            type="button"
            title={preset.label}
            aria-label={`${label}: ${preset.label}`}
            onClick={() => onSelect(preset.hex)}
            className={`relative flex h-8 w-8 items-center justify-center rounded-full border-2 transition ${
              active ? 'scale-110 border-white ring-2 ring-cyan-400' : 'border-white/30 hover:border-white/75'
            }`}
            style={{ backgroundColor: preset.hex }}
          >
            {active && <Check className="h-3.5 w-3.5 text-white drop-shadow-[0_1px_2px_#000]" />}
          </button>
        );
      })}
      <label className="flex h-8 cursor-pointer items-center gap-1 rounded-lg border border-[#24325C] bg-[#0B1126] px-2 text-[10px] font-bold text-slate-300 hover:border-cyan-400">
        Custom
        <input
          type="color"
          value={selectedHex}
          onChange={(e) => onSelect(e.target.value)}
          className="h-4 w-5 cursor-pointer border-0 bg-transparent p-0"
        />
      </label>
    </div>
  </div>
);

export const CustomCharacterEditor: React.FC<CustomCharacterEditorProps> = ({
  initialEncoded,
  onSave,
  onClose,
}) => {
  const presets = useMemo(() => getCustomCharacterPresets(), []);
  const [config, setConfig] = useState<CustomCharacterConfig>(() => decodeCustomCharacterConfig(initialEncoded));
  const [animMode, setAnimMode] = useState<PreviewAnimMode>('IDLE');

  const encoded = useMemo(() => encodeCustomCharacterConfig(config), [config]);

  const previewChar = useMemo<CharacterDef>(
    () => ({
      id: CUSTOM_CHARACTER_ID,
      number: 21,
      name: config.name || 'My Hero',
      title: 'Custom Explorer',
      description: 'Player-created custom explorer.',
      category: 'EXPLORERS',
      categoryLabel: 'Custom',
      rarity: 'EPIC',
      rarityLabel: 'Custom',
      unlockedByDefault: true,
      unlockSummary: 'Available to customize anytime',
      passivePerkTitle: 'Adaptive Spirit',
      passivePerkSummary: '+2 Max HP, +2 Max Oxygen, +10% XP gain.',
      activeAbilityTitle: 'Starlight Surge',
      activeAbilitySummary: 'Boosts speed & mines cosmic ore for 6s.',
      abilityCooldownSec: 12,
      hasActiveAbility: true,
      primaryHex: config.shirtHex,
      secondaryHex: config.pantsHex,
      accentHex: config.accentHex,
      visorHex: config.eyeHex,
      skinHex: config.skinHex,
      hairHex: config.hairHex,
      accessory: config.accessory,
    }),
    [config]
  );

  const pickRandom = <T,>(list: T[]): T => list[Math.floor(Math.random() * list.length)];

  const handleRandomize = () => {
    setConfig((prev) => ({
      ...prev,
      skinHex: pickRandom(presets.skinPresets).hex,
      hairStyle: pickRandom(presets.hairStyles).id,
      hairHex: pickRandom(presets.hairPresets).hex,
      faceStyle: pickRandom(presets.faceStyles).id,
      eyeHex: pickRandom(presets.eyePresets).hex,
      shirtHex: pickRandom(presets.outfitPresets).hex,
      pantsHex: pickRandom(presets.outfitPresets).hex,
      bootHex: pickRandom(presets.outfitPresets).hex,
      accentHex: pickRandom(presets.hairPresets).hex,
      accessory: pickRandom(presets.accessories).id,
    }));
  };

  return (
    <div
      className="fixed inset-0 z-[60] flex items-center justify-center bg-black/85 p-2.5 sm:p-5 backdrop-blur-sm"
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="flex max-h-[92dvh] w-full max-w-5xl flex-col overflow-hidden rounded-2xl border border-violet-400/60 bg-[#0B1126] shadow-2xl">
        {/* Header */}
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#24325C] bg-[#0F1733] px-4 py-3">
          <div>
            <h2 className="text-base font-extrabold tracking-wide text-cyan-400 sm:text-lg">
              CREATE YOUR OWN CHARACTER
            </h2>
            <p className="text-[11px] text-slate-400">
              Customize skin, hair, eyes, clothing & accessories with live 3D preview
            </p>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              data-testid="custom_char_randomize"
              onClick={handleRandomize}
              className="flex h-10 items-center gap-1.5 rounded-xl border border-amber-400/50 bg-amber-500/15 px-3 text-xs font-bold text-amber-300 hover:bg-amber-500/25"
            >
              <Sparkles className="h-4 w-4" /> Randomize
            </button>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close custom character creator"
              className="flex h-10 w-10 items-center justify-center rounded-xl text-slate-300 hover:bg-white/10 hover:text-white"
            >
              <X className="h-5 w-5" />
            </button>
          </div>
        </div>

        {/* Body */}
        <div className="cosmo-scroll grid flex-1 grid-cols-1 gap-4 overflow-y-auto p-4 lg:grid-cols-12">
          {/* Live 3D Preview Column */}
          <div className="flex flex-col gap-3 rounded-2xl border border-[#24325C] bg-[#111A36] p-3.5 lg:col-span-5">
            <div className="flex items-center justify-between">
              <div>
                <span className="text-[10px] font-bold tracking-wider text-violet-300">CUSTOM AVATAR</span>
                <h3 className="text-lg font-black text-white">{config.name || 'My Hero'}</h3>
              </div>
              <span
                className="rounded-lg border px-2 py-0.5 text-[10px] font-extrabold"
                style={{ borderColor: config.accentHex, color: config.accentHex }}
              >
                LIVE 3D
              </span>
            </div>

            <CharacterPreview3D
              character={previewChar}
              animMode={animMode}
              customEncoded={encoded}
              className="h-56 w-full sm:h-64"
            />

            <div className="grid grid-cols-5 gap-1">
              {ANIM_MODES.map((m) => (
                <button
                  key={m.id}
                  type="button"
                  onClick={() => setAnimMode(m.id)}
                  className={`rounded-lg border py-1.5 text-[10px] font-bold transition ${
                    animMode === m.id
                      ? 'border-cyan-400 bg-cyan-500/20 text-cyan-200'
                      : 'border-[#24325C] bg-[#0B1126] text-slate-300 hover:border-cyan-400/50'
                  }`}
                >
                  {m.label}
                </button>
              ))}
            </div>

            <div className="mt-auto grid grid-cols-1 gap-2 sm:grid-cols-2">
              <button
                type="button"
                data-testid="custom_char_save"
                onClick={() => {
                  onSave(encoded, false);
                  onClose();
                }}
                className="flex h-11 items-center justify-center gap-1.5 rounded-xl border border-cyan-400/60 bg-[#0B1126] px-3 text-xs font-extrabold text-cyan-300 hover:bg-cyan-500/15"
              >
                <Save className="h-4 w-4" /> Save Character
              </button>
              <button
                type="button"
                data-testid="custom_char_save_select"
                onClick={() => {
                  onSave(encoded, true);
                  onClose();
                }}
                className="flex h-11 items-center justify-center gap-1.5 rounded-xl bg-emerald-400 px-3 text-xs font-extrabold text-[#050816] hover:bg-emerald-300"
              >
                <Check className="h-4 w-4" /> Save & Select
              </button>
            </div>
          </div>

          {/* Controls Column */}
          <div className="space-y-4 rounded-2xl border border-[#24325C] bg-[#111A36] p-4 lg:col-span-7">
            <div>
              <label className="mb-1 block text-[11px] font-bold tracking-wide text-slate-300">CHARACTER NAME</label>
              <input
                type="text"
                maxLength={24}
                data-testid="custom_char_name_input"
                value={config.name}
                onChange={(e) => setConfig((c) => ({ ...c, name: e.target.value }))}
                placeholder="Enter hero name..."
                className="h-10 w-full rounded-xl border border-[#24325C] bg-[#0B1126] px-3 text-xs text-white outline-none focus:border-cyan-400"
              />
            </div>

            <ColorSwatchRow
              label="SKIN COLOR"
              presets={presets.skinPresets}
              selectedHex={config.skinHex}
              onSelect={(hex) => setConfig((c) => ({ ...c, skinHex: hex }))}
            />

            <div className="space-y-1.5">
              <p className="text-[11px] font-bold tracking-wide text-slate-300">HAIR STYLE</p>
              <div className="flex flex-wrap gap-1.5">
                {presets.hairStyles.map((hs) => (
                  <button
                    key={hs.id}
                    type="button"
                    onClick={() => setConfig((c) => ({ ...c, hairStyle: hs.id }))}
                    className={`rounded-lg border px-2.5 py-1.5 text-[11px] font-bold transition ${
                      config.hairStyle === hs.id
                        ? 'border-cyan-400 bg-cyan-500/20 text-cyan-200'
                        : 'border-[#24325C] bg-[#0B1126] text-slate-300 hover:border-cyan-400/50'
                    }`}
                  >
                    {hs.label}
                  </button>
                ))}
              </div>
            </div>

            <ColorSwatchRow
              label="HAIR COLOR"
              presets={presets.hairPresets}
              selectedHex={config.hairHex}
              onSelect={(hex) => setConfig((c) => ({ ...c, hairHex: hex }))}
            />

            <div className="space-y-1.5">
              <p className="text-[11px] font-bold tracking-wide text-slate-300">FACE & EYES EXPRESSION</p>
              <div className="flex flex-wrap gap-1.5">
                {presets.faceStyles.map((fs) => (
                  <button
                    key={fs.id}
                    type="button"
                    onClick={() => setConfig((c) => ({ ...c, faceStyle: fs.id }))}
                    className={`rounded-lg border px-2.5 py-1.5 text-[11px] font-bold transition ${
                      config.faceStyle === fs.id
                        ? 'border-cyan-400 bg-cyan-500/20 text-cyan-200'
                        : 'border-[#24325C] bg-[#0B1126] text-slate-300 hover:border-cyan-400/50'
                    }`}
                  >
                    {fs.label}
                  </button>
                ))}
              </div>
            </div>

            <ColorSwatchRow
              label="EYE / VISOR COLOR"
              presets={presets.eyePresets}
              selectedHex={config.eyeHex}
              onSelect={(hex) => setConfig((c) => ({ ...c, eyeHex: hex }))}
            />

            <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
              <ColorSwatchRow
                label="SHIRT / ARMOR TOP"
                presets={presets.outfitPresets}
                selectedHex={config.shirtHex}
                onSelect={(hex) => setConfig((c) => ({ ...c, shirtHex: hex }))}
              />
              <ColorSwatchRow
                label="PANTS COLOR"
                presets={presets.outfitPresets}
                selectedHex={config.pantsHex}
                onSelect={(hex) => setConfig((c) => ({ ...c, pantsHex: hex }))}
              />
              <ColorSwatchRow
                label="BOOTS COLOR"
                presets={presets.outfitPresets}
                selectedHex={config.bootHex}
                onSelect={(hex) => setConfig((c) => ({ ...c, bootHex: hex }))}
              />
              <ColorSwatchRow
                label="TRIM & ACCESSORY ACCENT"
                presets={presets.hairPresets}
                selectedHex={config.accentHex}
                onSelect={(hex) => setConfig((c) => ({ ...c, accentHex: hex }))}
              />
            </div>

            <div className="space-y-1.5">
              <p className="text-[11px] font-bold tracking-wide text-slate-300">COSMETIC ACCESSORY</p>
              <div className="flex flex-wrap gap-1.5">
                {presets.accessories.map((acc) => (
                  <button
                    key={acc.id}
                    type="button"
                    onClick={() => setConfig((c) => ({ ...c, accessory: acc.id }))}
                    className={`rounded-lg border px-2.5 py-1.5 text-[11px] font-bold transition ${
                      config.accessory === acc.id
                        ? 'border-violet-400 bg-violet-500/25 text-violet-200'
                        : 'border-[#24325C] bg-[#0B1126] text-slate-300 hover:border-violet-400/50'
                    }`}
                  >
                    {acc.label}
                  </button>
                ))}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
