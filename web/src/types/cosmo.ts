export interface CatalogItem {
  id: string;
  name: string;
  category:
    | 'BLOCK'
    | 'TOOL'
    | 'WEAPON'
    | 'THROWABLE'
    | 'SPECIAL'
    | 'ARMOR'
    | 'SUIT'
    | 'FOOD'
    | 'MATERIAL'
    | 'TECH';
  maxStack: number;
  blockId: number;
  toolType: string;
  toolTier: number;
  attackDamage: number;
  miningPower: number;
  armorDefense: number;
  armorSlot: '' | 'HELMET' | 'CHESTPLATE' | 'LEGGINGS' | 'BOOTS';
  suitTier: number;
  suitMaxHpBonus: number;
  foodRestore: number;
  healRestore: number;
  fuelTicks: number;
  magazineSize?: number;
  ammoItemId?: string;
  isThrowable?: boolean;
  fireRateSeconds?: number;
  colorHex: string;
}

export interface BossDef {
  id: string;
  name: string;
  title: string;
  maxHp: number;
  abilityName: string;
}

export interface PlanetDef {
  id: string;
  name: string;
  subtitle: string;
  description: string;
  order: number;
  hasOxygen: boolean;
  gravity: number;
  hasDayNight: boolean;
  requiredSuitTier: number;
  hazardLabel: string;
  unlockKeyItemId: string;
  themeHex: string;
  fogDensity: number;
  boss: BossDef;
}

export interface CraftingRecipe {
  id: string;
  resultItemId: string;
  resultCount: number;
  category: string;
  requiresTable: boolean;
  gridSize: number;
  ingredients: Record<string, number>;
  pattern: string[];
  patternKey: Record<string, string>;
}

export interface SmeltingRecipe {
  inputId: string;
  outputId: string;
  outputCount: number;
  xpReward: number;
}

export interface MissionDef {
  id: string;
  title: string;
  description: string;
  rewardXp: number;
}

export interface UpgradeLevelCost {
  xp: number;
  mats: Record<string, number>;
}

export interface UpgradeTrackDef {
  id: 'mining' | 'combat' | 'armor' | 'suit' | 'furnace';
  title: string;
  bonus: string;
  levels: UpgradeLevelCost[];
}

export interface GameCatalogData {
  items: CatalogItem[];
  planets: PlanetDef[];
  recipes: CraftingRecipe[];
  smelting: SmeltingRecipe[];
  missions: MissionDef[];
  upgradeTracks: UpgradeTrackDef[];
}

export interface InventorySlot {
  itemId: string;
  count: number;
}

export type GraphicsQuality = 'LOW' | 'MEDIUM' | 'HIGH';

export interface CharacterDef {
  id: string;
  number: number;
  name: string;
  title: string;
  description: string;
  category: string;
  categoryLabel: string;
  rarity: string;
  rarityLabel: string;
  unlockedByDefault: boolean;
  unlockSummary: string;
  passivePerkTitle: string;
  passivePerkSummary: string;
  activeAbilityTitle: string;
  activeAbilitySummary: string;
  abilityCooldownSec: number;
  hasActiveAbility: boolean;
  primaryHex: string;
  secondaryHex: string;
  accentHex: string;
  visorHex: string;
  skinHex: string;
  hairHex: string;
  accessory: string;
}

export interface CommanderProfileApi {
  accountId?: number;
  commanderName: string;
  gameMode: 'SURVIVAL' | 'CREATIVE';
  activePlanetId: string;
  equippedSuitId: string;
  equippedToolId: string;
  xp: number;
  level: number;
  health: number;
  maxHealth: number;
  effectiveMaxHealth?: number;
  effectiveMaxOxygen?: number;
  armorPoints?: number;
  hunger: number;
  helmetId: string;
  chestplateId: string;
  leggingsId: string;
  bootsId: string;
  unlockedPlanetsCsv: string;
  defeatedBossesCsv: string;
  completedMissionsCsv: string;
  unlockedAchievementsCsv: string;
  slotsEncoded: string;
  chestEncoded: string;
  furnaceInEncoded: string;
  furnaceFuelEncoded: string;
  furnaceOutEncoded: string;
  musicEnabled: boolean;
  sfxEnabled: boolean;
  thirdPersonCamera: boolean;
  pickaxeUpgrade: number;
  weaponUpgrade: number;
  armorUpgrade: number;
  suitUpgrade: number;
  furnaceUpgrade: number;
  selectedHotbarIndex?: number;
  selectedCharacterId?: string;
  unlockedCharactersCsv?: string;
  customCharacterEncoded?: string;
  graphicsQuality?: GraphicsQuality;
  musicVolume?: number;
  sfxVolume?: number;
  lookSensitivity?: number;
  touchControlsEnabled?: boolean;
}

