import { CosmoWebBridge } from 'cosmo-shared';
import type { CharacterDef, GameCatalogData, PokemonEntry } from '../types/cosmo';

const bridge = CosmoWebBridge.getInstance();
let cachedCatalog: GameCatalogData | null = null;
let cachedCharacters: CharacterDef[] | null = null;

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

export function getCharacterPreviewParts(
  characterId: string,
  animTimeSec: number,
  animMode: string,
  yawRad: number
): Float32Array {
  return bridge.getCharacterPreviewParts(characterId, animTimeSec, animMode, yawRad);
}

export function getMobAtlasData(): { size: number; rgba: Uint8Array } {
  const size = bridge.getMobAtlasSize();
  const signed = bridge.getMobAtlasRgba();
  return {
    size,
    rgba: new Uint8Array(signed.buffer, signed.byteOffset, signed.byteLength),
  };
}

export function searchEnderPokemon(query: string, limit = 80): PokemonEntry[] {
  return JSON.parse(bridge.searchPokemonJson(query, limit)) as PokemonEntry[];
}

export { bridge as cosmoBridge };
