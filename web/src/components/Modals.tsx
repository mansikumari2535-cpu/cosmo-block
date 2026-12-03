import React, { useMemo, useState } from 'react';
import { WebGameSession } from 'cosmo-shared';
import {
  CheckCircle2,
  Flame,
  Hammer,
  Lock,
  Package,
  Rocket,
  Search,
  Shield,
  Sparkles,
  Swords,
  Volume2,
  Wind,
  X,
  Zap,
} from 'lucide-react';
import { getSharedCatalog, searchEnderPokemon } from '../bridge/sharedBridge';
import {
  decodeCsvList,
  decodeSlotsString,
  type CommanderProfileApi,
  type InventorySlot,
} from '../types/cosmo';
import { ItemIcon } from './ItemIcon';

export type ActiveModalType =
  | 'NONE'
  | 'INVENTORY'
  | 'CRAFTING_TABLE'
  | 'FURNACE'
  | 'UPGRADE_FORGE'
  | 'PLANETS'
  | 'ENDER_POKEDEX'
  | 'CHEST'
  | 'MISSIONS'
  | 'PAUSE';

interface ModalProps {
  modal: ActiveModalType;
  profile: CommanderProfileApi;
  session: WebGameSession;
  onClose: () => void;
  onOpenModal: (next: ActiveModalType) => void;
  onTravelPlanet: (planetId: string) => void;
  onSaveAndMenu: () => void;
  onLogout: () => void;
}

const Shell: React.FC<{
  title: string;
  accentClass?: string;
  maxWidth?: string;
  onClose: () => void;
  children: React.ReactNode;
}> = ({ title, accentClass = 'text-cyan-400 border-cyan-400/40', maxWidth = 'max-w-3xl', onClose, children }) => (
  <div
    className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-3 sm:p-5 backdrop-blur-sm"
    onMouseDown={(e) => {
      if (e.target === e.currentTarget) onClose();
    }}
  >
    <div
      className={`flex max-h-[90vh] w-full ${maxWidth} flex-col rounded-2xl border bg-[#0B1126] shadow-2xl ${accentClass.split(' ').find((c) => c.startsWith('border-')) || 'border-[#24325C]'}`}
    >
      <div className="flex items-center justify-between border-b border-[#24325C] px-4 py-3">
        <h2 className={`text-sm sm:text-base font-extrabold tracking-wide ${accentClass.split(' ').find((c) => c.startsWith('text-')) || 'text-cyan-400'}`}>
          {title}
        </h2>
        <button
          type="button"
          onClick={onClose}
          aria-label="Close modal"
          className="flex h-10 w-10 items-center justify-center rounded-xl text-slate-400 transition hover:bg-white/10 hover:text-white"
        >
          <X className="h-5 w-5" />
        </button>
      </div>
      <div className="cosmo-scroll flex-1 overflow-y-auto p-4">{children}</div>
    </div>
  </div>
);

function countItemInSlots(slots: InventorySlot[], itemId: string): number {
  return slots.reduce((sum, s) => (s.itemId === itemId ? sum + s.count : sum), 0);
}

