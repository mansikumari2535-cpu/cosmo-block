import React, { useMemo, useState } from 'react';
import { Check, Lock, Paintbrush, Search, Shield, Sparkles, X, Zap } from 'lucide-react';
import { getCharactersCatalog } from '../bridge/sharedBridge';
import {
  CUSTOM_CHARACTER_ID,
  decodeCsvList,
  decodeCustomCharacterConfig,
  type CharacterDef,
  type CommanderProfileApi,
} from '../types/cosmo';
import { CharacterPreview3D, type PreviewAnimMode } from './CharacterPreview3D';
import { CustomCharacterEditor } from './CustomCharacterEditor';

interface CharacterSelectModalProps {
  profile: CommanderProfileApi;
  onSelectCharacter: (characterId: string) => void;
  onSaveCustomCharacter: (encoded: string, selectNow: boolean) => void;
  onClose: () => void;
}

type CategoryFilter = 'ALL' | 'EXPLORERS' | 'WARRIORS' | 'TECH_ROBOTS' | 'ELEMENTAL_MAGIC' | 'COSMIC_LEGENDS';

const CATEGORY_TABS: Array<{ id: CategoryFilter; label: string }> = [
  { id: 'ALL', label: 'All (20)' },
  { id: 'EXPLORERS', label: 'Explorers' },
  { id: 'WARRIORS', label: 'Warriors' },
  { id: 'TECH_ROBOTS', label: 'Tech & Robots' },
  { id: 'ELEMENTAL_MAGIC', label: 'Elemental & Magic' },
  { id: 'COSMIC_LEGENDS', label: 'Cosmic Legends' },
];

const ANIM_MODES: Array<{ id: PreviewAnimMode; label: string }> = [
  { id: 'IDLE', label: 'Idle' },
  { id: 'WALK', label: 'Walk' },
  { id: 'RUN', label: 'Run' },
  { id: 'JUMP', label: 'Jump' },
  { id: 'INTERACT', label: 'Action' },
];

function isUnlocked(ch: CharacterDef, profile: CommanderProfileApi, unlockedList: string[]): boolean {
  if (profile.gameMode === 'CREATIVE') return true;
  if (ch.unlockedByDefault) return true;
  if (unlockedList.includes(ch.id)) return true;
  const bosses = decodeCsvList(profile.defeatedBossesCsv);
  const planets = decodeCsvList(profile.unlockedPlanetsCsv);
  switch (ch.id) {
    case 'byte':
      return profile.level >= 2 || planets.length >= 2;
    case 'zorak':
      return planets.includes('mars') || planets.includes('moon');
    case 'dr_atom':
      return profile.pickaxeUpgrade >= 1 || profile.level >= 3;
    case 'nova':
      return profile.suitUpgrade >= 1 || profile.furnaceUpgrade >= 1 || profile.level >= 4;
    case 'rex':
      return profile.weaponUpgrade >= 1 || bosses.length >= 1;
    case 'shadow':
      return profile.level >= 5 || bosses.length >= 1;
    case 'frost':
      return planets.includes('uranus') || planets.includes('neptune');
    case 'inferno':
      return planets.includes('nether') || planets.includes('venus');
    case 'skyler':
      return planets.length >= 4;
    case 'terra':
      return decodeCsvList(profile.completedMissionsCsv).length >= 3;
    case 'eclipse':
      return planets.includes('end') || bosses.includes('boss_end');
    case 'titan':
      return profile.armorUpgrade >= 2 || bosses.length >= 3;
    case 'pixel':
      return profile.level >= 6;
    case 'cipher':
      return planets.length >= 6 || profile.level >= 8;
    case 'phantom':
      return bosses.length >= 5 || decodeCsvList(profile.unlockedAchievementsCsv).includes('Verity Silenced');
    case 'zenith':
      return bosses.includes('boss_sun') || bosses.length >= 8;
    default:
      return false;
  }
}