export interface SavedWorldMeta {
  worldId: string;
  name: string;
  seed: number;
  gameMode: 'SURVIVAL' | 'CREATIVE';
  activePlanetId: string;
  createdAtMs: number;
  lastPlayedAtMs: number;
}

export interface HudSnapshot {
  health: number;
  maxHealth: number;
  hunger: number;
  oxygen: number;
  maxOxygen: number;
  armorPoints: number;
  isSubmerged: boolean;
  oxygenDraining: boolean;
  activeBossName: string | null;
  activeBossTitle: string | null;
  activeBossHp: number;
  activeBossMaxHp: number;
  bossAbilityBanner: string | null;
  targetBlockName: string | null;
  miningProgress: number;
  nearLaunchpad: boolean;
  nearChest: boolean;
  hazardActive: boolean;
  dayTimeNormalized: number;
  dayPhaseLabel: string;
  isNight: boolean;
  biomeName: string;
  playerX: number;
  playerY: number;
  playerZ: number;
  flyMode: boolean;
  fastMode?: boolean;
  noclipMode?: boolean;
  interactRange?: number;
  entityCount?: number;
  targetBlockLight?: number;
  worldSeed?: number;
  yawDeg?: number;
  pitchDeg?: number;
  sprintMode: boolean;
  sneakMode: boolean;
  thirdPerson: boolean;
  heldItemId?: string;
  heldItemName?: string;
  isHeldBlaster?: boolean;
  isHeldThrowable?: boolean;
  isHeldSpecialUsable?: boolean;
  heldClipAmmo?: number;
  heldClipMax?: number;
  reserveAmmoCount?: number;
  isReloading?: boolean;
  reloadProgress?: number;
  selectedCharacterId?: string;
  characterName?: string;
  abilityName?: string;
  hasActiveAbility?: boolean;
  abilityCooldownRemaining?: number;
  cloakActive?: boolean;
  scannedTargetInfo?: string | null;
  ambientVisionBoost?: number;
  graphicsQuality?: GraphicsQuality;
}

export interface AtmosphereState {
  skyTop: [number, number, number];
  skyHorizon: [number, number, number];
  fog: [number, number, number];
  ambient: [number, number, number];
  glow: [number, number, number];
  glowStrength: number;
  sunColor: [number, number, number];
  starAlpha: number;
  sunDir: [number, number, number];
  lightDir: [number, number, number];
  fogDensity: number;
}

export const CUSTOM_CHARACTER_ID = 'custom_player';

export interface CustomColorPreset {
  label: string;
  hex: string;
  argb: number;
}

export interface CustomOptionPreset {
  id: string;
  label: string;
}

export interface CustomCharacterPresets {
  skinPresets: CustomColorPreset[];
  hairPresets: CustomColorPreset[];
  eyePresets: CustomColorPreset[];
  outfitPresets: CustomColorPreset[];
  hairStyles: CustomOptionPreset[];
  faceStyles: CustomOptionPreset[];
  accessories: CustomOptionPreset[];
}

export interface CustomCharacterConfig {
  name: string;
  skinHex: string;
  hairStyle: string;
  hairHex: string;
  faceStyle: string;
  eyeHex: string;
  shirtHex: string;
  pantsHex: string;
  bootHex: string;
  accentHex: string;
  accessory: string;
}

export const DEFAULT_CUSTOM_CHARACTER: CustomCharacterConfig = {
  name: 'My Hero',
  skinHex: '#e2b592',
  hairStyle: 'SPIKY',
  hairHex: '#3e2723',
  faceStyle: 'HEROIC',
  eyeHex: '#38bdf8',
  shirtHex: '#2563eb',
  pantsHex: '#1e293b',
  bootHex: '#0f172a',
  accentHex: '#00f5d4',
  accessory: 'NONE',
};

function sanitizeCustomName(raw: string): string {
  const cleaned = raw.trim().replace(/[|=\r\n]/g, '').slice(0, 24);
  return cleaned || 'My Hero';
}