export const GameModals: React.FC<ModalProps> = ({
  modal,
  profile,
  session,
  onClose,
  onOpenModal,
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
  const unlockedAchievements = useMemo(() => decodeCsvList(profile.unlockedAchievementsCsv), [profile.unlockedAchievementsCsv]);

  const isCreative = profile.gameMode === 'CREATIVE';

  // Local UI state for modals
  const [selectedSlot, setSelectedSlot] = useState<number | null>(null);
  const [invTab, setInvTab] = useState<'BACKPACK' | 'GEAR' | 'CRAFT' | 'CREATIVE'>('BACKPACK');
  const [creativeQuery, setCreativeQuery] = useState('');
  const [recipeQuery, setRecipeQuery] = useState('');
  const [recipeCategory, setRecipeCategory] = useState<string>('ALL');
  const [pocketGrid, setPocketGrid] = useState<string[]>(['', '', '', '']);
  const [tableGrid, setTableGrid] = useState<string[]>(['', '', '', '', '', '', '', '', '']);
  const [pickerItem, setPickerItem] = useState<string>('');
  const [pokedexQuery, setPokedexQuery] = useState('');

  if (modal === 'NONE') return null;

  if (modal === 'INVENTORY') {
    const suits = catalog.items.filter((i) => i.category === 'SUIT');
    const creativeItems = catalog.items.filter(
      (i) =>
        !creativeQuery.trim() ||
        i.name.toLowerCase().includes(creativeQuery.toLowerCase()) ||
        i.id.toLowerCase().includes(creativeQuery.toLowerCase())
    );
    const pocketMatchId = session.matchGridRecipeId(pocketGrid, 2);
    const pocketRecipe = catalog.recipes.find((r) => r.id === pocketMatchId);
    const craft2x2Recipes = catalog.recipes.filter((r) => r.gridSize <= 2);

    const handleSlotClick = (idx: number) => {
      if (selectedSlot === null) {
        if (slots[idx].itemId) setSelectedSlot(idx);
        else setSelectedSlot(idx);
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
      <Shell title="COMMANDER INVENTORY & GEAR" maxWidth="max-w-4xl" onClose={onClose}>
        <div className="mb-3 flex flex-wrap gap-2">
          {(['BACKPACK', 'GEAR', 'CRAFT', ...(isCreative ? ['CREATIVE'] as const : [])] as const).map((tab) => (
            <button
              key={tab}
              type="button"
              onClick={() => setInvTab(tab)}
              className={`rounded-xl px-3.5 py-2 text-xs font-bold transition ${
                invTab === tab
                  ? 'bg-cyan-400 text-[#050816]'
                  : 'border border-[#24325C] bg-[#111A36] text-slate-300 hover:border-cyan-400/60'
              }`}
            >
              {tab === 'CREATIVE' ? 'CREATIVE PALETTE' : tab === 'CRAFT' ? '2×2 CRAFTING' : tab}
            </button>
          ))}
        </div>

        {invTab === 'BACKPACK' && (
          <div className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-[#24325C] bg-[#111A36] px-3 py-2 text-xs">
              <span className="text-slate-300">
                {selectedItemDef
                  ? `Selected: ${selectedItemDef.name} (x${selectedObj?.count}) — Click another slot to swap/merge`
                  : 'Click a slot to select, then click another slot to move or stack.'}
              </span>
              <div className="flex flex-wrap gap-1.5">
                {selectedSlot !== null && selectedObj?.itemId && (
                  <>
                    <button
                      type="button"
                      onClick={() => {
                        session.moveSlotToHotbar(selectedSlot);
                        setSelectedSlot(null);
                      }}
                      className="rounded-lg bg-cyan-500/20 px-2.5 py-1 font-bold text-cyan-300 hover:bg-cyan-500/30"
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
                        className="rounded-lg bg-violet-500/20 px-2.5 py-1 font-bold text-violet-300 hover:bg-violet-500/30"
                      >
                        Split Half
                      </button>
                    )}
                    {selectedItemDef?.armorSlot && (
                      <button
                        type="button"
                        onClick={() => {
                          session.equipArmorFromSlot(selectedSlot);
                          setSelectedSlot(null);
                        }}
                        className="rounded-lg bg-emerald-500/20 px-2.5 py-1 font-bold text-emerald-300 hover:bg-emerald-500/30"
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
                        className="rounded-lg bg-amber-500/20 px-2.5 py-1 font-bold text-amber-300 hover:bg-amber-500/30"
                      >
                        Equip Suit
                      </button>
                    )}
                  </>
                )}
                <button
                  type="button"
                  onClick={() => session.consolidateInventory()}
                  className="rounded-lg border border-cyan-400/50 px-2.5 py-1 font-bold text-cyan-300 hover:bg-cyan-400/10"
                >
                  Sort & Pack
                </button>
              </div>
            </div>

            <div>
              <p className="mb-1.5 text-[11px] font-bold tracking-wider text-slate-400">BACKPACK (SLOTS 9–35)</p>
              <div className="grid grid-cols-6 gap-1.5 sm:grid-cols-9">
                {slots.slice(9, 36).map((slot, offset) => {
                  const idx = offset + 9;
                  const item = slot.itemId ? itemById.get(slot.itemId) : null;
                  return (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => handleSlotClick(idx)}
                      title={item ? `${item.name} x${slot.count}` : 'Empty'}
                      className={`relative flex aspect-square flex-col items-center justify-center rounded-xl border p-1 transition ${
                        selectedSlot === idx
                          ? 'border-2 border-cyan-400 bg-cyan-500/15'
                          : 'border-[#24325C] bg-[#111A36] hover:border-slate-500'
                      }`}
                    >
                      {slot.itemId && <ItemIcon itemId={slot.itemId} className="h-8 w-8" />}
                      {slot.count > 1 && (
                        <span className="absolute right-1 bottom-0.5 rounded bg-black/75 px-1 text-[10px] font-bold text-white">
                          {slot.count}
                        </span>
                      )}
                    </button>
                  );
                })}
              </div>
            </div>

            <div>
              <p className="mb-1.5 text-[11px] font-bold tracking-wider text-cyan-400">HOTBAR (KEYS 1–9)</p>
              <div className="grid grid-cols-9 gap-1.5">
                {slots.slice(0, 9).map((slot, idx) => {
                  const item = slot.itemId ? itemById.get(slot.itemId) : null;
                  return (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => handleSlotClick(idx)}
                      title={item ? `${item.name} x${slot.count}` : `Hotbar ${idx + 1}`}
                      className={`relative flex aspect-square flex-col items-center justify-center rounded-xl border p-1 transition ${
                        selectedSlot === idx
                          ? 'border-2 border-cyan-400 bg-cyan-500/15'
                          : 'border-cyan-500/35 bg-[#152042] hover:border-cyan-400'
                      }`}
                    >
                      <span className="absolute top-0.5 left-1 text-[9px] font-bold text-slate-400">{idx + 1}</span>
                      {slot.itemId && <ItemIcon itemId={slot.itemId} className="h-8 w-8" />}
                      {slot.count > 1 && (
                        <span className="absolute right-1 bottom-0.5 rounded bg-black/75 px-1 text-[10px] font-bold text-white">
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
            <div className="space-y-2 rounded-xl border border-[#24325C] bg-[#111A36] p-3.5">
              <h3 className="flex items-center gap-2 text-xs font-bold tracking-wider text-cyan-400">
                <Shield className="h-4 w-4" /> EQUIPPED ARMOR (DEFENSE {profile.armorPoints ?? 0}/30)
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
                    className="flex items-center justify-between rounded-xl border border-[#24325C] bg-[#0B1126] px-3 py-2"
                  >
                    <div className="flex items-center gap-2.5">
                      {equippedId ? (
                        <ItemIcon itemId={equippedId} className="h-7 w-7" />
                      ) : (
                        <div className="flex h-7 w-7 items-center justify-center rounded border border-dashed border-slate-700 text-[10px] text-slate-600">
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
                        className="rounded-lg border border-slate-600 px-2.5 py-1 text-[11px] font-bold text-slate-200 hover:border-rose-400 hover:text-rose-300"
                      >
                        Unequip
                      </button>
                    )}
                  </div>
                );
              })}
            </div>

            <div className="space-y-2 rounded-xl border border-[#24325C] bg-[#111A36] p-3.5">
              <h3 className="flex items-center gap-2 text-xs font-bold tracking-wider text-violet-400">
                <Wind className="h-4 w-4" /> SPACE SUITS & SURVIVAL TIERS
              </h3>
              {suits.map((suit) => {
                const isEquipped = profile.equippedSuitId === suit.id;
                const owned = isCreative || isEquipped || countItemInSlots(slots, suit.id) > 0;
                return (
                  <div
                    key={suit.id}
                    className={`flex items-center justify-between rounded-xl border p-2.5 ${
                      isEquipped ? 'border-cyan-400 bg-cyan-500/10' : 'border-[#24325C] bg-[#0B1126]'
                    }`}
                  >
                    <div className="flex items-center gap-2.5">
                      <ItemIcon itemId={suit.id} className="h-7 w-7" />
                      <div>
                        <p className="text-xs font-bold text-white">{suit.name}</p>
                        <p className="text-[10px] text-slate-400">
                          Tier {suit.suitTier} • +{suit.suitMaxHpBonus} Max HP
                        </p>
                      </div>
                    </div>
                    {isEquipped ? (
                      <span className="rounded-lg bg-cyan-400/20 px-2.5 py-1 text-[10px] font-bold text-cyan-300">
                        EQUIPPED
                      </span>
                    ) : owned ? (
                      <button
                        type="button"
                        onClick={() => session.equipSuit(suit.id)}
                        className="rounded-lg bg-cyan-400 px-3 py-1 text-[11px] font-bold text-[#050816]"
                      >
                        Equip
                      </button>
                    ) : (
                      <span className="text-[10px] font-semibold text-slate-500">Craft in 3×3</span>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {invTab === 'CRAFT' && (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div className="rounded-xl border border-[#24325C] bg-[#111A36] p-3.5">
              <div className="mb-2 flex items-center justify-between">
                <h3 className="text-xs font-bold text-cyan-400">2×2 POCKET CRAFTING</h3>
                <button
                  type="button"
                  onClick={() => setPocketGrid(['', '', '', ''])}
                  className="text-xs text-slate-400 hover:text-white"
                >
                  Clear Grid
                </button>
              </div>
              <div className="flex items-center gap-4">
                <div className="grid grid-cols-2 gap-2">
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
                      className="flex h-14 w-14 items-center justify-center rounded-xl border border-[#24325C] bg-[#0B1126] hover:border-cyan-400"
                    >
                      {cellId && <ItemIcon itemId={cellId} className="h-9 w-9" />}
                    </button>
                  ))}
                </div>
                <span className="text-xl font-bold text-slate-400">→</span>
                <button
                  type="button"
                  disabled={!pocketRecipe}
                  onClick={() => {
                    if (session.craftFromGrid(pocketGrid, 2)) {
                      setPocketGrid(['', '', '', '']);
                    }
                  }}
                  className={`flex h-16 w-16 flex-col items-center justify-center rounded-xl border ${
                    pocketRecipe
                      ? 'border-emerald-400 bg-emerald-500/15 hover:bg-emerald-500/25'
                      : 'border-[#24325C] bg-[#0B1126] opacity-50'
                  }`}
                >
                  {pocketRecipe && (
                    <>
                      <ItemIcon itemId={pocketRecipe.resultItemId} className="h-9 w-9" />
                      <span className="text-[10px] font-bold text-emerald-300">
                        x{pocketRecipe.resultCount}
                      </span>
                    </>
                  )}
                </button>
              </div>
              <p className="mt-3 text-[11px] font-bold text-slate-400">TAP INGREDIENT TO STAMP INTO GRID:</p>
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
                      className={`flex items-center gap-1 rounded-lg border px-2 py-1 text-[11px] ${
                        pickerItem === id ? 'border-cyan-400 bg-cyan-500/20' : 'border-[#24325C] bg-[#0B1126]'
                      }`}
                    >
                      <ItemIcon itemId={id} className="h-5 w-5" />
                      <span className="text-slate-200">{itemById.get(id)?.name}</span>
                    </button>
                  ))}
              </div>
            </div>

            <div className="space-y-2">
              <p className="text-xs font-bold text-slate-400">QUICK 2×2 RECIPES</p>
              <div className="cosmo-scroll max-h-72 space-y-1.5 overflow-y-auto pr-1">
                {craft2x2Recipes.map((r) => {
                  const res = itemById.get(r.resultItemId);
                  const canCraft =
                    isCreative ||
                    Object.entries(r.ingredients).every(
                      ([id, req]) => countItemInSlots(slots, id) >= req
                    );
                  return (
                    <div
                      key={r.id}
                      className="flex items-center justify-between rounded-xl border border-[#24325C] bg-[#111A36] px-3 py-2"
                    >
                      <div className="flex items-center gap-2.5">
                        <ItemIcon itemId={r.resultItemId} className="h-7 w-7" />
                        <div>
                          <p className="text-xs font-bold text-white">
                            {res?.name || r.resultItemId} ×{r.resultCount}
                          </p>
                          <p className="text-[10px] text-slate-400">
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
                        className={`rounded-lg px-3 py-1.5 text-xs font-bold ${
                          canCraft
                            ? 'bg-cyan-400 text-[#050816] hover:bg-cyan-300'
                            : 'bg-slate-800 text-slate-500'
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
            <div className="relative">
              <Search className="pointer-events-none absolute top-3 left-3 h-4 w-4 text-cyan-400" />
              <input
                type="text"
                value={creativeQuery}
                onChange={(e) => setCreativeQuery(e.target.value)}
                placeholder="Search all blocks, Redstone, suits, Obsidian, Plasma Cannon..."
                className="h-10 w-full rounded-xl border border-[#24325C] bg-[#111A36] pr-3 pl-9 text-xs text-white outline-none focus:border-cyan-400"
              />
            </div>
            <div className="cosmo-scroll grid max-h-80 grid-cols-2 gap-2 overflow-y-auto pr-1 sm:grid-cols-3 md:grid-cols-4">
              {creativeItems.map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => session.giveCreativeItem(item.id, item.maxStack > 1 ? 64 : 1)}
                  className="flex items-center gap-2 rounded-xl border border-[#24325C] bg-[#111A36] p-2 text-left transition hover:border-violet-400"
                >
                  <ItemIcon itemId={item.id} className="h-7 w-7 shrink-0" />
                  <div className="min-w-0">
                    <p className="truncate text-xs font-bold text-white">{item.name}</p>
                    <p className="text-[10px] text-violet-300">+{item.maxStack > 1 ? 64 : 1}</p>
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
                  Object.entries(r.ingredients).every(
                    ([id, req]) => countItemInSlots(slots, id) >= req
                  );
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
                          canCraft
                            ? 'bg-cyan-400 text-[#050816] hover:bg-cyan-300'
                            : 'bg-slate-800 text-slate-500'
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
                    <span className="absolute right-1 bottom-0.5 text-[10px] font-bold text-white">
                      {slot.count}
                    </span>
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
              Max HP {profile.effectiveMaxHealth ?? profile.maxHealth} • Max O₂ {profile.effectiveMaxOxygen ?? 20} • Armor {profile.armorPoints ?? 0}/30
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
              Place Redstone Dust as wire, flip Levers or place Redstone Torches to power Lamps, Pistons, TNT, and Plasma Dispensers!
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
            onClick={() => onOpenModal('ENDER_POKEDEX')}
            className="flex items-center gap-1.5 rounded-xl bg-violet-500 px-3.5 py-2 text-xs font-extrabold text-white hover:bg-violet-400"
          >
            <Sparkles className="h-4 w-4" /> ENDER POKÉ-TEAM (1,025)
          </button>
        </div>

        <div className="space-y-2.5">
          {catalog.planets.map((p) => {
            const unlocked = isCreative || unlockedPlanets.includes(p.id);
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
                  {!unlocked && unlockKeyName && (
                    <p className="text-[11px] font-semibold text-cyan-300">
                      Unlock: Craft {unlockKeyName}
                    </p>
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
                      current
                        ? 'bg-slate-800 text-slate-400'
                        : 'bg-cyan-400 text-[#050816] hover:bg-cyan-300'
                    }`}
                  >
                    <Rocket className="h-4 w-4" />
                    {current ? 'HERE' : 'WARP'}
                  </button>
                ) : (
                  <span className="inline-flex items-center gap-1 text-xs font-bold text-slate-500">
                    <Lock className="h-4 w-4" /> LOCKED
                  </span>
                )}
              </div>
            );
          })}
        </div>
      </Shell>
    );
  }

  if (modal === 'ENDER_POKEDEX') {
    const pokemonList = searchEnderPokemon(pokedexQuery, 120);
    return (
      <Shell title="ENDER POKÉ-TEAM (ALL 1,025 NATIONAL POKÉDEX)" accentClass="text-violet-400 border-violet-400/40" onClose={onClose}>
        <div className="space-y-3">
          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => {
                session.summonBoss();
                onClose();
              }}
              className="rounded-xl bg-violet-500 px-3.5 py-2 text-xs font-extrabold text-white hover:bg-violet-400"
            >
              SUMMON ENDER POKÉMON TEAM BOSS
            </button>
            <button
              type="button"
              onClick={() => {
                session.summonVerityWarden();
                onClose();
              }}
              className="rounded-xl bg-[#00F5D4] px-3.5 py-2 text-xs font-extrabold text-[#050816]"
            >
              SUMMON VERITY WARDEN
            </button>
          </div>
          <div className="relative">
            <Search className="pointer-events-none absolute top-2.5 left-3 h-4 w-4 text-cyan-400" />
            <input
              type="text"
              value={pokedexQuery}
              onChange={(e) => setPokedexQuery(e.target.value)}
              placeholder="Search all 1,025 Pokémon by name or #Dex (e.g. Pikachu, Rayquaza, 384, Pecharunt)..."
              className="h-10 w-full rounded-xl border border-[#24325C] bg-[#111A36] pr-3 pl-9 text-xs text-white outline-none focus:border-violet-400"
            />
          </div>
          <div className="cosmo-scroll max-h-80 space-y-1.5 overflow-y-auto pr-1">
            {pokemonList.map((sp) => (
              <div
                key={sp.dex}
                className="flex items-center justify-between gap-2 rounded-xl border border-[#24325C] bg-[#111A36] px-3 py-2"
              >
                <div className="flex items-center gap-2.5">
                  <span
                    className="h-4 w-4 rounded-full border border-white/30"
                    style={{ backgroundColor: sp.primaryHex }}
                  />
                  <div>
                    <p className="text-xs font-bold text-white">
                      {sp.formatted} {sp.name}
                    </p>
                    <p className="text-[10px] text-slate-400">
                      {sp.typeBadge} • Move: {sp.move}
                    </p>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => {
                    session.summonEnderPokemon(sp.dex);
                    onClose();
                  }}
                  className="rounded-lg bg-violet-500 px-3 py-1 text-[11px] font-bold text-white hover:bg-violet-400"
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

  // PAUSE Modal
  return (
    <Shell title="GAME PAUSED" maxWidth="max-w-md" onClose={onClose}>
      <div className="space-y-3">
        <div className="flex items-center justify-between rounded-xl border border-[#24325C] bg-[#111A36] px-3.5 py-2.5">
          <span className="text-sm font-semibold text-white">Game Mode</span>
          <button
            type="button"
            onClick={() => session.setGameMode(isCreative ? 'SURVIVAL' : 'CREATIVE')}
            className="rounded-xl bg-violet-500 px-3 py-1.5 text-xs font-bold text-white hover:bg-violet-400"
          >
            {profile.gameMode} (Switch)
          </button>
        </div>

        <button
          type="button"
          onClick={() => session.toggleMusic()}
          className="flex w-full items-center justify-between rounded-xl border border-[#24325C] bg-[#111A36] px-3.5 py-2.5 text-sm font-semibold text-white"
        >
          <span>Background Music</span>
          <span className={profile.musicEnabled ? 'text-cyan-400' : 'text-slate-500'}>
            {profile.musicEnabled ? 'ON' : 'OFF'}
          </span>
        </button>

        <button
          type="button"
          onClick={() => session.toggleSfx()}
          className="flex w-full items-center justify-between rounded-xl border border-[#24325C] bg-[#111A36] px-3.5 py-2.5 text-sm font-semibold text-white"
        >
          <span className="flex items-center gap-2">
            <Volume2 className="h-4 w-4 text-cyan-400" /> Sound Effects
          </span>
          <span className={profile.sfxEnabled ? 'text-cyan-400' : 'text-slate-500'}>
            {profile.sfxEnabled ? 'ON' : 'OFF'}
          </span>
        </button>

        <button
          type="button"
          onClick={() => session.toggleCameraMode()}
          className="flex w-full items-center justify-between rounded-xl border border-[#24325C] bg-[#111A36] px-3.5 py-2.5 text-sm font-semibold text-white"
        >
          <span>Third-Person Camera (V)</span>
          <span className={profile.thirdPersonCamera ? 'text-cyan-400' : 'text-slate-500'}>
            {profile.thirdPersonCamera ? '3RD PERSON' : '1ST PERSON'}
          </span>
        </button>

        <button
          type="button"
          onClick={onClose}
          className="h-12 w-full rounded-xl bg-cyan-400 text-sm font-extrabold text-[#050816] hover:bg-cyan-300"
        >
          RESUME GAME
        </button>
        <button
          type="button"
          onClick={onSaveAndMenu}
          className="h-11 w-full rounded-xl border border-[#24325C] bg-[#111A36] text-sm font-bold text-slate-200 hover:border-cyan-400"
        >
          SAVE & RETURN TO MENU
        </button>
        <button
          type="button"
          onClick={onLogout}
          className="h-11 w-full rounded-xl border border-rose-500/40 bg-rose-950/30 text-sm font-bold text-rose-300 hover:bg-rose-950/60"
        >
          LOGOUT
        </button>
      </div>
    </Shell>
  );
};
