import type { CommanderProfileApi, SavedWorldMeta } from '../types/cosmo';

export interface AuthAccount {
  accountId: number;
  username: string;
}

export interface AuthPayload {
  account: AuthAccount;
  token?: string;
  profile: CommanderProfileApi;
}

export interface WorldDeltaPayload {
  worldId?: string;
  planetId: string;
  seed: number;
  deltas: Record<string, number>;
}

const API_BASE = ((import.meta as unknown as { env?: Record<string, string | undefined> }).env?.VITE_API_BASE_URL || '')
  .trim()
  .replace(/\/+$/, '');

const SESSION_TOKEN_KEY = 'cosmo_block_api_token';

function loadInitialToken(): string | null {
  try {
    if (API_BASE && typeof window !== 'undefined' && window.sessionStorage) {
      return window.sessionStorage.getItem(SESSION_TOKEN_KEY);
    }
  } catch {
    // Ignore storage restriction
  }
  return null;
}

let memoryBearerToken: string | null = loadInitialToken();

function setSessionToken(token: string | null) {
  memoryBearerToken = token;
  try {
    if (API_BASE && typeof window !== 'undefined' && window.sessionStorage) {
      if (token) window.sessionStorage.setItem(SESSION_TOKEN_KEY, token);
      else window.sessionStorage.removeItem(SESSION_TOKEN_KEY);
    }
  } catch {
    // Ignore storage restriction
  }
}

function buildApiUrl(path: string): string {
  return API_BASE ? `${API_BASE}${path}` : path;
}

async function apiFetch<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  headers.set('Content-Type', 'application/json');
  headers.set('X-Requested-With', 'cosmo-block-web');
  if (memoryBearerToken) {
    headers.set('Authorization', `Bearer ${memoryBearerToken}`);
  }

  const res = await fetch(buildApiUrl(path), {
    ...init,
    headers,
    credentials: 'include',
  });
  const data = (await res.json().catch(() => ({}))) as Record<string, unknown>;
  if (!res.ok) {
    const msg = typeof data.error === 'string' ? data.error : `Request failed (${res.status})`;
    throw new Error(msg);
  }
  return data as T;
}

export const cosmoApi = {
  async me(): Promise<AuthPayload | null> {
    try {
      return await apiFetch<AuthPayload>('/api/auth/me');
    } catch {
      return null;
    }
  },

  async register(username: string, password: string, confirmPassword: string): Promise<AuthPayload> {
    const payload = await apiFetch<AuthPayload>('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, password, confirmPassword }),
    });
    if (payload.token) setSessionToken(payload.token);
    return payload;
  },

  async login(username: string, password: string): Promise<AuthPayload> {
    const payload = await apiFetch<AuthPayload>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    });
    if (payload.token) setSessionToken(payload.token);
    return payload;
  },

  async logout(): Promise<void> {
    await apiFetch<{ ok: boolean }>('/api/auth/logout', { method: 'POST' }).catch(() => {});
    setSessionToken(null);
  },

  async saveProfile(profile: CommanderProfileApi): Promise<void> {
    await apiFetch('/api/profile', {
      method: 'PUT',
      body: JSON.stringify(profile),
    });
  },

  async listWorlds(): Promise<SavedWorldMeta[]> {
    const res = await apiFetch<{ worlds: SavedWorldMeta[] }>('/api/worlds');
    return res.worlds || [];
  },

  async createWorld(input: {
    name: string;
    seed?: string;
    gameMode: 'SURVIVAL' | 'CREATIVE';
    planetId?: string;
  }): Promise<SavedWorldMeta> {
    const res = await apiFetch<{ world: SavedWorldMeta }>('/api/worlds', {
      method: 'POST',
      body: JSON.stringify(input),
    });
    return res.world;
  },

  async updateWorld(
    worldId: string,
    patch: { name?: string; gameMode?: 'SURVIVAL' | 'CREATIVE'; activePlanetId?: string }
  ): Promise<SavedWorldMeta> {
    const res = await apiFetch<{ world: SavedWorldMeta }>(`/api/worlds/${encodeURIComponent(worldId)}`, {
      method: 'PUT',
      body: JSON.stringify(patch),
    });
    return res.world;
  },

  async deleteWorld(worldId: string): Promise<void> {
    await apiFetch<{ ok: boolean }>(`/api/worlds/${encodeURIComponent(worldId)}`, { method: 'DELETE' });
  },

  async loadWorldDelta(planetId: string, worldId = 'default'): Promise<WorldDeltaPayload> {
    const qs = worldId && worldId !== 'default' ? `?worldId=${encodeURIComponent(worldId)}` : '';
    return apiFetch<WorldDeltaPayload>(`/api/world/${encodeURIComponent(planetId)}${qs}`);
  },

  async saveWorldDelta(
    planetId: string,
    seed: number,
    deltas: Record<string, number>,
    worldId = 'default'
  ): Promise<void> {
    const qs = worldId && worldId !== 'default' ? `?worldId=${encodeURIComponent(worldId)}` : '';
    await apiFetch(`/api/world/${encodeURIComponent(planetId)}${qs}`, {
      method: 'PUT',
      body: JSON.stringify({ seed, deltas }),
    });
  },
};