function toArgbHex(hex: string, fallback: string): string {
  const cleaned = (hex || '').trim().replace(/^#/, '').replace(/^0x/i, '');
  const six = cleaned.length === 8 ? cleaned.slice(2) : cleaned.length === 6 ? cleaned : fallback.replace(/^#/, '');
  return `FF${six.toUpperCase()}`;
}

function fromEncodedHex(raw: string | undefined, fallback: string): string {
  if (!raw) return fallback;
  const cleaned = raw.trim().replace(/^#/, '').replace(/^0x/i, '');
  if (/^[0-9a-fA-F]{8}$/.test(cleaned)) return `#${cleaned.slice(2).toLowerCase()}`;
  if (/^[0-9a-fA-F]{6}$/.test(cleaned)) return `#${cleaned.toLowerCase()}`;
  return fallback;
}

export function encodeCustomCharacterConfig(cfg: CustomCharacterConfig): string {
  const cleanName = sanitizeCustomName(cfg.name);
  return [
    `n=${cleanName}`,
    `sk=${toArgbHex(cfg.skinHex, DEFAULT_CUSTOM_CHARACTER.skinHex)}`,
    `hs=${cfg.hairStyle || DEFAULT_CUSTOM_CHARACTER.hairStyle}`,
    `hc=${toArgbHex(cfg.hairHex, DEFAULT_CUSTOM_CHARACTER.hairHex)}`,
    `fs=${cfg.faceStyle || DEFAULT_CUSTOM_CHARACTER.faceStyle}`,
    `ec=${toArgbHex(cfg.eyeHex, DEFAULT_CUSTOM_CHARACTER.eyeHex)}`,
    `sh=${toArgbHex(cfg.shirtHex, DEFAULT_CUSTOM_CHARACTER.shirtHex)}`,
    `pa=${toArgbHex(cfg.pantsHex, DEFAULT_CUSTOM_CHARACTER.pantsHex)}`,
    `bo=${toArgbHex(cfg.bootHex, DEFAULT_CUSTOM_CHARACTER.bootHex)}`,
    `ac=${toArgbHex(cfg.accentHex, DEFAULT_CUSTOM_CHARACTER.accentHex)}`,
    `ax=${cfg.accessory || DEFAULT_CUSTOM_CHARACTER.accessory}`,
  ].join('|');
}

export function decodeCustomCharacterConfig(raw?: string | null): CustomCharacterConfig {
  if (!raw || !raw.trim()) return { ...DEFAULT_CUSTOM_CHARACTER };
  const map = new Map<string, string>();
  for (const part of raw.split('|')) {
    const eq = part.indexOf('=');
    if (eq > 0 && eq < part.length - 1) {
      map.set(part.slice(0, eq), part.slice(eq + 1));
    }
  }
  return {
    name: sanitizeCustomName(map.get('n') || DEFAULT_CUSTOM_CHARACTER.name),
    skinHex: fromEncodedHex(map.get('sk'), DEFAULT_CUSTOM_CHARACTER.skinHex),
    hairStyle: map.get('hs') || DEFAULT_CUSTOM_CHARACTER.hairStyle,
    hairHex: fromEncodedHex(map.get('hc'), DEFAULT_CUSTOM_CHARACTER.hairHex),
    faceStyle: map.get('fs') || DEFAULT_CUSTOM_CHARACTER.faceStyle,
    eyeHex: fromEncodedHex(map.get('ec'), DEFAULT_CUSTOM_CHARACTER.eyeHex),
    shirtHex: fromEncodedHex(map.get('sh'), DEFAULT_CUSTOM_CHARACTER.shirtHex),
    pantsHex: fromEncodedHex(map.get('pa'), DEFAULT_CUSTOM_CHARACTER.pantsHex),
    bootHex: fromEncodedHex(map.get('bo'), DEFAULT_CUSTOM_CHARACTER.bootHex),
    accentHex: fromEncodedHex(map.get('ac'), DEFAULT_CUSTOM_CHARACTER.accentHex),
    accessory: map.get('ax') || DEFAULT_CUSTOM_CHARACTER.accessory,
  };
}

export function decodeSlotsString(encoded: string, expectedSize: number): InventorySlot[] {
  const parts = encoded ? encoded.split(';') : [];
  const out: InventorySlot[] = [];
  for (let i = 0; i < expectedSize; i++) {
    const token = parts[i] || '';
    if (!token) {
      out.push({ itemId: '', count: 0 });
    } else {
      const [id, rawCnt] = token.split(':');
      const count = parseInt(rawCnt || '1', 10);
      if (!id || !Number.isFinite(count) || count <= 0) {
        out.push({ itemId: '', count: 0 });
      } else {
        out.push({ itemId: id, count });
      }
    }
  }
  return out;
}

export function decodeCsvList(csv: string): string[] {
  if (!csv) return [];
  return csv
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean);
}
