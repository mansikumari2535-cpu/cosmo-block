import type { CommanderProfileApi } from '../types/cosmo';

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
  planetId: string;
  seed: number;
  deltas: Record<string, number>;
}

// Held strictly in JS memory; persisted across refreshes via HttpOnly SameSite cookie
let memoryBearerToken: string | null = null;

async function apiFetch<T>(url: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  headers.set('Content-Type', 'application/json');
  headers.set('X-Requested-With', 'cosmo-block-web');
  if (memoryBearerToken) {
    headers.set('Authorization', `Bearer ${memoryBearerToken}`);
  }

  const res = await fetch(url, {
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
    if (payload.token) memoryBearerToken = payload.token;
    return payload;
  },

  async login(username: string, password: string): Promise<AuthPayload> {
    const payload = await apiFetch<AuthPayload>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    });
    if (payload.token) memoryBearerToken = payload.token;
    return payload;
  },

  async logout(): Promise<void> {
    await apiFetch<{ ok: boolean }>('/api/auth/logout', { method: 'POST' }).catch(() => {});
    memoryBearerToken = null;
  },

  async saveProfile(profile: CommanderProfileApi): Promise<void> {
    await apiFetch('/api/profile', {
      method: 'PUT',
      body: JSON.stringify(profile),
    });
  },

  async loadWorldDelta(planetId: string): Promise<WorldDeltaPayload> {
    return apiFetch<WorldDeltaPayload>(`/api/world/${encodeURIComponent(planetId)}`);
  },

  async saveWorldDelta(planetId: string, seed: number, deltas: Record<string, number>): Promise<void> {
    await apiFetch(`/api/world/${encodeURIComponent(planetId)}`, {
      method: 'PUT',
      body: JSON.stringify({ seed, deltas }),
    });
  },
};