export const CharacterSelectModal: React.FC<CharacterSelectModalProps> = ({
  profile,
  onSelectCharacter,
  onSaveCustomCharacter,
  onClose,
}) => {
  const characters = useMemo(() => getCharactersCatalog(), []);
  const unlockedList = useMemo(
    () => decodeCsvList(profile.unlockedCharactersCsv || 'alex_nova,luna_star,orion,blaze'),
    [profile.unlockedCharactersCsv]
  );

  const customCfg = useMemo(
    () => decodeCustomCharacterConfig(profile.customCharacterEncoded),
    [profile.customCharacterEncoded]
  );

  const customCharacterDef = useMemo<CharacterDef>(
    () => ({
      id: CUSTOM_CHARACTER_ID,
      number: 21,
      name: customCfg.name || 'My Hero',
      title: 'Custom Explorer',
      description: 'Your personalized 3D cosmic explorer saved to your account.',
      category: 'EXPLORERS',
      categoryLabel: 'Custom Hero',
      rarity: 'EPIC',
      rarityLabel: 'Custom',
      unlockedByDefault: true,
      unlockSummary: 'Available anytime',
      passivePerkTitle: 'Adaptive Spirit',
      passivePerkSummary: '+2 Max HP, +2 Max Oxygen, +10% XP gain.',
      activeAbilityTitle: 'Starlight Surge',
      activeAbilitySummary: 'Boosts speed & mines cosmic ore for 6s.',
      abilityCooldownSec: 12,
      hasActiveAbility: true,
      primaryHex: customCfg.shirtHex,
      secondaryHex: customCfg.pantsHex,
      accentHex: customCfg.accentHex,
      visorHex: customCfg.eyeHex,
      skinHex: customCfg.skinHex,
      hairHex: customCfg.hairHex,
      accessory: customCfg.accessory,
    }),
    [customCfg]
  );

  const initialId = profile.selectedCharacterId || characters[0]?.id || 'alex_nova';
  const [inspectedId, setInspectedId] = useState<string>(initialId);
  const [category, setCategory] = useState<CategoryFilter>('ALL');
  const [query, setQuery] = useState('');
  const [animMode, setAnimMode] = useState<PreviewAnimMode>('IDLE');
  const [showCustomEditor, setShowCustomEditor] = useState(false);

  const inspectedChar = useMemo(() => {
    if (inspectedId === CUSTOM_CHARACTER_ID) return customCharacterDef;
    return characters.find((c) => c.id === inspectedId) || characters[0];
  }, [characters, customCharacterDef, inspectedId]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return characters.filter((c) => {
      if (category !== 'ALL' && c.category !== category) return false;
      if (!q) return true;
      return (
        c.name.toLowerCase().includes(q) ||
        c.title.toLowerCase().includes(q) ||
        c.activeAbilityTitle.toLowerCase().includes(q) ||
        String(c.number) === q
      );
    });
  }, [characters, category, query]);

  const unlockedCount = useMemo(
    () => characters.filter((c) => isUnlocked(c, profile, unlockedList)).length,
    [characters, profile, unlockedList]
  );

  const inspectedIsCustom = inspectedChar?.id === CUSTOM_CHARACTER_ID;
  const inspectedUnlocked = inspectedIsCustom
    ? true
    : inspectedChar
    ? isUnlocked(inspectedChar, profile, unlockedList)
    : false;
  const isCurrentActive = inspectedChar?.id === (profile.selectedCharacterId || 'alex_nova');

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-2.5 sm:p-5 backdrop-blur-sm"
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="flex max-h-[92dvh] w-full max-w-5xl flex-col overflow-hidden rounded-2xl border border-[#24325C] bg-[#0B1126] shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-[#24325C] bg-[#0F1733] px-4 py-3">
          <div>
            <h2 className="text-base font-extrabold tracking-wide text-cyan-400 sm:text-lg">
              COSMO BLOCK CHARACTERS ({unlockedCount} / {characters.length} + CUSTOM)
            </h2>
            <p className="text-[11px] text-slate-400">
              20 original voxel heroes plus Create Your Own 3D Character saved to your account
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close character selection"
            className="flex h-10 w-10 items-center justify-center rounded-xl text-slate-300 hover:bg-white/10 hover:text-white"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="cosmo-scroll grid flex-1 grid-cols-1 gap-4 overflow-y-auto p-4 lg:grid-cols-12">
          {/* Left 3D Preview + Details */}
          {inspectedChar && (
            <div className="flex flex-col gap-3 rounded-2xl border border-[#24325C] bg-[#111A36] p-3.5 lg:col-span-5">
              <div className="flex items-center justify-between gap-2">
                <div>
                  <span className="text-[10px] font-bold tracking-wider text-cyan-300">
                    {inspectedIsCustom ? 'CUSTOM AVATAR' : `#${inspectedChar.number}`} •{' '}
                    {inspectedChar.categoryLabel.toUpperCase()}
                  </span>
                  <h3 className="text-lg font-black text-white">
                    {inspectedChar.name}{' '}
                    <span className="text-sm font-semibold text-amber-300">- {inspectedChar.title}</span>
                  </h3>
                </div>
                <span
                  className="rounded-lg border px-2 py-0.5 text-[10px] font-extrabold"
                  style={{
                    borderColor: inspectedChar.accentHex,
                    color: inspectedChar.accentHex,
                    backgroundColor: 'rgba(5, 8, 22, 0.65)',
                  }}
                >
                  {inspectedChar.rarityLabel.toUpperCase()}
                </span>
              </div>

              <CharacterPreview3D
                character={inspectedChar}
                animMode={animMode}
                customEncoded={inspectedIsCustom ? profile.customCharacterEncoded || '' : ''}
                className="h-56 w-full sm:h-64"
              />

              {/* Animation Mode Switcher */}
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

              <p className="text-xs leading-relaxed text-slate-300">{inspectedChar.description}</p>

              {/* Ability Card */}
              <div className="rounded-xl border border-cyan-500/30 bg-[#0B1126] p-3">
                <div className="flex items-center justify-between gap-2">
                  <span className="flex items-center gap-1.5 text-xs font-extrabold text-cyan-300">
                    {inspectedChar.hasActiveAbility ? (
                      <Zap className="h-4 w-4 text-amber-400" />
                    ) : (
                      <Shield className="h-4 w-4 text-emerald-400" />
                    )}
                    {inspectedChar.activeAbilityTitle}
                  </span>
                  <span className="rounded bg-white/10 px-1.5 py-0.5 text-[9px] font-bold text-slate-200">
                    {inspectedChar.hasActiveAbility
                      ? `ACTIVE (${inspectedChar.abilityCooldownSec}s CD • [K])`
                      : 'PASSIVE TRAIT'}
                  </span>
                </div>
                <p className="mt-1 text-xs text-slate-300">{inspectedChar.activeAbilitySummary}</p>
              </div>

              {/* Unlock & Action CTA */}
              {!inspectedUnlocked ? (
                <div className="flex items-center justify-between gap-2 rounded-xl border border-amber-400/40 bg-amber-950/30 px-3 py-2.5 text-xs">
                  <span className="flex items-center gap-1.5 font-semibold text-amber-200">
                    <Lock className="h-4 w-4 text-amber-400" />
                    Unlock: {inspectedChar.unlockSummary}
                  </span>
                </div>
              ) : (
                <div className="flex flex-wrap gap-2">
                  {inspectedIsCustom && (
                    <button
                      type="button"
                      data-testid="edit_custom_character_button"
                      onClick={() => setShowCustomEditor(true)}
                      className="flex h-12 items-center justify-center gap-1.5 rounded-xl border border-violet-400/70 bg-violet-500/20 px-4 text-xs font-extrabold text-violet-200 hover:bg-violet-500/30"
                    >
                      <Paintbrush className="h-4 w-4" /> Edit Character
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={() => {
                      onSelectCharacter(inspectedChar.id);
                      onClose();
                    }}
                    data-testid={`select_character_${inspectedChar.id}`}
                    className={`flex h-12 flex-1 items-center justify-center gap-2 rounded-xl font-extrabold tracking-wide transition ${
                      isCurrentActive
                        ? 'border border-emerald-400 bg-emerald-500/20 text-emerald-200'
                        : 'bg-cyan-400 text-[#050816] hover:bg-cyan-300'
                    }`}
                  >
                    {isCurrentActive ? (
                      <>
                        <Check className="h-5 w-5" /> CURRENTLY EQUIPPED
                      </>
                    ) : (
                      <>
                        <Sparkles className="h-5 w-5" /> SELECT {inspectedChar.name.toUpperCase()}
                      </>
                    )}
                  </button>
                </div>
              )}
            </div>
          )}

          {/* Right Roster Grid */}
          <div className="flex flex-col gap-3 lg:col-span-7">
            {/* Create Your Own Character Banner */}
            <div className="flex flex-wrap items-center justify-between gap-2.5 rounded-xl border border-violet-400/55 bg-gradient-to-r from-[#181A3D] to-[#111A36] p-3">
              <div
                onClick={() => setInspectedId(CUSTOM_CHARACTER_ID)}
                role="button"
                tabIndex={0}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') setInspectedId(CUSTOM_CHARACTER_ID);
                }}
                data-testid="character_card_custom_player"
                className="flex min-w-0 flex-1 cursor-pointer items-center gap-3"
              >
                <div
                  className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border-2 text-xs font-black text-white shadow"
                  style={{
                    background: `linear-gradient(135deg, ${customCfg.shirtHex}, ${customCfg.pantsHex})`,
                    borderColor: customCfg.accentHex,
                  }}
                >
                  <Paintbrush className="h-4 w-4" />
                </div>
                <div className="min-w-0">
                  <div className="flex items-center gap-2">
                    <p className="truncate text-xs font-extrabold text-white">
                      {profile.customCharacterEncoded ? `${customCfg.name} (Custom)` : 'Create Your Own Character'}
                    </p>
                    {profile.selectedCharacterId === CUSTOM_CHARACTER_ID && (
                      <span className="rounded bg-emerald-500/25 px-1.5 py-0.5 text-[9px] font-extrabold text-emerald-300">
                        ACTIVE
                      </span>
                    )}
                  </div>
                  <p className="truncate text-[11px] text-slate-300">
                    Customize skin, hair, eyes, clothing & accessories with live 3D preview
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-1.5">
                <button
                  type="button"
                  data-testid="create_own_character_button"
                  onClick={() => {
                    setInspectedId(CUSTOM_CHARACTER_ID);
                    setShowCustomEditor(true);
                  }}
                  className="flex h-10 items-center gap-1.5 rounded-xl bg-violet-500 px-3.5 text-xs font-extrabold text-white hover:bg-violet-400"
                >
                  <Paintbrush className="h-3.5 w-3.5" />
                  {profile.customCharacterEncoded ? 'Edit Character' : 'Create Character'}
                </button>
              </div>
            </div>

            <div className="flex flex-wrap items-center gap-2">
              <div className="relative min-w-[200px] flex-1">
                <Search className="pointer-events-none absolute top-3 left-3 h-4 w-4 text-cyan-400" />
                <input
                  type="text"
                  value={query}
                  onChange={(e) => setQuery(e.target.value)}
                  placeholder="Search characters by name, title, or ability..."
                  className="h-10 w-full rounded-xl border border-[#24325C] bg-[#111A36] pr-3 pl-9 text-xs text-white outline-none focus:border-cyan-400"
                />
              </div>
            </div>

            <div className="flex flex-wrap gap-1.5">
              {CATEGORY_TABS.map((t) => (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => setCategory(t.id)}
                  className={`rounded-lg border px-2.5 py-1 text-[11px] font-bold transition ${
                    category === t.id
                      ? 'border-cyan-400 bg-cyan-500/20 text-cyan-200'
                      : 'border-[#24325C] bg-[#111A36] text-slate-300 hover:border-cyan-400/50'
                  }`}
                >
                  {t.label}
                </button>
              ))}
            </div>

            <div className="grid grid-cols-2 gap-2 sm:grid-cols-4">
              {filtered.map((ch) => {
                const unlocked = isUnlocked(ch, profile, unlockedList);
                const selected = (profile.selectedCharacterId || 'alex_nova') === ch.id;
                const inspected = inspectedId === ch.id;
                return (
                  <button
                    key={ch.id}
                    type="button"
                    onClick={() => setInspectedId(ch.id)}
                    data-testid={`character_card_${ch.id}`}
                    className={`relative flex flex-col items-start rounded-xl border p-2.5 text-left transition ${
                      inspected
                        ? 'border-2 border-cyan-400 bg-[#18244A]'
                        : selected
                        ? 'border-emerald-400/70 bg-[#111A36]'
                        : 'border-[#24325C] bg-[#111A36] hover:border-cyan-400/60'
                    } ${!unlocked ? 'opacity-70' : ''}`}
                  >
                    <div className="flex w-full items-center justify-between gap-1">
                      <div
                        className="flex h-8 w-8 items-center justify-center rounded-lg border text-xs font-black text-white shadow"
                        style={{
                          background: `linear-gradient(135deg, ${ch.primaryHex}, ${ch.secondaryHex})`,
                          borderColor: ch.accentHex,
                        }}
                      >
                        {ch.number}
                      </div>
                      {!unlocked ? (
                        <Lock className="h-3.5 w-3.5 text-amber-400" />
                      ) : selected ? (
                        <span className="rounded bg-emerald-500/25 px-1.5 py-0.5 text-[9px] font-extrabold text-emerald-300">
                          ACTIVE
                        </span>
                      ) : null}
                    </div>
                    <p className="mt-2 truncate text-xs font-extrabold text-white">{ch.name}</p>
                    <p className="truncate text-[10px] font-medium text-slate-400">{ch.title}</p>
                    <div className="mt-1.5 flex w-full items-center gap-1">
                      <span className="h-1.5 w-3 rounded-full" style={{ backgroundColor: ch.primaryHex }} />
                      <span className="h-1.5 w-3 rounded-full" style={{ backgroundColor: ch.accentHex }} />
                      <span className="ml-auto text-[9px] font-bold text-slate-400">{ch.rarityLabel}</span>
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      </div>

      {showCustomEditor && (
        <CustomCharacterEditor
          initialEncoded={profile.customCharacterEncoded}
          onSave={(encoded, selectNow) => {
            onSaveCustomCharacter(encoded, selectNow);
            setInspectedId(CUSTOM_CHARACTER_ID);
          }}
          onClose={() => setShowCustomEditor(false)}
        />
      )}
    </div>
  );
};
