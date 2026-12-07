import React, { useMemo, useState } from 'react';
import { WebGameSession } from 'cosmo-shared';
import {
  ArrowDownToLine,
  Backpack,
  Bug,
  Camera,
  CheckCircle2,
  Crosshair,
  Feather,
  Flame,
  Gauge,
  Ghost,
  Lock,
  LogOut,
  Map as MapIcon,
  MessageSquare,
  Rocket,
  ScrollText,
  Search,
  Settings,
  Shield,
  Sparkles,
  Swords,
  Users,
  Volume2,
  Wind,
  X,
  Zap,
} from 'lucide-react';
import { getCharactersCatalog, getSharedCatalog } from '../bridge/sharedBridge';
import {
  decodeCsvList,
  decodeSlotsString,
  type CatalogItem,
  type CommanderProfileApi,
  type HudSnapshot,
  type InventorySlot,
} from '../types/cosmo';
import { CharacterSelectModal } from './CharacterSelectModal';
import { ItemIcon } from './ItemIcon';
import { SettingsModal } from './SettingsAboutModal';

type InvCategoryFilter = 'ALL' | 'WEAPONS' | 'THROWABLES' | 'TOOLS' | 'BLOCKS' | 'SPECIAL' | 'GEAR_FOOD';

const INV_FILTERS: Array<{ id: InvCategoryFilter; label: string }> = [
  { id: 'ALL', label: 'All' },
  { id: 'WEAPONS', label: 'Weapons' },
  { id: 'THROWABLES', label: 'Throwable Items' },
  { id: 'TOOLS', label: 'Tools' },
  { id: 'BLOCKS', label: 'Blocks' },
  { id: 'SPECIAL', label: 'Special Items' },
  { id: 'GEAR_FOOD', label: 'Armor & Food' },
];

function matchesInvCategoryFilter(item: CatalogItem | null | undefined, filter: InvCategoryFilter): boolean {
  if (filter === 'ALL') return true;
  if (!item) return false;
  switch (filter) {
    case 'WEAPONS':
      return item.category === 'WEAPON';
    case 'THROWABLES':
      return item.category === 'THROWABLE' || Boolean(item.isThrowable);
    case 'TOOLS':
      return item.category === 'TOOL';
    case 'BLOCKS':
      return item.category === 'BLOCK';
    case 'SPECIAL':
      return item.category === 'SPECIAL' || item.category === 'TECH' || item.category === 'SUIT';
    case 'GEAR_FOOD':
      return item.category === 'ARMOR' || item.category === 'FOOD' || item.category === 'MATERIAL';
    default:
      return true;
  }
}

export type ActiveModalType =
  | 'NONE'
  | 'INVENTORY'
  | 'CRAFTING_TABLE'
  | 'FURNACE'
  | 'UPGRADE_FORGE'
  | 'PLANETS'
  | 'COSMIC_BEASTS'
  | 'CHEST'
  | 'MISSIONS'
  | 'CHARACTERS'
  | 'SETTINGS'
  | 'PAUSE';

interface ModalProps {
  modal: ActiveModalType;
  profile: CommanderProfileApi;
  hud: HudSnapshot;
  session: WebGameSession;
  debugEnabled: boolean;
  minimapEnabled: boolean;
  chatLogEnabled: boolean;
  onClose: () => void;
  onOpenModal: (next: ActiveModalType) => void;
  onOpenChat: () => void;
  onDropHeld: () => void;
  onToggleFly: () => void;
  onToggleFast: () => void;
  onToggleNoclip: () => void;
  onToggleDebug: () => void;
  onCycleRange: () => void;
  onToggleMinimap: () => void;
  onToggleChatLog: () => void;
  onTravelPlanet: (planetId: string) => void;
  onSaveAndMenu: () => void;
  onLogout: () => void;
}

const Shell: React.FC<{
  title: string;
  accentClass?: string;
  maxWidth?: string;
  variant?: 'default' | 'minetest';
  onClose: () => void;
  children: React.ReactNode;
}> = ({
  title,
  accentClass = 'text-cyan-400 border-cyan-400/40',
  maxWidth = 'max-w-3xl',
  variant = 'default',
  onClose,
  children,
}) => {
  const isMinetest = variant === 'minetest';
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/72 p-2.5 sm:p-5 backdrop-blur-[2px]"
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div
        className={
          isMinetest
            ? `flex max-h-[92dvh] w-full ${maxWidth} flex-col rounded-sm border-2 border-t-[#5c6270] border-l-[#5c6270] border-r-[#090a0d] border-b-[#090a0d] bg-[#1e2128]/95 shadow-2xl`
            : `flex max-h-[90dvh] w-full ${maxWidth} flex-col rounded-2xl border bg-[#0B1126] shadow-2xl ${
                accentClass.split(' ').find((c) => c.startsWith('border-')) || 'border-[#24325C]'
              }`
        }
      >
        <div
          className={
            isMinetest
              ? 'flex items-center justify-between border-b border-[#0c0d10] bg-[#15181e]/90 px-3.5 py-2.5'
              : 'flex items-center justify-between border-b border-[#24325C] px-4 py-3'
          }
        >
          <h2
            className={
              isMinetest
                ? 'text-xs sm:text-sm font-bold tracking-wider text-slate-100 uppercase'
                : `text-sm sm:text-base font-extrabold tracking-wide ${
                    accentClass.split(' ').find((c) => c.startsWith('text-')) || 'text-cyan-400'
                  }`
            }
          >
            {title}
          </h2>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close modal"
            className={
              isMinetest
                ? 'flex h-9 w-9 items-center justify-center rounded-sm border border-[#454a57] bg-[#2b303a] text-slate-200 hover:bg-[#3a404d] hover:text-white'
                : 'flex h-10 w-10 items-center justify-center rounded-xl text-slate-400 transition hover:bg-white/10 hover:text-white'
            }
          >
            <X className="h-4 w-4 sm:h-5 sm:w-5" />
          </button>
        </div>
        <div className={`cosmo-scroll flex-1 overflow-y-auto ${isMinetest ? 'p-3 sm:p-4' : 'p-4'}`}>{children}</div>
      </div>
    </div>
  );
};

function countItemInSlots(slots: InventorySlot[], itemId: string): number {
  return slots.reduce((sum, s) => (s.itemId === itemId ? sum + s.count : sum), 0);
}

// Minetest bevelled dark slot styling
const MT_SLOT_BASE =
  'relative flex aspect-square flex-col items-center justify-center rounded-[2px] border-2 p-0.5 transition-colors select-none';
const MT_SLOT_IDLE =
  'border-t-[#0c0d10] border-l-[#0c0d10] border-b-[#555a66] border-r-[#555a66] bg-[#2a2e37] hover:bg-[#343944]';
const MT_SLOT_SELECTED = 'border-white bg-[#444c5c] shadow-[inset_0_0_0_1px_#ffffff]';

