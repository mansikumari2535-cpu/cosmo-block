import { CosmoWebBridge } from 'cosmo-shared';
import type { GameCatalogData, PokemonEntry } from '../types/cosmo';

const bridge = CosmoWebBridge.getInstance();
let cachedCatalog: GameCatalogData | null = null;

export function getSharedCatalog(): GameCatalogData {
  if (!cachedCatalog) {
    cachedCatalog = JSON.parse(bridge.getCatalogJson()) as GameCatalogData;
  }
  return cachedCatalog;
}

export function searchEnderPokemon(query: string, limit = 80): PokemonEntry[] {
  return JSON.parse(bridge.searchPokemonJson(query, limit)) as PokemonEntry[];
}

export { bridge as cosmoBridge };
