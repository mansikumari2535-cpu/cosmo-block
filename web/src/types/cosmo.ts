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

export interface PokemonEntry {
  dex: number;
  formatted: string;
  name: string;
  typeBadge: string;
  primaryHex: string;
  accentHex: string;
  move: string;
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