export const GameModals: React.FC<ModalProps> = ({
  modal,
  profile,
  hud,
  session,
  debugEnabled,
  minimapEnabled,
  chatLogEnabled,
  onClose,
  onOpenModal,
  onOpenChat,
  onDropHeld,
  onToggleFly,
  onToggleFast,
  onToggleNoclip,
  onToggleDebug,
  onCycleRange,
  onToggleMinimap,
  onToggleChatLog,
  onTravelPlanet,
  onSaveAndMenu,
  onLogout,
}) => {
  const catalog = useMemo(() => getSharedCatalog(), []);
  const itemById = useMemo(
    () => new Map(catalog.items.map((item) => [item.id, item])),
    [catalog.items]
  );

  const slots = useMemo(() => decodeSlotsString(profile.slotsEncoded, 36), [profile.slotsEncoded]);
  const chestSlots = useMemo(() => decodeSlotsString(profile.chestEncoded, 27), [profile.chestEncoded]);
  const furnaceIn = useMemo(() => decodeSlotsString(profile.furnaceInEncoded, 1)[0], [profile.furnaceInEncoded]);
  const furnaceFuel = useMemo(() => decodeSlotsString(profile.furnaceFuelEncoded, 1)[0], [profile.furnaceFuelEncoded]);
  const furnaceOut = useMemo(() => decodeSlotsString(profile.furnaceOutEncoded, 1)[0], [profile.furnaceOutEncoded]);
  const unlockedPlanets = useMemo(() => decodeCsvList(profile.unlockedPlanetsCsv), [profile.unlockedPlanetsCsv]);
  const defeatedBosses = useMemo(() => decodeCsvList(profile.defeatedBossesCsv), [profile.defeatedBossesCsv]);
  const completedMissions = useMemo(() => decodeCsvList(profile.completedMissionsCsv), [profile.completedMissionsCsv]);
  const unlockedAchievements = useMemo(
    () => decodeCsvList(profile.unlockedAchievementsCsv),
    [profile.unlockedAchievementsCsv]
  );

  const isCreative = profile.gameMode === 'CREATIVE';

  const [selectedSlot, setSelectedSlot] = useState<number | null>(null);
  const [invTab, setInvTab] = useState<'BACKPACK' | 'GEAR' | 'CRAFT' | 'CREATIVE'>('BACKPACK');
  const [invCatFilter, setInvCatFilter] = useState<InvCategoryFilter>('ALL');
  const [creativeCatFilter, setCreativeCatFilter] = useState<InvCategoryFilter>('ALL');
  const [creativeQuery, setCreativeQuery] = useState('');
  const [recipeQuery, setRecipeQuery] = useState('');
  const [recipeCategory, setRecipeCategory] = useState<string>('ALL');
  const [pocketGrid, setPocketGrid] = useState<string[]>(['', '', '', '']);
  const [tableGrid, setTableGrid] = useState<string[]>(['', '', '', '', '', '', '', '', '']);
  const [pickerItem, setPickerItem] = useState<string>('');

  if (modal === 'NONE') return null;

  if (modal === 'CHARACTERS') {
    return (
      <CharacterSelectModal
        profile={profile}
        onSelectCharacter={(cid) => {
          session.selectCharacter(cid);
        }}
        onSaveCustomCharacter={(encoded, selectNow) => {
          session.saveCustomCharacter(encoded, selectNow);
        }}
        onClose={onClose}
      />
    );
  }

  if (modal === 'SETTINGS') {
    return (
      <SettingsModal
        profile={profile}
        onSave={(s) => {
          session.updateSettings(
            s.graphicsQuality,
            s.musicVolume,
            s.sfxVolume,
            s.lookSensitivity,
            s.touchControlsEnabled,
            s.thirdPersonCamera
          );
        }}
        onClose={onClose}
      />
    );
  }

  if (modal === 'INVENTORY') {
    const suits = catalog.items.filter((i) => i.category === 'SUIT');
    const creativeItems = catalog.items.filter(
      (i) =>
        matchesInvCategoryFilter(i, creativeCatFilter) &&
        (!creativeQuery.trim() ||
          i.name.toLowerCase().includes(creativeQuery.toLowerCase()) ||
          i.id.toLowerCase().includes(creativeQuery.toLowerCase()))
    );
    const pocketMatchId = session.matchGridRecipeId(pocketGrid, 2);
    const pocketRecipe = catalog.recipes.find((r) => r.id === pocketMatchId);
    const craft2x2Recipes = catalog.recipes.filter((r) => r.gridSize <= 2);

    const handleSlotClick = (idx: number) => {
      if (selectedSlot === null) {
        if (slots[idx].itemId) setSelectedSlot(idx);
        return;
      }
      if (selectedSlot === idx) {
        setSelectedSlot(null);
        return;
      }
      session.swapOrMergeSlots(selectedSlot, idx);
      setSelectedSlot(null);
    };

    const selectedObj = selectedSlot !== null ? slots[selectedSlot] : null;
    const selectedItemDef = selectedObj?.itemId ? itemById.get(selectedObj.itemId) : null;

    return (
      <Shell title="Inventory" variant="minetest" maxWidth="max-w-3xl" onClose={onClose}>
        <div className="mb-3 flex flex-wrap gap-1.5 border-b border-[#0e1014] pb-2.5">
          {(['BACKPACK', 'GEAR', 'CRAFT', ...(isCreative ? (['CREATIVE'] as const) : [])] as const).map((tab) => (
            <button
              key={tab}
              type="button"
              onClick={() => setInvTab(tab)}
              className={`rounded-sm border px-3 py-1.5 text-xs font-bold tracking-wide transition ${
                invTab === tab
                  ? 'border-white bg-[#485060] text-white'
                  : 'border-[#3a3f4b] bg-[#262a33] text-slate-300 hover:bg-[#313642]'
              }`}
            >
              {tab === 'BACKPACK'
                ? 'INVENTORY'
                : tab === 'GEAR'
                ? 'ARMOR & SUIT'
                : tab === 'CRAFT'
                ? '2×2 CRAFTING'
                : 'CREATIVE PALETTE'}
            </button>
          ))}
        </div>

        {invTab === 'BACKPACK' && (
          <div className="space-y-3">
            {/* Category Filter Pills (Weapons, Throwable Items, Tools, Blocks, Special Items) */}
            <div className="flex flex-wrap gap-1">
              {INV_FILTERS.map((f) => (
                <button
                  key={f.id}
                  type="button"
                  onClick={() => setInvCatFilter(f.id)}
                  className={`rounded-sm border px-2 py-1 text-[10px] font-bold transition ${
                    invCatFilter === f.id
                      ? 'border-cyan-300 bg-cyan-500/25 text-cyan-200'
                      : 'border-[#3a3f4b] bg-[#242831] text-slate-300 hover:bg-[#313643]'
                  }`}
                >
                  {f.label}
                </button>
              ))}
            </div>

            {/* Selected slot info & Minetest actions bar */}
            <div className="flex flex-wrap items-center justify-between gap-2 rounded-sm border border-[#101217] bg-[#16191f] px-3 py-2 text-xs">
              <div className="flex flex-col">
                <span className="text-slate-200">
                  {selectedItemDef
                    ? `${selectedItemDef.name} (×${selectedObj?.count}) — Tap another slot to move/stack`
                    : 'Tap an item slot to select, then tap a destination slot to move or stack.'}
                </span>
                {selectedItemDef && (
                  <span className="text-[10px] font-semibold text-cyan-300">
                    {selectedItemDef.magazineSize && selectedItemDef.magazineSize > 0
                      ? `Blaster • DMG ${selectedItemDef.attackDamage} • Clip ${selectedItemDef.magazineSize} (${
                          itemById.get(selectedItemDef.ammoItemId || '')?.name || selectedItemDef.ammoItemId
                        })`
                      : selectedItemDef.isThrowable
                      ? `Throwable Item • DMG ${selectedItemDef.attackDamage} • Arc Throw & Bounce`
                      : selectedItemDef.category === 'WEAPON'
                      ? `Weapon • DMG ${selectedItemDef.attackDamage} + Arcade Knockback`
                      : selectedItemDef.id === 'MED_SPRAY'
                      ? 'Special Item • Insta-Heal (+10 HP, +4 Hunger)'
                      : `${selectedItemDef.category} • Max Stack ${selectedItemDef.maxStack}`}
                  </span>
                )}
              </div>
              <div className="flex flex-wrap gap-1.5">
                {selectedSlot !== null && selectedObj?.itemId && (
                  <>
                    <button
                      type="button"
                      onClick={() => {
                        session.moveSlotToHotbar(selectedSlot);
                        setSelectedSlot(null);
                      }}
                      className="rounded-sm border border-[#566074] bg-[#2e3440] px-2.5 py-1 text-[11px] font-bold text-white hover:bg-[#3b4252]"
                    >
                      To Hotbar
                    </button>
                    {(selectedObj.count || 0) > 1 && (
                      <button
                        type="button"
                        onClick={() => {
                          session.splitStackHalf(selectedSlot);
                          setSelectedSlot(null);
                        }}
                        className="rounded-sm border border-[#566074] bg-[#2e3440] px-2.5 py-1 text-[11px] font-bold text-slate-100 hover:bg-[#3b4252]"
                      >
                        Split Half
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => {
                        session.discardSlot(selectedSlot, false);
                        if ((selectedObj.count || 0) <= 1) setSelectedSlot(null);
                      }}
                      className="rounded-sm border border-amber-400/50 bg-amber-950/50 px-2.5 py-1 text-[11px] font-bold text-amber-200 hover:bg-amber-900/60"
                    >
                      Drop 1
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        session.discardSlot(selectedSlot, true);
                        setSelectedSlot(null);
                      }}
                      className="rounded-sm border border-rose-400/50 bg-rose-950/50 px-2.5 py-1 text-[11px] font-bold text-rose-200 hover:bg-rose-900/60"
                    >
                      Drop Stack
                    </button>
                    {selectedItemDef?.armorSlot && (
                      <button
                        type="button"
                        onClick={() => {
                          session.equipArmorFromSlot(selectedSlot);
                          setSelectedSlot(null);
                        }}
                        className="rounded-sm border border-emerald-400/50 bg-emerald-950/50 px-2.5 py-1 text-[11px] font-bold text-emerald-200 hover:bg-emerald-900/60"
                      >
                        Equip Armor
                      </button>
                    )}
                    {selectedItemDef?.category === 'SUIT' && (
                      <button
                        type="button"
                        onClick={() => {
                          session.equipSuit(selectedItemDef.id);
                          setSelectedSlot(null);
                        }}
                        className="rounded-sm border border-cyan-400/50 bg-cyan-950/50 px-2.5 py-1 text-[11px] font-bold text-cyan-200 hover:bg-cyan-900/60"
                      >
                        Equip Suit
                      </button>
                    )}
                  </>
                )}
                <button
                  type="button"
                  onClick={() => session.consolidateInventory()}
                  className="rounded-sm border border-[#555b68] bg-[#282d37] px-2.5 py-1 text-[11px] font-bold text-slate-200 hover:bg-[#363c49]"
                >
                  Sort & Pack
                </button>
              </div>
            </div>

            {/* 9x3 Main Inventory Grid (Minetest formspec style) */}
            <div className="rounded-sm border border-[#101217] bg-[#16191f] p-2">
              <div className="grid grid-cols-9 gap-1 sm:gap-1.5">
                {slots.slice(9, 36).map((slot, offset) => {
                  const idx = offset + 9;
                  const item = slot.itemId ? itemById.get(slot.itemId) : null;
                  const selected = selectedSlot === idx;
                  const highlighted = invCatFilter === 'ALL' || (slot.itemId ? matchesInvCategoryFilter(item, invCatFilter) : false);
                  const dimmed = invCatFilter !== 'ALL' && !highlighted;
                  return (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => handleSlotClick(idx)}
                      title={item ? `${item.name} ×${slot.count}` : 'Empty'}
                      className={`${MT_SLOT_BASE} ${selected ? MT_SLOT_SELECTED : MT_SLOT_IDLE} ${
                        dimmed ? 'opacity-25' : invCatFilter !== 'ALL' && highlighted ? 'ring-1 ring-cyan-400/70' : ''
                      }`}
                    >
                      {slot.itemId && <ItemIcon itemId={slot.itemId} className="h-6 w-6 sm:h-8 sm:w-8" />}
                      {slot.count > 1 && (
                        <span className="pointer-events-none absolute right-0.5 bottom-0 text-[10px] sm:text-[11px] font-bold leading-none text-white drop-shadow-[0_1px_1px_#000]">
                          {slot.count}
                        </span>
                      )}
                    </button>
                  );
                })}
              </div>

              {/* Divider matching Minetest inventory between backpack & hotbar */}
              <div className="my-2 border-t border-[#404552]" />

              {/* 9x1 Hotbar Row */}
              <div className="grid grid-cols-9 gap-1 sm:gap-1.5">
                {slots.slice(0, 9).map((slot, idx) => {
                  const item = slot.itemId ? itemById.get(slot.itemId) : null;
                  const selected = selectedSlot === idx;
                  const highlighted = invCatFilter === 'ALL' || (slot.itemId ? matchesInvCategoryFilter(item, invCatFilter) : false);
                  const dimmed = invCatFilter !== 'ALL' && !highlighted;
                  return (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => handleSlotClick(idx)}
                      title={item ? `${item.name} ×${slot.count}` : `Hotbar ${idx + 1}`}
                      className={`${MT_SLOT_BASE} ${
                        selected
                          ? MT_SLOT_SELECTED
                          : 'border-t-[#0c0d10] border-l-[#0c0d10] border-b-[#666d7a] border-r-[#666d7a] bg-[#303540] hover:bg-[#3b414f]'
                      } ${dimmed ? 'opacity-25' : invCatFilter !== 'ALL' && highlighted ? 'ring-1 ring-cyan-400/70' : ''}`}
                    >
                      {slot.itemId && <ItemIcon itemId={slot.itemId} className="h-6 w-6 sm:h-8 sm:w-8" />}
                      {slot.count > 1 && (
                        <span className="pointer-events-none absolute right-0.5 bottom-0 text-[10px] sm:text-[11px] font-bold leading-none text-white drop-shadow-[0_1px_1px_#000]">
                          {slot.count}
                        </span>
                      )}
                    </button>
                  );
                })}
              </div>
            </div>
          </div>
        )}

        {invTab === 'GEAR' && (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div className="space-y-2 rounded-sm border border-[#101217] bg-[#16191f] p-3">
              <h3 className="flex items-center gap-2 text-xs font-bold tracking-wider text-slate-200">
                <Shield className="h-4 w-4 text-white" /> EQUIPPED ARMOR (DEFENSE {profile.armorPoints ?? 0}/30)
              </h3>
              {(
                [
                  ['HELMET', profile.helmetId],
                  ['CHESTPLATE', profile.chestplateId],
                  ['LEGGINGS', profile.leggingsId],
                  ['BOOTS', profile.bootsId],
                ] as const
              ).map(([slotName, equippedId]) => {
                const def = equippedId ? itemById.get(equippedId) : null;
                return (
                  <div
                    key={slotName}
                    className="flex items-center justify-between rounded-sm border border-[#2d323d] bg-[#242831] px-3 py-2"
                  >
                    <div className="flex items-center gap-2.5">
                      {equippedId ? (
                        <ItemIcon itemId={equippedId} className="h-7 w-7" />
                      ) : (
                        <div className="flex h-7 w-7 items-center justify-center rounded-sm border border-[#0c0d10] bg-[#1c2028] text-[10px] text-slate-500">
                          —
                        </div>
                      )}
                      <div>
                        <p className="text-[10px] font-bold text-slate-400">{slotName}</p>
                        <p className="text-xs font-semibold text-white">{def?.name || 'Empty Slot'}</p>
                      </div>
                    </div>
                    {equippedId && (
                      <button
                        type="button"
                        onClick={() => session.unequipArmor(slotName)}
                        className="rounded-sm border border-slate-500 bg-[#323846] px-2.5 py-1 text-[11px] font-bold text-slate-100 hover:border-rose-400 hover:text-rose-200"
                      >
                        Unequip
                      </button>
                    )}
                  </div>
                );
              })}
            </div>

            <div className="space-y-2 rounded-sm border border-[#101217] bg-[#16191f] p-3">
              <h3 className="flex items-center gap-2 text-xs font-bold tracking-wider text-slate-200">
                <Wind className="h-4 w-4 text-white" /> SPACE SUITS & SURVIVAL TIERS
              </h3>
              {suits.map((suit) => {
                const isEquipped = profile.equippedSuitId === suit.id;
                const owned = isCreative || isEquipped || countItemInSlots(slots, suit.id) > 0;
                return (
                  <div
                    key={suit.id}
                    className={`flex items-center justify-between rounded-sm border p-2.5 ${
                      isEquipped ? 'border-white bg-[#323846]' : 'border-[#2d323d] bg-[#242831]'
                    }`}
                  >
                    <div className="flex items-center gap-2.5">
                      <ItemIcon itemId={suit.id} className="h-7 w-7" />
                      <div>
                        <p className="text-xs font-bold text-white">{suit.name}</p>
                        <p className="text-[10px] text-slate-300">
                          Tier {suit.suitTier} • +{suit.suitMaxHpBonus} Max HP
                        </p>
                      </div>
                    </div>
                    {isEquipped ? (
                      <span className="rounded-sm bg-white/15 px-2.5 py-1 text-[10px] font-bold text-white">
                        EQUIPPED
                      </span>
                    ) : owned ? (
                      <button
                        type="button"
                        onClick={() => session.equipSuit(suit.id)}
                        className="rounded-sm border border-white/60 bg-[#3a4152] px-3 py-1 text-[11px] font-bold text-white hover:bg-[#495266]"
                      >
                        Equip
                      </button>
                    ) : (
                      <span className="text-[10px] font-semibold text-slate-400">Craft in 3×3</span>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {invTab === 'CRAFT' && (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div className="rounded-sm border border-[#101217] bg-[#16191f] p-3">
              <div className="mb-2 flex items-center justify-between">
                <h3 className="text-xs font-bold text-slate-200">2×2 POCKET CRAFTING</h3>
                <button
                  type="button"
                  onClick={() => setPocketGrid(['', '', '', ''])}
                  className="text-xs text-slate-300 hover:text-white"
                >
                  Clear Grid
                </button>
              </div>
              <div className="flex items-center gap-4">
                <div className="grid grid-cols-2 gap-1.5">
                  {pocketGrid.map((cellId, idx) => (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => {
                        const next = [...pocketGrid];
                        if (cellId) next[idx] = '';
                        else if (pickerItem) next[idx] = pickerItem;
                        setPocketGrid(next);
                      }}
                      className={`h-14 w-14 ${MT_SLOT_BASE} ${MT_SLOT_IDLE}`}
                    >
                      {cellId && <ItemIcon itemId={cellId} className="h-9 w-9" />}
                    </button>
                  ))}
                </div>
                <span className="text-xl font-bold text-slate-300">→</span>
                <button
                  type="button"
                  disabled={!pocketRecipe}
                  onClick={() => {
                    if (session.craftFromGrid(pocketGrid, 2)) {
                      setPocketGrid(['', '', '', '']);
                    }
                  }}
                  className={`flex h-16 w-16 flex-col items-center justify-center rounded-sm border-2 ${
                    pocketRecipe
                      ? 'border-white bg-[#394252] hover:bg-[#485266]'
                      : 'border-[#0c0d10] bg-[#232730] opacity-55'
                  }`}
                >
                  {pocketRecipe && (
                    <>
                      <ItemIcon itemId={pocketRecipe.resultItemId} className="h-9 w-9" />
                      <span className="text-[10px] font-bold text-white">
                        ×{pocketRecipe.resultCount}
                      </span>
                    </>
                  )}
                </button>
              </div>
              <p className="mt-3 text-[11px] font-bold text-slate-300">TAP MATERIAL TO STAMP INTO GRID:</p>
              <div className="mt-1.5 flex flex-wrap gap-1.5">
                {slots
                  .filter((s) => s.itemId)
                  .reduce<string[]>((acc, s) => (acc.includes(s.itemId) ? acc : [...acc, s.itemId]), [])
                  .slice(0, 14)
                  .map((id) => (
                    <button
                      key={id}
                      type="button"
                      onClick={() => setPickerItem(id)}
                      className={`flex items-center gap-1 rounded-sm border px-2 py-1 text-[11px] ${
                        pickerItem === id
                          ? 'border-white bg-[#444c5c] text-white'
                          : 'border-[#393e4a] bg-[#242831] text-slate-200'
                      }`}
                    >
                      <ItemIcon itemId={id} className="h-5 w-5" />
                      <span>{itemById.get(id)?.name}</span>
                    </button>
                  ))}
              </div>
            </div>

            <div className="space-y-2">
              <p className="text-xs font-bold text-slate-300">QUICK 2×2 RECIPES</p>
              <div className="cosmo-scroll max-h-72 space-y-1.5 overflow-y-auto pr-1">
                {craft2x2Recipes.map((r) => {
                  const res = itemById.get(r.resultItemId);
                  const canCraft =
                    isCreative ||
                    Object.entries(r.ingredients).every(([id, req]) => countItemInSlots(slots, id) >= req);
                  return (
                    <div
                      key={r.id}
                      className="flex items-center justify-between rounded-sm border border-[#2d323d] bg-[#242831] px-3 py-2"
                    >
                      <div className="flex items-center gap-2.5">
                        <ItemIcon itemId={r.resultItemId} className="h-7 w-7" />
                        <div>
                          <p className="text-xs font-bold text-white">
                            {res?.name || r.resultItemId} ×{r.resultCount}
                          </p>
                          <p className="text-[10px] text-slate-300">
                            {Object.entries(r.ingredients)
                              .map(([id, req]) => `${itemById.get(id)?.name || id} ×${req}`)
                              .join(', ')}
                          </p>
                        </div>
                      </div>
                      <button
                        type="button"
                        disabled={!canCraft}
                        onClick={() => session.craftRecipe(r.id)}
                        className={`rounded-sm border px-3 py-1.5 text-xs font-bold ${
                          canCraft
                            ? 'border-white/70 bg-[#3a4252] text-white hover:bg-[#495367]'
                            : 'border-[#2c303a] bg-[#1a1d24] text-slate-500'
                        }`}
                      >
                        CRAFT
                      </button>
                    </div>
                  );
                })}
              </div>
            </div>
          </div>
        )}

        {invTab === 'CREATIVE' && isCreative && (
          <div className="space-y-3">
            <div className="flex flex-wrap gap-1">
              {INV_FILTERS.map((f) => (
                <button
                  key={f.id}
                  type="button"
                  onClick={() => setCreativeCatFilter(f.id)}
                  className={`rounded-sm border px-2 py-1 text-[10px] font-bold transition ${
                    creativeCatFilter === f.id
                      ? 'border-cyan-300 bg-cyan-500/25 text-cyan-200'
                      : 'border-[#3a3f4b] bg-[#242831] text-slate-300 hover:bg-[#313643]'
                  }`}
                >
                  {f.label}
                </button>
              ))}
            </div>
            <div className="relative">
              <Search className="pointer-events-none absolute top-3 left-3 h-4 w-4 text-slate-300" />
              <input
                type="text"
                value={creativeQuery}
                onChange={(e) => setCreativeQuery(e.target.value)}
                placeholder="Search blasters, throwable bottles, stones, tools, blocks..."
                className="h-10 w-full rounded-sm border border-[#454a57] bg-[#15181e] pr-3 pl-9 text-xs text-white outline-none focus:border-white"
              />
            </div>
            <div className="cosmo-scroll grid max-h-72 grid-cols-2 gap-1.5 overflow-y-auto pr-1 sm:grid-cols-3 md:grid-cols-4">
              {creativeItems.map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => session.giveCreativeItem(item.id, item.maxStack > 1 ? 64 : 1)}
                  className="flex items-center gap-2 rounded-sm border border-[#3a3f4b] bg-[#262a33] p-2 text-left transition hover:border-white hover:bg-[#323744]"
                >
                  <ItemIcon itemId={item.id} className="h-7 w-7 shrink-0" />
                  <div className="min-w-0">
                    <p className="truncate text-xs font-bold text-white">{item.name}</p>
                    <p className="truncate text-[10px] text-slate-300">
                      {item.category} • +{item.maxStack > 1 ? 64 : 1}
                    </p>
                  </div>
                </button>
              ))}
            </div>
          </div>
        )}
      </Shell>
    );
  }

  if (modal === 'CRAFTING_TABLE') {
    const matchId = session.matchGridRecipeId(tableGrid, 3);
    const matchedRecipe = catalog.recipes.find((r) => r.id === matchId);
    const categories = ['ALL', ...Array.from(new Set(catalog.recipes.map((r) => r.category)))];
    const filteredRecipes = catalog.recipes.filter((r) => {
      if (recipeCategory !== 'ALL' && r.category !== recipeCategory) return false;
      if (!recipeQuery.trim()) return true;
      const name = itemById.get(r.resultItemId)?.name || r.resultItemId;
      return name.toLowerCase().includes(recipeQuery.toLowerCase());
    });

    const loadRecipePatternIntoGrid = (recipe: typeof catalog.recipes[number]) => {
      if (recipe.pattern.length === 0) return;
      const next = ['', '', '', '', '', '', '', '', ''];
      for (let r = 0; r < Math.min(3, recipe.pattern.length); r++) {
        const row = recipe.pattern[r];
        for (let c = 0; c < Math.min(3, row.length); c++) {
          const ch = row[c];
          if (ch !== ' ' && recipe.patternKey[ch]) {
            next[r * 3 + c] = recipe.patternKey[ch];
          }
        }
      }
      setTableGrid(next);
    };

    return (
      <Shell title="3×3 WORKBENCH & COSMIC RECIPE BOOK" maxWidth="max-w-4xl" onClose={onClose}>
        <div className="grid grid-cols-1 gap-4 lg:grid-cols-12">
          <div className="space-y-3 rounded-xl border border-[#24325C] bg-[#111A36] p-3.5 lg:col-span-5">
            <div className="flex items-center justify-between">
              <span className="text-xs font-bold text-cyan-400">3×3 CRAFTING MATRIX</span>
              <button
                type="button"
                onClick={() => setTableGrid(['', '', '', '', '', '', '', '', ''])}
                className="text-xs text-slate-400 hover:text-white"
              >
                Clear
              </button>
            </div>
            <div className="flex items-center justify-center gap-3">
              <div className="grid grid-cols-3 gap-1.5">
                {tableGrid.map((cellId, idx) => (
                  <button
                    key={idx}
                    type="button"
                    onClick={() => {
                      const next = [...tableGrid];
                      if (cellId) next[idx] = '';
                      else if (pickerItem) next[idx] = pickerItem;
                      setTableGrid(next);
                    }}
                    className="flex h-13 w-13 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126] hover:border-cyan-400"
                  >
                    {cellId && <ItemIcon itemId={cellId} className="h-8 w-8" />}
                  </button>
                ))}
              </div>
              <span className="text-lg font-bold text-slate-400">→</span>
              <button
                type="button"
                disabled={!matchedRecipe}
                onClick={() => {
                  if (session.craftFromGrid(tableGrid, 3)) {
                    setTableGrid(['', '', '', '', '', '', '', '', '']);
                  }
                }}
                className={`flex h-16 w-16 flex-col items-center justify-center rounded-xl border ${
                  matchedRecipe
                    ? 'border-emerald-400 bg-emerald-500/20 hover:bg-emerald-500/30'
                    : 'border-[#24325C] bg-[#0B1126] opacity-50'
                }`}
              >
                {matchedRecipe && (
                  <>
                    <ItemIcon itemId={matchedRecipe.resultItemId} className="h-9 w-9" />
                    <span className="text-[10px] font-bold text-emerald-300">
                      ×{matchedRecipe.resultCount}
                    </span>
                  </>
                )}
              </button>
            </div>
            <p className="text-[11px] font-bold text-slate-400">YOUR MATERIALS (CLICK TO STAMP):</p>
            <div className="cosmo-scroll flex max-h-36 flex-wrap gap-1.5 overflow-y-auto">
              {slots
                .filter((s) => s.itemId)
                .reduce<string[]>((acc, s) => (acc.includes(s.itemId) ? acc : [...acc, s.itemId]), [])
                .map((id) => (
                  <button
                    key={id}
                    type="button"
                    onClick={() => setPickerItem(id)}
                    className={`flex items-center gap-1 rounded-lg border px-2 py-1 text-[11px] ${
                      pickerItem === id ? 'border-cyan-400 bg-cyan-500/20' : 'border-[#24325C] bg-[#0B1126]'
                    }`}
                  >
                    <ItemIcon itemId={id} className="h-4 w-4" />
                    <span className="text-slate-200">{itemById.get(id)?.name}</span>
                  </button>
                ))}
            </div>
          </div>

          <div className="space-y-2.5 lg:col-span-7">
            <div className="flex flex-wrap gap-2">
              <div className="relative flex-1 min-w-[180px]">
                <Search className="pointer-events-none absolute top-2.5 left-3 h-4 w-4 text-cyan-400" />
                <input
                  type="text"
                  value={recipeQuery}
                  onChange={(e) => setRecipeQuery(e.target.value)}
                  placeholder="Search recipes..."
                  className="h-9 w-full rounded-xl border border-[#24325C] bg-[#111A36] pr-3 pl-9 text-xs text-white outline-none focus:border-cyan-400"
                />
              </div>
              <select
                value={recipeCategory}
                onChange={(e) => setRecipeCategory(e.target.value)}
                className="h-9 rounded-xl border border-[#24325C] bg-[#111A36] px-2.5 text-xs font-bold text-slate-200 outline-none"
              >
                {categories.map((cat) => (
                  <option key={cat} value={cat}>
                    {cat}
                  </option>
                ))}
              </select>
            </div>
            <div className="cosmo-scroll max-h-96 space-y-1.5 overflow-y-auto pr-1">
              {filteredRecipes.map((r) => {
                const res = itemById.get(r.resultItemId);
                const canCraft =
                  isCreative ||
                  Object.entries(r.ingredients).every(([id, req]) => countItemInSlots(slots, id) >= req);
                return (
                  <div
                    key={r.id}
                    className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-[#24325C] bg-[#111A36] px-3 py-2"
                  >
                    <div className="flex items-center gap-2.5">
                      <ItemIcon itemId={r.resultItemId} className="h-8 w-8" />
                      <div>
                        <p className="text-xs font-bold text-white">
                          {res?.name || r.resultItemId} ×{r.resultCount}
                        </p>
                        <p className="text-[10px] text-slate-400">
                          {Object.entries(r.ingredients)
                            .map(([id, req]) => {
                              const have = isCreative ? req : countItemInSlots(slots, id);
                              return `${itemById.get(id)?.name || id} (${have}/${req})`;
                            })
                            .join(' • ')}
                        </p>
                      </div>
                    </div>
                    <div className="flex items-center gap-1.5">
                      {r.pattern.length > 0 && (
                        <button
                          type="button"
                          onClick={() => loadRecipePatternIntoGrid(r)}
                          className="rounded-lg border border-slate-600 px-2 py-1 text-[10px] font-bold text-slate-300 hover:border-cyan-400"
                        >
                          Fill
                        </button>
                      )}
                      <button
                        type="button"
                        disabled={!canCraft}
                        onClick={() => session.craftRecipe(r.id)}
                        className={`rounded-lg px-3 py-1.5 text-xs font-bold ${
                          canCraft ? 'bg-cyan-400 text-[#050816] hover:bg-cyan-300' : 'bg-slate-800 text-slate-500'
                        }`}
                      >
                        CRAFT
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      </Shell>
    );
  }

  if (modal === 'FURNACE') {
    const smeltableIds = new Set(catalog.smelting.map((s) => s.inputId));
    return (
      <Shell title="COSMIC BLAST FURNACE" accentClass="text-amber-400 border-amber-400/40" onClose={onClose}>
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          <div className="space-y-4 rounded-xl border border-[#24325C] bg-[#111A36] p-4">
            <div className="flex items-center justify-around gap-2">
              <div className="flex flex-col items-center gap-1">
                <span className="text-[10px] font-bold text-slate-400">ORE / INPUT</span>
                <button
                  type="button"
                  onClick={() => session.clearFurnaceInput()}
                  className="relative flex h-16 w-16 items-center justify-center rounded-xl border border-amber-400/50 bg-[#0B1126]"
                >
                  {furnaceIn.itemId && <ItemIcon itemId={furnaceIn.itemId} className="h-10 w-10" />}
                  {furnaceIn.count > 0 && (
                    <span className="absolute right-1 bottom-0.5 text-xs font-bold text-white">{furnaceIn.count}</span>
                  )}
                </button>
              </div>
              <Flame className="h-7 w-7 text-amber-400" />
              <div className="flex flex-col items-center gap-1">
                <span className="text-[10px] font-bold text-slate-400">OUTPUT</span>
                <button
                  type="button"
                  onClick={() => session.collectFurnaceOutput()}
                  className="relative flex h-16 w-16 items-center justify-center rounded-xl border border-emerald-400/60 bg-[#0B1126]"
                >
                  {furnaceOut.itemId && <ItemIcon itemId={furnaceOut.itemId} className="h-10 w-10" />}
                  {furnaceOut.count > 0 && (
                    <span className="absolute right-1 bottom-0.5 text-xs font-bold text-emerald-300">
                      {furnaceOut.count}
                    </span>
                  )}
                </button>
              </div>
            </div>

            <div className="flex items-center justify-center gap-3">
              <div className="flex flex-col items-center gap-1">
                <span className="text-[10px] font-bold text-slate-400">FUEL (COAL / WOOD)</span>
                <button
                  type="button"
                  onClick={() => session.clearFurnaceFuel()}
                  className="relative flex h-14 w-14 items-center justify-center rounded-xl border border-orange-500/50 bg-[#0B1126]"
                >
                  {furnaceFuel.itemId && <ItemIcon itemId={furnaceFuel.itemId} className="h-9 w-9" />}
                  {furnaceFuel.count > 0 && (
                    <span className="absolute right-1 bottom-0.5 text-xs font-bold text-white">{furnaceFuel.count}</span>
                  )}
                </button>
              </div>
            </div>

            <div className="flex gap-2">
              <button
                type="button"
                onClick={() => session.smeltFurnace(false)}
                className="flex-1 rounded-xl bg-amber-400 py-2.5 text-xs font-extrabold text-[#050816] hover:bg-amber-300"
              >
                SMELT 1
              </button>
              <button
                type="button"
                onClick={() => session.smeltFurnace(true)}
                className="flex-1 rounded-xl bg-orange-500 py-2.5 text-xs font-extrabold text-white hover:bg-orange-400"
              >
                SMELT ALL
              </button>
            </div>
            <p className="text-[11px] text-cyan-300">
              Redstone Furnace Overclock: Lv.{profile.furnaceUpgrade} (yields bonus ingots & extra XP)
            </p>
          </div>

          <div className="space-y-2 rounded-xl border border-[#24325C] bg-[#111A36] p-3.5">
            <p className="text-xs font-bold text-slate-300">CLICK BACKPACK ITEMS TO LOAD:</p>
            <div className="cosmo-scroll grid max-h-72 grid-cols-5 gap-1.5 overflow-y-auto">
              {slots.map((slot, idx) => {
                if (!slot.itemId) return null;
                const item = itemById.get(slot.itemId);
                const canSmelt = smeltableIds.has(slot.itemId);
                const isFuel = (item?.fuelTicks || 0) > 0;
                if (!canSmelt && !isFuel) return null;
                return (
                  <button
                    key={idx}
                    type="button"
                    onClick={() =>
                      canSmelt ? session.loadSlotToFurnaceInput(idx) : session.loadSlotToFurnaceFuel(idx)
                    }
                    title={`${item?.name} (${canSmelt ? 'Load Ore' : 'Load Fuel'})`}
                    className="relative flex aspect-square flex-col items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126] hover:border-amber-400"
                  >
                    <ItemIcon itemId={slot.itemId} className="h-8 w-8" />
                    <span className="absolute right-1 bottom-0.5 text-[10px] font-bold text-white">{slot.count}</span>
                    <span className="absolute top-0.5 left-1 text-[8px] font-bold text-amber-300">
                      {canSmelt ? 'ORE' : 'FUEL'}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      </Shell>
    );
  }

  if (modal === 'CHEST') {
    return (
      <Shell title="SUPPLY CHEST & STORAGE" onClose={onClose}>
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-cyan-400">CHEST (CLICK TO WITHDRAW)</span>
            <button
              type="button"
              onClick={() => session.depositAllBackpackToChest()}
              className="rounded-xl bg-cyan-400 px-3 py-1.5 text-xs font-extrabold text-[#050816]"
            >
              Store All Backpack
            </button>
          </div>
          <div className="grid grid-cols-9 gap-1.5 rounded-xl border border-[#24325C] bg-[#111A36] p-2.5">
            {chestSlots.map((slot, idx) => (
              <button
                key={idx}
                type="button"
                onClick={() => session.withdrawChestSlot(idx)}
                className="relative flex aspect-square items-center justify-center rounded-lg border border-[#24325C] bg-[#0B1126] hover:border-cyan-400"
              >
                {slot.itemId && <ItemIcon itemId={slot.itemId} className="h-7 w-7" />}
                {slot.count > 1 && (
                  <span className="absolute right-1 bottom-0.5 text-[10px] font-bold text-white">{slot.count}</span>
                )}
              </button>
            ))}
          </div>

          <p className="text-xs font-bold text-slate-400">YOUR INVENTORY (CLICK TO DEPOSIT)</p>
          <div className="grid grid-cols-9 gap-1.5 rounded-xl border border-[#24325C] bg-[#111A36] p-2.5">
            {slots.map((slot, idx) => (
              <button
                key={idx}
                type="button"
                onClick={() => session.depositSlotToChest(idx)}
                className="relative flex aspect-square items-center justify-center rounded-lg border border-[#24325C] bg-[#0B1126] hover:border-emerald-400"
              >
                {slot.itemId && <ItemIcon itemId={slot.itemId} className="h-7 w-7" />}
                {slot.count > 1 && (
                  <span className="absolute right-1 bottom-0.5 text-[10px] font-bold text-white">{slot.count}</span>
                )}
              </button>
            ))}
          </div>
        </div>
      </Shell>
    );
  }

  if (modal === 'UPGRADE_FORGE') {
    const levelMap: Record<string, number> = {
      mining: profile.pickaxeUpgrade,
      combat: profile.weaponUpgrade,
      armor: profile.armorUpgrade,
      suit: profile.suitUpgrade,
      furnace: profile.furnaceUpgrade,
    };
    return (
      <Shell title="COSMIC UPGRADE FORGE & REDSTONE" accentClass="text-amber-400 border-amber-400/40" onClose={onClose}>
        <div className="space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-amber-400/40 bg-[#111A36] p-3 text-xs">
            <span className="flex items-center gap-1.5 font-bold text-amber-300">
              <Sparkles className="h-4 w-4" /> Level {profile.level} • {profile.xp} XP
            </span>
            <span className="font-semibold text-cyan-300">
              Max HP {profile.effectiveMaxHealth ?? profile.maxHealth} • Max O₂ {profile.effectiveMaxOxygen ?? 20} •
              Armor {profile.armorPoints ?? 0}/30
            </span>
          </div>

          {catalog.upgradeTracks.map((track) => {
            const cur = levelMap[track.id] || 0;
            const isMax = cur >= 5;
            const nextCost = isMax ? null : track.levels[cur];
            const hasXp = isCreative || !nextCost || profile.xp >= nextCost.xp;
            const hasMats =
              isCreative ||
              !nextCost ||
              Object.entries(nextCost.mats).every(([id, req]) => countItemInSlots(slots, id) >= req);
            const canUpgrade = !isMax && hasXp && hasMats;

            return (
              <div
                key={track.id}
                className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-[#24325C] bg-[#111A36] p-3"
              >
                <div className="min-w-0 flex-1 space-y-1">
                  <p className="text-sm font-bold text-white">
                    {track.title} (Lv.{cur}/5)
                  </p>
                  <p className="text-xs text-cyan-300">{track.bonus}</p>
                  {!isMax && nextCost && (
                    <div className="flex flex-wrap items-center gap-2 text-[11px]">
                      <span className={hasXp ? 'font-bold text-emerald-400' : 'font-bold text-rose-400'}>
                        {isCreative ? 'XP: Free' : `XP: ${profile.xp}/${nextCost.xp}`}
                      </span>
                      {Object.entries(nextCost.mats).map(([id, req]) => {
                        const have = isCreative ? req : countItemInSlots(slots, id);
                        return (
                          <span
                            key={id}
                            className={`inline-flex items-center gap-1 ${
                              have >= req ? 'text-emerald-300' : 'text-rose-400'
                            }`}
                          >
                            <ItemIcon itemId={id} className="h-4 w-4" />
                            {itemById.get(id)?.name || id} {have}/{req}
                          </span>
                        );
                      })}
                    </div>
                  )}
                </div>
                <button
                  type="button"
                  disabled={!canUpgrade}
                  onClick={() => session.upgradeTrack(track.id)}
                  className={`h-10 rounded-xl px-4 text-xs font-extrabold ${
                    isMax
                      ? 'bg-emerald-500/20 text-emerald-300'
                      : canUpgrade
                      ? 'bg-amber-400 text-[#050816] hover:bg-amber-300'
                      : 'bg-slate-800 text-slate-500'
                  }`}
                >
                  {isMax ? 'MAX' : 'UPGRADE'}
                </button>
              </div>
            );
          })}

          <div className="rounded-xl border border-violet-500/40 bg-[#111A36] p-3 text-xs text-slate-300">
            <p className="mb-1 flex items-center gap-1.5 font-bold text-violet-300">
              <Zap className="h-4 w-4 text-rose-400" /> REDSTONE & TIER 4–6 GUIDE
            </p>
            <p>
              Place Redstone Dust as wire, flip Levers or place Redstone Torches to power Lamps, Pistons, TNT, and Plasma
              Dispensers!
            </p>
          </div>
        </div>
      </Shell>
    );
  }

  if (modal === 'PLANETS') {
    return (
      <Shell title="INFINITE DIMENSIONS, BOSSES & VERITY WARDEN" onClose={onClose}>
        <div className="mb-3 flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => {
              session.summonBoss();
              onClose();
            }}
            className="flex items-center gap-1.5 rounded-xl bg-rose-500 px-3.5 py-2 text-xs font-extrabold text-white hover:bg-rose-400"
          >
            <Swords className="h-4 w-4" /> SUMMON PLANET BOSS
          </button>
          <button
            type="button"
            onClick={() => {
              session.summonVerityWarden();
              onClose();
            }}
            className="flex items-center gap-1.5 rounded-xl bg-[#00F5D4] px-3.5 py-2 text-xs font-extrabold text-[#050816] hover:opacity-90"
          >
            <Zap className="h-4 w-4" /> SUMMON VERITY WARDEN
          </button>
          <button
            type="button"
            onClick={() => onOpenModal('COSMIC_BEASTS')}
            data-testid="open_cosmic_beasts_modal"
            className="flex items-center gap-1.5 rounded-xl bg-violet-500 px-3.5 py-2 text-xs font-extrabold text-white hover:bg-violet-400"
          >
            <Sparkles className="h-4 w-4" /> COSMIC BEASTS (6)
          </button>
        </div>

        <div className="space-y-2.5">
          {catalog.planets.map((p) => {
            const sunBlockedEnd =
              p.id === 'end' && profile.activePlanetId !== 'sun' && profile.activePlanetId !== 'end';
            const unlocked = !sunBlockedEnd && (isCreative || unlockedPlanets.includes(p.id));
            const current = p.id === profile.activePlanetId;
            const bossDone = defeatedBosses.includes(p.boss.id) || defeatedBosses.includes(p.id);
            const unlockKeyName = p.unlockKeyItemId ? itemById.get(p.unlockKeyItemId)?.name : undefined;
            return (
              <div
                key={p.id}
                className={`flex flex-wrap items-center justify-between gap-3 rounded-xl border p-3.5 ${
                  current ? 'border-cyan-400 bg-cyan-500/10' : 'border-[#24325C] bg-[#111A36]'
                }`}
              >
                <div className="min-w-0 flex-1">
                  <div className="flex items-center gap-2">
                    <span className="h-3.5 w-3.5 rounded-full" style={{ backgroundColor: p.themeHex }} />
                    <span className="text-sm font-bold text-white">
                      {p.order}. {p.name} {bossDone ? '★' : ''}
                    </span>
                  </div>
                  <p className="text-xs text-slate-300">
                    {p.subtitle} • Boss: {p.boss.name}
                  </p>
                  <p className="text-[11px] text-amber-300">{p.hazardLabel}</p>
                  {sunBlockedEnd ? (
                    <p className="text-[11px] font-semibold text-amber-300">
                      Sun Required — Activate an End Portal on The Sun to unlock The End.
                    </p>
                  ) : (
                    !unlocked &&
                    unlockKeyName && (
                      <p className="text-[11px] font-semibold text-cyan-300">Unlock: Craft {unlockKeyName}</p>
                    )
                  )}
                </div>
                {unlocked ? (
                  <button
                    type="button"
                    disabled={current}
                    onClick={() => {
                      if (session.canTravelToPlanet(p.id)) {
                        onTravelPlanet(p.id);
                        onClose();
                      }
                    }}
                    className={`flex items-center gap-1.5 rounded-xl px-4 py-2 text-xs font-extrabold ${
                      current ? 'bg-slate-800 text-slate-400' : 'bg-cyan-400 text-[#050816] hover:bg-cyan-300'
                    }`}
                  >
                    <Rocket className="h-4 w-4" />
                    {current ? 'HERE' : 'WARP'}
                  </button>
                ) : (
                  <span className="inline-flex items-center gap-1 text-xs font-bold text-slate-500">
                    <Lock className="h-4 w-4" /> {sunBlockedEnd ? 'SUN ONLY' : 'LOCKED'}
                  </span>
                )}
              </div>
            );
          })}
        </div>
      </Shell>
    );
  }

  if (modal === 'COSMIC_BEASTS') {
    const cosmicBeasts = [
      {
        kind: 'LUMIFOX',
        name: 'Lumifox',
        role: 'Agile Light Stalker',
        hp: 42,
        primaryHex: '#ffd166',
        accentHex: '#fef08a',
        ability: 'Starlight Dash & Radiance Bolts • Fast leaping strikes',
        drops: 'Glowstone, Gold Ingot, Ender Pearl',
      },
      {
        kind: 'VOIDLING',
        name: 'Voidling',
        role: 'Shadow Phase Skirmisher',
        hp: 50,
        primaryHex: '#312e81',
        accentHex: '#c084fc',
        ability: 'Phase Blink & Void Bolt • Teleports beside targets',
        drops: 'Ender Pearl ×2, Obsidian',
      },
      {
        kind: 'MAGMOX',
        name: 'Magmox',
        role: 'Molten Crust Bruiser',
        hp: 70,
        primaryHex: '#7c2d12',
        accentHex: '#fb923c',
        ability: 'Molten Eruption & Fireball • Heavy fire-ring slam',
        drops: 'Blaze Powder, Starheart Ore, Diamond',
      },
      {
        kind: 'CRYSTHORN',
        name: 'Crysthorn',
        role: 'Crystal Ram Vanguard',
        hp: 65,
        primaryHex: '#0e7490',
        accentHex: '#67e8f9',
        ability: 'Prism Shard Barrage & Charge • Twin crystal horn strikes',
        drops: 'Void Crystal ×2, Diamond, Energy Core',
      },
      {
        kind: 'FLORABEAST',
        name: 'Florabeast',
        role: 'Luminous Spore Guardian',
        hp: 58,
        primaryHex: '#15803d',
        accentHex: '#a3e635',
        ability: 'Spore Nova Volley • Bursts cosmic blossoms',
        drops: 'Luminous Flora ×2, Golden Apple, Emerald',
      },
      {
        kind: 'VOID_TITAN',
        name: 'Void Titan',
        role: 'FINAL BOSS',
        hp: 340,
        primaryHex: '#110a24',
        accentHex: '#e879f9',
        ability: 'Abyssal Cataclysm • Triple shadow salvo & gravity shockwaves',
        drops: 'Ender Trophy, Dragonic Blade, Starforged Helmet',
      },
    ];

    return (
      <Shell
        title="THE END • COSMIC BEASTS (6)"
        accentClass="text-violet-400 border-violet-400/40"
        onClose={onClose}
      >
        <div className="space-y-3">
          <div className="rounded-xl border border-amber-400/50 bg-[#111A36] p-3 text-xs text-amber-300">
            Travel Rule: End Portals activate ONLY when placed or triggered on The Sun. Defeat Void Titan in The End to
            conquer the Cosmic Void!
          </div>

          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              data-testid="summon_void_titan_boss"
              onClick={() => {
                session.summonCosmicBeast('VOID_TITAN');
                onClose();
              }}
              className="rounded-xl bg-violet-500 px-3.5 py-2 text-xs font-extrabold text-white hover:bg-violet-400"
            >
              SUMMON VOID TITAN (FINAL BOSS)
            </button>
            <button
              type="button"
              data-testid="summon_verity_warden"
              onClick={() => {
                session.summonVerityWarden();
                onClose();
              }}
              className="rounded-xl bg-[#00F5D4] px-3.5 py-2 text-xs font-extrabold text-[#050816]"
            >
              SUMMON VERITY WARDEN
            </button>
          </div>

          <div className="cosmo-scroll max-h-80 space-y-2 overflow-y-auto pr-1">
            {cosmicBeasts.map((beast) => (
              <div
                key={beast.kind}
                className="flex flex-wrap items-center justify-between gap-2 rounded-xl border bg-[#111A36] px-3.5 py-2.5"
                style={{ borderColor: `${beast.accentHex}99` }}
              >
                <div className="flex min-w-0 flex-1 items-center gap-3">
                  <div
                    className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg border-2 text-xs font-black"
                    style={{
                      backgroundColor: beast.primaryHex,
                      borderColor: beast.accentHex,
                      color: beast.accentHex,
                    }}
                  >
                    {beast.name.slice(0, 2).toUpperCase()}
                  </div>
                  <div className="min-w-0">
                    <p className="text-xs font-extrabold text-white">
                      {beast.name} •{' '}
                      <span style={{ color: beast.accentHex }}>
                        {beast.role} ({beast.hp} HP)
                      </span>
                    </p>
                    <p className="text-[11px] text-slate-300">{beast.ability}</p>
                    <p className="text-[10px] text-slate-400">Drops: {beast.drops}</p>
                  </div>
                </div>
                <button
                  type="button"
                  data-testid={`summon_beast_${beast.kind.toLowerCase()}`}
                  onClick={() => {
                    session.summonCosmicBeast(beast.kind);
                    onClose();
                  }}
                  className="rounded-lg px-3 py-1.5 text-[11px] font-extrabold text-[#050816]"
                  style={{ backgroundColor: beast.accentHex }}
                >
                  SUMMON
                </button>
              </div>
            ))}
          </div>
        </div>
      </Shell>
    );
  }

  if (modal === 'MISSIONS') {
    return (
      <Shell title="ADVANCEMENTS & TROPHIES" accentClass="text-emerald-400 border-emerald-400/40" onClose={onClose}>
        <div className="space-y-3">
          <p className="text-sm font-bold text-amber-400">
            Player Level {profile.level} • {profile.xp} XP
          </p>
          {catalog.missions.map((m) => {
            const done = completedMissions.includes(m.id);
            return (
              <div
                key={m.id}
                className={`flex items-center justify-between gap-3 rounded-xl border p-3 ${
                  done ? 'border-emerald-400 bg-emerald-500/10' : 'border-[#24325C] bg-[#111A36]'
                }`}
              >
                <div className="flex items-center gap-2.5">
                  <CheckCircle2 className={`h-5 w-5 shrink-0 ${done ? 'text-emerald-400' : 'text-slate-600'}`} />
                  <div>
                    <p className="text-xs font-bold text-white">{m.title}</p>
                    <p className="text-[11px] text-slate-400">{m.description}</p>
                  </div>
                </div>
                <span className="text-xs font-bold text-amber-300">+{m.rewardXp} XP</span>
              </div>
            );
          })}

          <div className="rounded-xl border border-[#24325C] bg-[#111A36] p-3">
            <p className="text-xs font-bold text-violet-400">ACHIEVEMENTS ({unlockedAchievements.length})</p>
            {unlockedAchievements.length === 0 ? (
              <p className="mt-1 text-xs text-slate-400">Craft tools, explore worlds & defeat bosses to earn badges!</p>
            ) : (
              <div className="mt-2 flex flex-wrap gap-1.5">
                {unlockedAchievements.map((b) => (
                  <span
                    key={b}
                    className="rounded-lg border border-cyan-400/40 bg-cyan-500/10 px-2.5 py-1 text-xs font-bold text-cyan-300"
                  >
                    ★ {b}
                  </span>
                ))}
              </div>
            )}
          </div>
        </div>
      </Shell>
    );
  }

  // Minetest-Style Pause Menu (Reference 2: 12 working options + dark translucent panel & crisp white icons)
  const pauseOptions: Array<{
    key: string;
    label: string;
    icon: React.ReactNode;
    status?: string;
    active?: boolean;
    onClick: () => void;
  }> = [
    {
      key: 'chat',
      label: 'Chat',
      icon: <MessageSquare className="h-4 w-4 text-white" />,
      onClick: onOpenChat,
    },
    {
      key: 'inventory',
      label: 'Inventory',
      icon: <Backpack className="h-4 w-4 text-white" />,
      onClick: () => onOpenModal('INVENTORY'),
    },
    {
      key: 'drop',
      label: 'Drop',
      icon: <ArrowDownToLine className="h-4 w-4 text-white" />,
      onClick: onDropHeld,
    },
    {
      key: 'exit',
      label: 'Exit',
      icon: <LogOut className="h-4 w-4 text-white" />,
      onClick: onSaveAndMenu,
    },
    {
      key: 'fly',
      label: 'Toggle fly',
      icon: <Feather className="h-4 w-4 text-white" />,
      status: hud.flyMode ? 'ON' : 'OFF',
      active: hud.flyMode,
      onClick: onToggleFly,
    },
    {
      key: 'fast',
      label: 'Toggle fast',
      icon: <Gauge className="h-4 w-4 text-white" />,
      status: hud.fastMode ? 'ON' : 'OFF',
      active: Boolean(hud.fastMode),
      onClick: onToggleFast,
    },
    {
      key: 'noclip',
      label: 'Toggle noclip',
      icon: <Ghost className="h-4 w-4 text-white" />,
      status: hud.noclipMode ? 'ON' : 'OFF',
      active: Boolean(hud.noclipMode),
      onClick: onToggleNoclip,
    },
    {
      key: 'debug',
      label: 'Toggle debug',
      icon: <Bug className="h-4 w-4 text-white" />,
      status: debugEnabled ? 'ON' : 'OFF',
      active: debugEnabled,
      onClick: onToggleDebug,
    },
    {
      key: 'camera',
      label: 'Change camera',
      icon: <Camera className="h-4 w-4 text-white" />,
      status: profile.thirdPersonCamera ? '3RD' : '1ST',
      active: profile.thirdPersonCamera,
      onClick: () => session.toggleCameraMode(),
    },
    {
      key: 'range',
      label: 'Range select',
      icon: <Crosshair className="h-4 w-4 text-white" />,
      status: `${(hud.interactRange ?? 5.5).toFixed(1)}m`,
      active: (hud.interactRange ?? 5.5) > 6.0,
      onClick: onCycleRange,
    },
    {
      key: 'minimap',
      label: 'Toggle minimap',
      icon: <MapIcon className="h-4 w-4 text-white" />,
      status: minimapEnabled ? 'ON' : 'OFF',
      active: minimapEnabled,
      onClick: onToggleMinimap,
    },
    {
      key: 'chatlog',
      label: 'Toggle chat log',
      icon: <ScrollText className="h-4 w-4 text-white" />,
      status: chatLogEnabled ? 'ON' : 'OFF',
      active: chatLogEnabled,
      onClick: onToggleChatLog,
    },
  ];

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-3 backdrop-blur-[2px]"
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="cosmo-scroll flex max-h-[92vh] w-full max-w-md flex-col overflow-y-auto rounded-sm border border-white/20 bg-[#12141a]/92 p-3 sm:p-4 shadow-2xl">
        <div className="mb-2.5 flex items-center justify-between border-b border-white/15 pb-2">
          <span className="text-sm font-bold tracking-wide text-white">Game Menu</span>
          <button
            type="button"
            onClick={onClose}
            aria-label="Resume game"
            className="flex h-8 w-8 items-center justify-center rounded-sm bg-white/10 text-white hover:bg-white/20"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        {/* 12 Minetest Options Grid (2 clean columns on wider screens, crisp readable white icons + labels) */}
        <div className="grid grid-cols-1 gap-1.5 sm:grid-cols-2">
          {pauseOptions.map((opt) => (
            <button
              key={opt.key}
              type="button"
              onClick={opt.onClick}
              className={`flex min-h-[44px] items-center justify-between rounded-sm border px-3 py-2 text-left text-xs font-semibold text-white transition ${
                opt.active
                  ? 'border-white/55 bg-white/15'
                  : 'border-white/15 bg-black/45 hover:border-white/35 hover:bg-white/10'
              }`}
            >
              <span className="flex items-center gap-2.5">
                {opt.icon}
                <span>{opt.label}</span>
              </span>
              {opt.status && (
                <span
                  className={`rounded-sm px-1.5 py-0.5 text-[10px] font-bold ${
                    opt.active ? 'bg-white text-black' : 'bg-white/10 text-slate-300'
                  }`}
                >
                  {opt.status}
                </span>
              )}
            </button>
          ))}
        </div>

        {/* Character Switch, Settings, Mode & Audio Quick Controls */}
        <div className="mt-3 space-y-2 border-t border-white/15 pt-2.5">
          <div className="grid grid-cols-2 gap-1.5">
            <button
              type="button"
              onClick={() => onOpenModal('CHARACTERS')}
              className="flex min-h-[40px] items-center justify-center gap-2 rounded-sm border border-cyan-400/35 bg-black/50 px-2.5 py-1 text-xs font-bold text-cyan-300 hover:bg-white/10"
            >
              <Users className="h-4 w-4" />
              Characters ({decodeCsvList(profile.unlockedCharactersCsv || 'alex_nova,luna_star,orion,blaze').length}/
              {getCharactersCatalog().length})
            </button>
            <button
              type="button"
              onClick={() => onOpenModal('SETTINGS')}
              className="flex min-h-[40px] items-center justify-center gap-2 rounded-sm border border-amber-400/35 bg-black/50 px-2.5 py-1 text-xs font-bold text-amber-300 hover:bg-white/10"
            >
              <Settings className="h-4 w-4" />
              Settings
            </button>
          </div>
          <div className="grid grid-cols-3 gap-1.5">
            <button
              type="button"
              onClick={() => session.setGameMode(isCreative ? 'SURVIVAL' : 'CREATIVE')}
              className="flex min-h-[40px] flex-col items-center justify-center rounded-sm border border-white/15 bg-black/45 px-2 py-1 text-[10px] font-bold text-white hover:bg-white/10"
            >
              <span className="text-slate-400">MODE</span>
              <span>{profile.gameMode}</span>
            </button>
            <button
              type="button"
              onClick={() => session.toggleMusic()}
              className="flex min-h-[40px] flex-col items-center justify-center rounded-sm border border-white/15 bg-black/45 px-2 py-1 text-[10px] font-bold text-white hover:bg-white/10"
            >
              <span className="text-slate-400">MUSIC</span>
              <span>{profile.musicEnabled ? 'ON' : 'OFF'}</span>
            </button>
            <button
              type="button"
              onClick={() => session.toggleSfx()}
              className="flex min-h-[40px] flex-col items-center justify-center rounded-sm border border-white/15 bg-black/45 px-2 py-1 text-[10px] font-bold text-white hover:bg-white/10"
            >
              <span className="flex items-center gap-1 text-slate-400">
                <Volume2 className="h-3 w-3" /> SFX
              </span>
              <span>{profile.sfxEnabled ? 'ON' : 'OFF'}</span>
            </button>
          </div>

          <div className="flex gap-2">
            <button
              type="button"
              onClick={onClose}
              className="h-11 flex-1 rounded-sm border border-white/60 bg-white/15 text-xs font-extrabold tracking-wide text-white hover:bg-white/25"
            >
              Resume Game
            </button>
            <button
              type="button"
              onClick={onLogout}
              className="h-11 rounded-sm border border-rose-400/50 bg-rose-950/40 px-3 text-xs font-bold text-rose-200 hover:bg-rose-900/60"
            >
              Logout
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
