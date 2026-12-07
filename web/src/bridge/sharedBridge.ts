import { CosmoWebBridge } from 'cosmo-shared';
import type { CharacterDef, CustomCharacterPresets, GameCatalogData } from '../types/cosmo';

const bridge = CosmoWebBridge.getInstance();
let cachedCatalog: GameCatalogData | null = null;
let cachedCharacters: CharacterDef[] | null = null;
let cachedCustomPresets: CustomCharacterPresets | null = null;

export function getSharedCatalog(): GameCatalogData {
  if (!cachedCatalog) {
    cachedCatalog = JSON.parse(bridge.getCatalogJson()) as GameCatalogData;
  }
  return cachedCatalog;
}

export function getCharactersCatalog(): CharacterDef[] {
  if (!cachedCharacters) {
    cachedCharacters = JSON.parse(bridge.getCharactersCatalogJson()) as CharacterDef[];
  }
  return cachedCharacters;
}

export function getCustomCharacterPresets(): CustomCharacterPresets {
  if (!cachedCustomPresets) {
    cachedCustomPresets = JSON.parse(bridge.getCustomCharacterPresetsJson()) as CustomCharacterPresets;
  }
  return cachedCustomPresets;
}

export function getCharacterPreviewParts(
  characterId: string,
  animTimeSec: number,
  animMode: string,
  yawRad: number,
  customEncoded = ''
): Float32Array {
  return bridge.getCharacterPreviewParts(characterId, animTimeSec, animMode, yawRad, customEncoded);
}

export function getMobAtlasData(): { size: number; rgba: Uint8Array } {
  const size = bridge.getMobAtlasSize();
  const signed = bridge.getMobAtlasRgba();
  return {
    size,
    rgba: new Uint8Array(signed.buffer, signed.byteOffset, signed.byteLength),
  };
}

export { bridge as cosmoBridge };
