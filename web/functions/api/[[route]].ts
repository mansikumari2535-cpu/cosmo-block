import type {
  D1Database,
  PagesFunction,
  Request as CfRequest,
  Response as CfResponse,
} from '@cloudflare/workers-types';

export interface Env {
  DB: D1Database;
  ALLOWED_ORIGINS?: string;
}

interface AccountRow {
  id: number;
  username: string;
  username_lower: string;
  password_hash: string;
  created_at_ms: number;
}

interface SessionRow {
  token_hash: string;
  account_id: number;
  expires_at_ms: number;
}

interface ProfileRow {
  account_id: number;
  commander_name: string;
  game_mode: string;
  active_planet_id: string;
  equipped_suit_id: string;
  equipped_tool_id: string;
  xp: number;
  level: number;
  health: number;
  max_health: number;
  hunger: number;
  helmet_id: string;
  chestplate_id: string;
  leggings_id: string;
  boots_id: string;
  unlocked_planets_csv: string;
  defeated_bosses_csv: string;
  completed_missions_csv: string;
  unlocked_achievements_csv: string;
  slots_encoded: string;
  chest_encoded: string;
  furnace_in_encoded: string;
  furnace_fuel_encoded: string;
  furnace_out_encoded: string;
  music_enabled: number;
  sfx_enabled: number;
  third_person_camera: number;
  pickaxe_upgrade: number;
  weapon_upgrade: number;
  armor_upgrade: number;
  suit_upgrade: number;
  furnace_upgrade: number;
  selected_character_id?: string;
  unlocked_characters_csv?: string;
  custom_character_encoded?: string;
  graphics_quality?: string;
  music_volume?: number;
  sfx_volume?: number;
  look_sensitivity?: number;
  touch_controls_enabled?: number;
  updated_at_ms: number;
}

interface DeltaRow {
  composite_key: string;
  account_id: number;
  planet_id: string;
  seed: number;
  deltas_encoded: string;
  updated_at_ms: number;
}

interface SavedWorldRow {
  id: string;
  account_id: number;
  name: string;
  seed: number;
  game_mode: string;
  active_planet_id: string;
  created_at_ms: number;
  last_played_at_ms: number;
}

const USERNAME_REGEX = /^[A-Za-z0-9_-]{3,24}$/;
const PLANET_IDS = new Set([
  'mercury',
  'venus',
  'earth',
  'moon',
  'mars',
  'jupiter',
  'saturn',
  'uranus',
  'neptune',
  'nether',
  'end',
  'sun',
]);
const CHARACTER_IDS = new Set([
  'alex_nova',
  'luna_star',
  'orion',
  'blaze',
  'byte',
  'zorak',
  'dr_atom',
  'nova',
  'rex',
  'shadow',
  'frost',
  'inferno',
  'skyler',
  'terra',
  'eclipse',
  'titan',
  'pixel',
  'cipher',
  'phantom',
  'zenith',
  'custom_player',
]);
const SESSION_COOKIE_NAME = 'cosmo_session';
const SESSION_TTL_MS = 30 * 24 * 60 * 60 * 1000;
const DEFAULT_SLOTS =
  'tool_wood_pick:1;weapon_wood_sword:1;OAK_PLANKS:16;TORCH:8;CRAFTING_TABLE:1;APPLE:4;weapon_plasma_pistol:1;ammo_energy_cell:32;throw_fizz_bottle:6;throw_smooth_stone:8;;;;;;;;;;;;;;;;;;;;;;;;;;';
const DEFAULT_UNLOCKED_CHARACTERS = 'alex_nova,luna_star,orion,blaze';

function resolveAllowedCorsOrigin(request: CfRequest, env: Env): string | null {
  const origin = request.headers.get('Origin');
  if (!origin) return null;
  try {
    const reqOrigin = new URL(request.url).origin;
    if (origin === reqOrigin) return origin;
    const parsed = new URL(origin);
    const host = parsed.hostname.toLowerCase();
    const proto = parsed.protocol;

    if (env.ALLOWED_ORIGINS) {
      const configured = env.ALLOWED_ORIGINS.split(',').map((s) => s.trim()).filter(Boolean);
      if (configured.includes(origin)) return origin;
    }

    if ((proto === 'http:' || proto === 'https:') && (host === 'localhost' || host === '127.0.0.1')) {
      return origin;
    }
    if (proto === 'https:' && (host.endsWith('.vercel.app') || host.endsWith('.pages.dev'))) {
      return origin;
    }
  } catch {
    return null;
  }
  return null;
}

function corsHeadersFor(origin: string | null): Record<string, string> {
  if (!origin) return {};
  return {
    'Access-Control-Allow-Origin': origin,
    'Access-Control-Allow-Credentials': 'true',
    'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type, Authorization, X-Requested-With',
    Vary: 'Origin',
  };
}

function jsonResponse(
  data: unknown,
  status = 200,
  extraHeaders?: Record<string, string>,
  corsOrigin: string | null = null
): CfResponse {
  const headers = new Headers({
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store',
  });
  for (const [k, v] of Object.entries(corsHeadersFor(corsOrigin))) {
    headers.set(k, v);
  }
  if (extraHeaders) {
    for (const [k, v] of Object.entries(extraHeaders)) {
      headers.append(k, v);
    }
  }
  return new Response(JSON.stringify(data), {
    status,
    headers: headers as unknown as globalThis.HeadersInit,
  }) as unknown as CfResponse;
}

function bytesToHex(bytes: Uint8Array): string {
  return Array.from(bytes, (b) => b.toString(16).padStart(2, '0')).join('');
}

function hexToBytes(hex: string): Uint8Array {
  const out = new Uint8Array(hex.length / 2);
  for (let i = 0; i < out.length; i++) {
    out[i] = parseInt(hex.slice(i * 2, i * 2 + 2), 16);
  }
  return out;
}

function constantTimeEqual(a: Uint8Array, b: Uint8Array): boolean {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) {
    diff |= a[i] ^ b[i];
  }
  return diff === 0;
}

async function sha256Hex(value: string): Promise<string> {
  const data = new TextEncoder().encode(value);
  const digest = await crypto.subtle.digest('SHA-256', data);
  return bytesToHex(new Uint8Array(digest));
}

async function derivePbkdf2(password: string, salt: Uint8Array, iterations = 100000): Promise<Uint8Array> {
  const keyMaterial = await crypto.subtle.importKey(
    'raw',
    new TextEncoder().encode(password),
    'PBKDF2',
    false,
    ['deriveBits']
  );
  const bits = await crypto.subtle.deriveBits(
    {
      name: 'PBKDF2',
      salt: salt as BufferSource,
      iterations,
      hash: 'SHA-256',
    },
    keyMaterial,
    256
  );
  return new Uint8Array(bits);
}

async function hashPassword(password: string): Promise<string> {
  const salt = new Uint8Array(16);
  crypto.getRandomValues(salt);
  const derived = await derivePbkdf2(password, salt, 100000);
  return `pbkdf2_sha256$100000$${bytesToHex(salt)}$${bytesToHex(derived)}`;
}

async function verifyPassword(password: string, stored: string): Promise<boolean> {
  const parts = stored.split('$');
  if (parts.length !== 4 || parts[0] !== 'pbkdf2_sha256') return false;
  const iterations = parseInt(parts[1], 10);
  if (!Number.isFinite(iterations) || iterations < 10000) return false;
  const salt = hexToBytes(parts[2]);
  const expected = hexToBytes(parts[3]);
  const actual = await derivePbkdf2(password, salt, iterations);
  return constantTimeEqual(actual, expected);
}

function generateSessionToken(): string {
  const buf = new Uint8Array(32);
  crypto.getRandomValues(buf);
  return bytesToHex(buf);
}

function buildSessionCookie(request: CfRequest, token: string, clear = false): string {
  const isHttps = new URL(request.url).protocol === 'https:';
  const maxAge = clear ? 0 : Math.floor(SESSION_TTL_MS / 1000);
  if (isHttps) {
    return `${SESSION_COOKIE_NAME}=${clear ? '' : token}; HttpOnly; Secure; SameSite=None; Partitioned; Path=/; Max-Age=${maxAge}`;
  }
  return `${SESSION_COOKIE_NAME}=${clear ? '' : token}; HttpOnly; SameSite=Lax; Path=/; Max-Age=${maxAge}`;
}

function extractTokenFromRequest(request: CfRequest): { token: string | null; viaCookie: boolean } {
  const auth = request.headers.get('Authorization');
  if (auth && auth.startsWith('Bearer ')) {
    const token = auth.slice(7).trim();
    if (token.length >= 32) return { token, viaCookie: false };
  }
  const cookieHeader = request.headers.get('Cookie') || '';
  for (const part of cookieHeader.split(';')) {
    const idx = part.indexOf('=');
    if (idx > 0) {
      const k = part.slice(0, idx).trim();
      const v = part.slice(idx + 1).trim();
      if (k === SESSION_COOKIE_NAME && v.length >= 32) {
        return { token: v, viaCookie: true };
      }
    }
  }
  return { token: null, viaCookie: false };
}

function checkAllowedOriginForMutation(request: CfRequest, env: Env): boolean {
  const origin = request.headers.get('Origin');
  if (!origin) return true;
  const reqOrigin = new URL(request.url).origin;
  if (origin === reqOrigin) return true;
  return resolveAllowedCorsOrigin(request, env) !== null;
}

async function authenticate(
  request: CfRequest,
  env: Env
): Promise<{ accountId: number; username: string; tokenHash: string } | null> {
  const { token, viaCookie } = extractTokenFromRequest(request);
  if (!token) return null;
  if (viaCookie && request.method !== 'GET' && request.method !== 'HEAD') {
    if (!checkAllowedOriginForMutation(request, env)) return null;
  }
  const tokenHash = await sha256Hex(token);
  const now = Date.now();
  const session = await env.DB.prepare(
    'SELECT token_hash, account_id, expires_at_ms FROM sessions WHERE token_hash = ? AND expires_at_ms > ?'
  )
    .bind(tokenHash, now)
    .first<SessionRow>();
  if (!session) return null;

  const account = await env.DB.prepare('SELECT id, username FROM accounts WHERE id = ?')
    .bind(session.account_id)
    .first<{ id: number; username: string }>();
  if (!account) return null;

  return { accountId: account.id, username: account.username, tokenHash };
}

function profileRowToApi(row: ProfileRow) {
  return {
    accountId: row.account_id,
    commanderName: row.commander_name,
    gameMode: row.game_mode,
    activePlanetId: row.active_planet_id,
    equippedSuitId: row.equipped_suit_id,
    equippedToolId: row.equipped_tool_id,
    xp: row.xp,
    level: row.level,
    health: row.health,
    maxHealth: row.max_health,
    hunger: row.hunger,
    helmetId: row.helmet_id,
    chestplateId: row.chestplate_id,
    leggingsId: row.leggings_id,
    bootsId: row.boots_id,
    unlockedPlanetsCsv: row.unlocked_planets_csv,
    defeatedBossesCsv: row.defeated_bosses_csv,
    completedMissionsCsv: row.completed_missions_csv,
    unlockedAchievementsCsv: row.unlocked_achievements_csv,
    slotsEncoded: row.slots_encoded,
    chestEncoded: row.chest_encoded,
    furnaceInEncoded: row.furnace_in_encoded,
    furnaceFuelEncoded: row.furnace_fuel_encoded,
    furnaceOutEncoded: row.furnace_out_encoded,
    musicEnabled: row.music_enabled !== 0,
    sfxEnabled: row.sfx_enabled !== 0,
    thirdPersonCamera: row.third_person_camera !== 0,
    pickaxeUpgrade: row.pickaxe_upgrade,
    weaponUpgrade: row.weapon_upgrade,
    armorUpgrade: row.armor_upgrade,
    suitUpgrade: row.suit_upgrade,
    furnaceUpgrade: row.furnace_upgrade,
    selectedCharacterId: row.selected_character_id || 'alex_nova',
    unlockedCharactersCsv: row.unlocked_characters_csv || DEFAULT_UNLOCKED_CHARACTERS,
    customCharacterEncoded: (row.custom_character_encoded || '').slice(0, 512),
    graphicsQuality:
      row.graphics_quality === 'LOW' || row.graphics_quality === 'HIGH' ? row.graphics_quality : 'MEDIUM',
    musicVolume: typeof row.music_volume === 'number' ? row.music_volume : 0.7,
    sfxVolume: typeof row.sfx_volume === 'number' ? row.sfx_volume : 0.85,
    lookSensitivity: typeof row.look_sensitivity === 'number' ? row.look_sensitivity : 1.0,
    touchControlsEnabled: row.touch_controls_enabled === undefined ? true : row.touch_controls_enabled !== 0,
  };
}

let customCharacterColumnEnsured = false;

async function ensureCustomCharacterColumn(db: D1Database): Promise<void> {
  if (customCharacterColumnEnsured) return;
  try {
    const info = await db.prepare('PRAGMA table_info(commander_profiles)').all<{ name: string }>();
    const hasCol = (info.results || []).some((col) => col.name === 'custom_character_encoded');
    if (!hasCol) {
      await db
        .prepare("ALTER TABLE commander_profiles ADD COLUMN custom_character_encoded TEXT NOT NULL DEFAULT ''")
        .run();
    }
    customCharacterColumnEnsured = true;
  } catch (err) {
    const msg = err instanceof Error ? err.message : String(err);
    if (msg.toLowerCase().includes('duplicate column')) {
      customCharacterColumnEnsured = true;
    } else {
      throw err;
    }
  }
}

async function ensureDefaultProfile(db: D1Database, accountId: number, username: string): Promise<ProfileRow> {
  await ensureCustomCharacterColumn(db);
  const existing = await db.prepare('SELECT * FROM commander_profiles WHERE account_id = ?')
    .bind(accountId)
    .first<ProfileRow>();
  if (existing) return existing;

  const now = Date.now();
  await db.prepare(
    `INSERT INTO commander_profiles (
      account_id, commander_name, game_mode, active_planet_id, equipped_suit_id, equipped_tool_id,
      xp, level, health, max_health, hunger, helmet_id, chestplate_id, leggings_id, boots_id,
      unlocked_planets_csv, defeated_bosses_csv, completed_missions_csv, unlocked_achievements_csv,
      slots_encoded, chest_encoded, furnace_in_encoded, furnace_fuel_encoded, furnace_out_encoded,
      music_enabled, sfx_enabled, third_person_camera,
      pickaxe_upgrade, weapon_upgrade, armor_upgrade, suit_upgrade, furnace_upgrade,
      selected_character_id, unlocked_characters_csv, custom_character_encoded, graphics_quality, music_volume, sfx_volume, look_sensitivity, touch_controls_enabled,
      updated_at_ms
    ) VALUES (?, ?, 'SURVIVAL', 'earth', 'suit_basic', 'tool_wood_pick', 0, 1, 20, 20, 20, '', '', '', '', 'earth', '', '', '', ?, '', '', '', '', 1, 1, 0, 0, 0, 0, 0, 0, 'alex_nova', ?, '', 'MEDIUM', 0.70, 0.85, 1.0, 1, ?)`
  )
    .bind(accountId, username, DEFAULT_SLOTS, DEFAULT_UNLOCKED_CHARACTERS, now)
    .run();

  const created = await db.prepare('SELECT * FROM commander_profiles WHERE account_id = ?')
    .bind(accountId)
    .first<ProfileRow>();
  if (!created) throw new Error('Failed to create commander profile');
  return created;
}

function encodeDeltas(deltas: Record<string, number>): string {
  const entries = Object.entries(deltas).slice(0, 6000);
  return entries.map(([k, v]) => `${k}:${v}`).join(',');
}

function decodeDeltas(raw: string): Record<string, number> {
  const map: Record<string, number> = {};
  if (!raw) return map;
  for (const token of raw.split(',')) {
    const idx = token.indexOf(':');
    if (idx > 0) {
      const k = token.slice(0, idx);
      const v = parseInt(token.slice(idx + 1), 10);
      if (k && Number.isFinite(v)) map[k] = v;
    }
  }
  return map;
}

function resolveOptionalWorldSeed(rawSeed: unknown, salt: number): number {
  if (typeof rawSeed === 'number' && Number.isFinite(rawSeed) && rawSeed > 0) {
    return Math.abs(Math.trunc(rawSeed)) || 133742;
  }
  if (typeof rawSeed === 'string') {
    const trimmed = rawSeed.trim();
    if (trimmed.length > 0) {
      const num = Number(trimmed);
      if (Number.isFinite(num) && /^-?\d+$/.test(trimmed)) {
        return Math.max(1, Math.abs(Math.trunc(num)));
      }
      let h = 2166136261;
      for (let i = 0; i < trimmed.length; i++) {
        h ^= trimmed.charCodeAt(i);
        h = Math.imul(h, 16777619) >>> 0;
      }
      return Math.max(1, h % 99999999);
    }
  }
  return (Math.abs(salt) % 8999999) + 100000;
}

function planetSeedForWorld(baseSeed: number, planetId: string): number {
  if (planetId === 'earth') return Math.max(1, Math.trunc(baseSeed));
  let h = (Math.trunc(baseSeed) ^ 0x9e3779b9) >>> 0;
  for (let i = 0; i < planetId.length; i++) {
    h = (Math.imul(h, 31) + planetId.charCodeAt(i)) & 0x7fffffff;
  }
  return ((h + 1337) & 0x7fffffff) || 133742;
}

function sanitizeWorldId(raw: string | null | undefined): string {
  const cleaned = (raw || '').trim().replace(/[^A-Za-z0-9_-]/g, '');
  return cleaned || 'default';
}

function worldCompositePrefix(accountId: number, worldId: string): string {
  return worldId === 'default' ? `${accountId}_` : `${accountId}_${worldId}_`;
}

function worldRowToApi(row: SavedWorldRow) {
  return {
    worldId: row.id.includes('_') && row.id.startsWith(`${row.account_id}_`)
      ? row.id.slice(`${row.account_id}_`.length)
      : row.id,
    name: row.name,
    seed: row.seed,
    gameMode: row.game_mode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL',
    activePlanetId: row.active_planet_id || 'earth',
    createdAtMs: row.created_at_ms,
    lastPlayedAtMs: row.last_played_at_ms,
  };
}

async function ensureSavedWorldsTable(db: D1Database): Promise<void> {
  await db.prepare(
    `CREATE TABLE IF NOT EXISTS saved_worlds (
      id TEXT PRIMARY KEY NOT NULL,
      account_id INTEGER NOT NULL,
      name TEXT NOT NULL,
      seed INTEGER NOT NULL,
      game_mode TEXT NOT NULL DEFAULT 'SURVIVAL',
      active_planet_id TEXT NOT NULL DEFAULT 'earth',
      created_at_ms INTEGER NOT NULL,
      last_played_at_ms INTEGER NOT NULL,
      FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
    )`
  ).run();
}

async function ensureDefaultSavedWorld(db: D1Database, accountId: number): Promise<SavedWorldRow[]> {
  await ensureSavedWorldsTable(db);
  const existing = await db.prepare('SELECT * FROM saved_worlds WHERE account_id = ? ORDER BY last_played_at_ms DESC')
    .bind(accountId)
    .all<SavedWorldRow>();
  if (existing.results && existing.results.length > 0) {
    return existing.results;
  }
  const now = Date.now();
  const profile = await db.prepare('SELECT game_mode, active_planet_id FROM commander_profiles WHERE account_id = ?')
    .bind(accountId)
    .first<{ game_mode: string; active_planet_id: string }>();
  const earthDelta = await db.prepare('SELECT seed FROM planet_deltas WHERE composite_key = ? AND account_id = ?')
    .bind(`${accountId}_earth`, accountId)
    .first<{ seed: number }>();
  const seed = earthDelta?.seed || ((accountId * 7919 + 133742) & 0x7fffffff);
  const rowId = `${accountId}_default`;
  await db.prepare(
    `INSERT OR IGNORE INTO saved_worlds (id, account_id, name, seed, game_mode, active_planet_id, created_at_ms, last_played_at_ms)
     VALUES (?, ?, 'Cosmo Earth', ?, ?, ?, ?, ?)`
  )
    .bind(
      rowId,
      accountId,
      seed,
      profile?.game_mode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL',
      profile?.active_planet_id || 'earth',
      now,
      now
    )
    .run();
  const reloaded = await db.prepare('SELECT * FROM saved_worlds WHERE account_id = ? ORDER BY last_played_at_ms DESC')
    .bind(accountId)
    .all<SavedWorldRow>();
  return reloaded.results || [];
}

export async function handleApiRequest(request: CfRequest, env: Env): Promise<CfResponse> {
  const corsOrigin = resolveAllowedCorsOrigin(request, env);
  const url = new URL(request.url);
  const path = url.pathname.replace(/^\/api\/?/, '');
  const method = request.method.toUpperCase();

  if (method === 'OPTIONS') {
    return new Response(null, {
      status: 204,
      headers: {
        ...corsHeadersFor(corsOrigin),
        'Access-Control-Max-Age': '86400',
      } as unknown as globalThis.HeadersInit,
    }) as unknown as CfResponse;
  }

  try {
    if (path === 'health' && method === 'GET') {
      await env.DB.prepare('SELECT 1').first();
      return jsonResponse({ ok: true, service: 'cosmo-block-api' }, 200, undefined, corsOrigin);
    }

    if (path === 'auth/register' && method === 'POST') {
      if (!checkAllowedOriginForMutation(request, env)) {
        return jsonResponse({ error: 'Invalid request origin.' }, 403, undefined, corsOrigin);
      }
      const body = (await request.json().catch(() => null)) as Record<string, unknown> | null;
      const rawUser = typeof body?.username === 'string' ? body.username.trim() : '';
      const password = typeof body?.password === 'string' ? body.password : '';
      const confirmPassword = typeof body?.confirmPassword === 'string' ? body.confirmPassword : '';

      if (rawUser.length < 3 || rawUser.length > 24 || !USERNAME_REGEX.test(rawUser)) {
        return jsonResponse(
          { error: 'Username must be 3-24 characters (letters, numbers, _ or -).' },
          400,
          undefined,
          corsOrigin
        );
      }
      if (password.length < 6 || password.length > 128) {
        return jsonResponse(
          { error: 'Password must be between 6 and 128 characters.' },
          400,
          undefined,
          corsOrigin
        );
      }
      if (password !== confirmPassword) {
        return jsonResponse({ error: 'Passwords do not match.' }, 400, undefined, corsOrigin);
      }

      const lower = rawUser.toLowerCase();
      const existing = await env.DB.prepare('SELECT id FROM accounts WHERE username_lower = ?')
        .bind(lower)
        .first<{ id: number }>();
      if (existing) {
        return jsonResponse({ error: `Username '${rawUser}' is already taken.` }, 409, undefined, corsOrigin);
      }

      const now = Date.now();
      const passwordHash = await hashPassword(password);
      const insertRes = await env.DB.prepare(
        'INSERT INTO accounts (username, username_lower, password_hash, created_at_ms) VALUES (?, ?, ?, ?)'
      )
        .bind(rawUser, lower, passwordHash, now)
        .run();

      const accountId = Number(insertRes.meta.last_row_id);
      const profile = await ensureDefaultProfile(env.DB, accountId, rawUser);

      const rawToken = generateSessionToken();
      const tokenHash = await sha256Hex(rawToken);
      await env.DB.prepare(
        'INSERT INTO sessions (token_hash, account_id, created_at_ms, expires_at_ms) VALUES (?, ?, ?, ?)'
      )
        .bind(tokenHash, accountId, now, now + SESSION_TTL_MS)
        .run();

      return jsonResponse(
        { account: { accountId, username: rawUser }, token: rawToken, profile: profileRowToApi(profile) },
        201,
        { 'Set-Cookie': buildSessionCookie(request, rawToken) },
        corsOrigin
      );
    }

    if (path === 'auth/login' && method === 'POST') {
      if (!checkAllowedOriginForMutation(request, env)) {
        return jsonResponse({ error: 'Invalid request origin.' }, 403, undefined, corsOrigin);
      }
      const body = (await request.json().catch(() => null)) as Record<string, unknown> | null;
      const rawUser = typeof body?.username === 'string' ? body.username.trim() : '';
      const password = typeof body?.password === 'string' ? body.password : '';
      if (!rawUser || !password) {
        return jsonResponse({ error: 'Username and password are required.' }, 400, undefined, corsOrigin);
      }

      const account = await env.DB.prepare('SELECT * FROM accounts WHERE username_lower = ?')
        .bind(rawUser.toLowerCase())
        .first<AccountRow>();
      if (!account || !(await verifyPassword(password, account.password_hash))) {
        return jsonResponse({ error: 'Invalid username or password.' }, 401, undefined, corsOrigin);
      }

      const now = Date.now();
      await env.DB.prepare('DELETE FROM sessions WHERE expires_at_ms <= ?').bind(now).run();

      const rawToken = generateSessionToken();
      const tokenHash = await sha256Hex(rawToken);
      await env.DB.prepare(
        'INSERT INTO sessions (token_hash, account_id, created_at_ms, expires_at_ms) VALUES (?, ?, ?, ?)'
      )
        .bind(tokenHash, account.id, now, now + SESSION_TTL_MS)
        .run();

      const profile = await ensureDefaultProfile(env.DB, account.id, account.username);
      return jsonResponse(
        { account: { accountId: account.id, username: account.username }, token: rawToken, profile: profileRowToApi(profile) },
        200,
        { 'Set-Cookie': buildSessionCookie(request, rawToken) },
        corsOrigin
      );
    }

    if (path === 'auth/logout' && method === 'POST') {
      const auth = await authenticate(request, env);
      if (auth) {
        await env.DB.prepare('DELETE FROM sessions WHERE token_hash = ?').bind(auth.tokenHash).run();
      }
      return jsonResponse(
        { ok: true },
        200,
        { 'Set-Cookie': buildSessionCookie(request, '', true) },
        corsOrigin
      );
    }

    if (path === 'auth/me' && method === 'GET') {
      const auth = await authenticate(request, env);
      if (!auth) return jsonResponse({ error: 'Not authenticated' }, 401, undefined, corsOrigin);
      const profile = await ensureDefaultProfile(env.DB, auth.accountId, auth.username);
      return jsonResponse(
        {
          account: { accountId: auth.accountId, username: auth.username },
          profile: profileRowToApi(profile),
        },
        200,
        undefined,
        corsOrigin
      );
    }

    if (path === 'profile') {
      const auth = await authenticate(request, env);
      if (!auth) return jsonResponse({ error: 'Unauthorized' }, 401, undefined, corsOrigin);

      if (method === 'GET') {
        const profile = await ensureDefaultProfile(env.DB, auth.accountId, auth.username);
        return jsonResponse({ profile: profileRowToApi(profile) }, 200, undefined, corsOrigin);
      }

      if (method === 'PUT') {
        const body = (await request.json().catch(() => null)) as Record<string, unknown> | null;
        if (!body) return jsonResponse({ error: 'Invalid JSON payload' }, 400, undefined, corsOrigin);

        const str = (key: string, fallback: string, maxLen = 4096): string =>
          typeof body[key] === 'string' ? (body[key] as string).slice(0, maxLen) : fallback;
        const intVal = (key: string, fallback: number, min: number, max: number): number => {
          const v = Number(body[key]);
          return Number.isFinite(v) ? Math.max(min, Math.min(max, Math.trunc(v))) : fallback;
        };
        const floatVal = (key: string, fallback: number, min: number, max: number): number => {
          const v = Number(body[key]);
          return Number.isFinite(v) ? Math.max(min, Math.min(max, v)) : fallback;
        };
        const boolInt = (key: string, fallback: number): number =>
          typeof body[key] === 'boolean' ? (body[key] ? 1 : 0) : fallback;

        const now = Date.now();
        await ensureDefaultProfile(env.DB, auth.accountId, auth.username);

        const gameMode = str('gameMode', 'SURVIVAL', 16) === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL';
        const activePlanet = PLANET_IDS.has(str('activePlanetId', 'earth', 16))
          ? str('activePlanetId', 'earth', 16)
          : 'earth';
        const rawCharId = str('selectedCharacterId', 'alex_nova', 32);
        const selectedCharId = CHARACTER_IDS.has(rawCharId) ? rawCharId : 'alex_nova';
        const customCharacterEncoded = str('customCharacterEncoded', '', 512).replace(/[\r\n\0]/g, '');
        const rawQuality = str('graphicsQuality', 'MEDIUM', 16).toUpperCase();
        const graphicsQuality = rawQuality === 'LOW' || rawQuality === 'HIGH' ? rawQuality : 'MEDIUM';

        await env.DB.prepare(
          `UPDATE commander_profiles SET
            commander_name = ?, game_mode = ?, active_planet_id = ?, equipped_suit_id = ?, equipped_tool_id = ?,
            xp = ?, level = ?, health = ?, max_health = ?, hunger = ?,
            helmet_id = ?, chestplate_id = ?, leggings_id = ?, boots_id = ?,
            unlocked_planets_csv = ?, defeated_bosses_csv = ?, completed_missions_csv = ?, unlocked_achievements_csv = ?,
            slots_encoded = ?, chest_encoded = ?, furnace_in_encoded = ?, furnace_fuel_encoded = ?, furnace_out_encoded = ?,
            music_enabled = ?, sfx_enabled = ?, third_person_camera = ?,
            pickaxe_upgrade = ?, weapon_upgrade = ?, armor_upgrade = ?, suit_upgrade = ?, furnace_upgrade = ?,
            selected_character_id = ?, unlocked_characters_csv = ?, custom_character_encoded = ?, graphics_quality = ?,
            music_volume = ?, sfx_volume = ?, look_sensitivity = ?, touch_controls_enabled = ?,
            updated_at_ms = ?
          WHERE account_id = ?`
        )
          .bind(
            str('commanderName', auth.username, 32),
            gameMode,
            activePlanet,
            str('equippedSuitId', 'suit_basic', 64),
            str('equippedToolId', 'tool_wood_pick', 64),
            intVal('xp', 0, 0, 999999999),
            intVal('level', 1, 1, 999),
            intVal('health', 20, 1, 48),
            intVal('maxHealth', 20, 20, 48),
            intVal('hunger', 20, 0, 20),
            str('helmetId', '', 64),
            str('chestplateId', '', 64),
            str('leggingsId', '', 64),
            str('bootsId', '', 64),
            str('unlockedPlanetsCsv', 'earth', 512),
            str('defeatedBossesCsv', '', 512),
            str('completedMissionsCsv', '', 2048),
            str('unlockedAchievementsCsv', '', 2048),
            str('slotsEncoded', DEFAULT_SLOTS, 4096),
            str('chestEncoded', '', 4096),
            str('furnaceInEncoded', '', 256),
            str('furnaceFuelEncoded', '', 256),
            str('furnaceOutEncoded', '', 256),
            boolInt('musicEnabled', 1),
            boolInt('sfxEnabled', 1),
            boolInt('thirdPersonCamera', 0),
            intVal('pickaxeUpgrade', 0, 0, 5),
            intVal('weaponUpgrade', 0, 0, 5),
            intVal('armorUpgrade', 0, 0, 5),
            intVal('suitUpgrade', 0, 0, 5),
            intVal('furnaceUpgrade', 0, 0, 5),
            selectedCharId,
            str('unlockedCharactersCsv', DEFAULT_UNLOCKED_CHARACTERS, 1024),
            customCharacterEncoded,
            graphicsQuality,
            floatVal('musicVolume', 0.7, 0, 1),
            floatVal('sfxVolume', 0.85, 0, 1),
            floatVal('lookSensitivity', 1.0, 0.25, 3.0),
            boolInt('touchControlsEnabled', 1),
            now,
            auth.accountId
          )
          .run();

        const updated = await env.DB.prepare('SELECT * FROM commander_profiles WHERE account_id = ?')
          .bind(auth.accountId)
          .first<ProfileRow>();
        return jsonResponse(
          { ok: true, profile: updated ? profileRowToApi(updated) : null },
          200,
          undefined,
          corsOrigin
        );
      }
    }

    if (path === 'worlds') {
      const auth = await authenticate(request, env);
      if (!auth) return jsonResponse({ error: 'Unauthorized' }, 401, undefined, corsOrigin);

      if (method === 'GET') {
        const rows = await ensureDefaultSavedWorld(env.DB, auth.accountId);
        return jsonResponse({ worlds: rows.map(worldRowToApi) }, 200, undefined, corsOrigin);
      }

      if (method === 'POST') {
        const body = (await request.json().catch(() => null)) as Record<string, unknown> | null;
        if (!body) return jsonResponse({ error: 'Invalid JSON payload' }, 400, undefined, corsOrigin);

        await ensureDefaultSavedWorld(env.DB, auth.accountId);
        const now = Date.now();
        const rawName = typeof body.name === 'string' ? body.name.trim().slice(0, 40) : '';
        const existingRows = await env.DB.prepare('SELECT COUNT(*) as cnt FROM saved_worlds WHERE account_id = ?')
          .bind(auth.accountId)
          .first<{ cnt: number }>();
        const worldName = rawName || `Cosmo World ${Number(existingRows?.cnt || 0) + 1}`;
        const worldId = `w_${now.toString(36)}_${Math.floor(Math.random() * 9999).toString(36)}`;
        const rowId = `${auth.accountId}_${worldId}`;
        const seed = resolveOptionalWorldSeed(body.seed, now ^ (auth.accountId * 7919));
        const gameMode = body.gameMode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL';
        const planetId =
          typeof body.planetId === 'string' && PLANET_IDS.has(body.planetId.trim().toLowerCase())
            ? body.planetId.trim().toLowerCase()
            : 'earth';

        await env.DB.prepare(
          `INSERT INTO saved_worlds (id, account_id, name, seed, game_mode, active_planet_id, created_at_ms, last_played_at_ms)
           VALUES (?, ?, ?, ?, ?, ?, ?, ?)`
        )
          .bind(rowId, auth.accountId, worldName, seed, gameMode, planetId, now, now)
          .run();

        const planetComposite = `${worldCompositePrefix(auth.accountId, worldId)}${planetId}`;
        const planetKeyCol = worldId === 'default' ? planetId : `${worldId}:${planetId}`;
        await env.DB.prepare(
          `INSERT OR REPLACE INTO planet_deltas (composite_key, account_id, planet_id, seed, deltas_encoded, updated_at_ms)
           VALUES (?, ?, ?, ?, '', ?)`
        )
          .bind(planetComposite, auth.accountId, planetKeyCol, planetSeedForWorld(seed, planetId), now)
          .run();

        const created = await env.DB.prepare('SELECT * FROM saved_worlds WHERE id = ? AND account_id = ?')
          .bind(rowId, auth.accountId)
          .first<SavedWorldRow>();
        return jsonResponse(
          { world: created ? worldRowToApi(created) : null },
          201,
          undefined,
          corsOrigin
        );
      }
    }

    if (path.startsWith('worlds/')) {
      const auth = await authenticate(request, env);
      if (!auth) return jsonResponse({ error: 'Unauthorized' }, 401, undefined, corsOrigin);

      await ensureSavedWorldsTable(env.DB);
      const worldId = sanitizeWorldId(path.slice('worlds/'.length));
      const rowId = `${auth.accountId}_${worldId}`;

      if (method === 'PUT') {
        const body = (await request.json().catch(() => null)) as Record<string, unknown> | null;
        if (!body) return jsonResponse({ error: 'Invalid JSON payload' }, 400, undefined, corsOrigin);
        const existing = await env.DB.prepare('SELECT * FROM saved_worlds WHERE id = ? AND account_id = ?')
          .bind(rowId, auth.accountId)
          .first<SavedWorldRow>();
        if (!existing) return jsonResponse({ error: 'World not found' }, 404, undefined, corsOrigin);

        const nextName = typeof body.name === 'string' && body.name.trim() ? body.name.trim().slice(0, 40) : existing.name;
        const nextMode = body.gameMode === 'CREATIVE' ? 'CREATIVE' : body.gameMode === 'SURVIVAL' ? 'SURVIVAL' : existing.game_mode;
        const nextPlanet =
          typeof body.activePlanetId === 'string' && PLANET_IDS.has(body.activePlanetId)
            ? body.activePlanetId
            : existing.active_planet_id;
        const now = Date.now();

        await env.DB.prepare(
          `UPDATE saved_worlds SET name = ?, game_mode = ?, active_planet_id = ?, last_played_at_ms = ?
           WHERE id = ? AND account_id = ?`
        )
          .bind(nextName, nextMode, nextPlanet, now, rowId, auth.accountId)
          .run();

        const updated = await env.DB.prepare('SELECT * FROM saved_worlds WHERE id = ? AND account_id = ?')
          .bind(rowId, auth.accountId)
          .first<SavedWorldRow>();
        return jsonResponse({ world: updated ? worldRowToApi(updated) : null }, 200, undefined, corsOrigin);
      }

      if (method === 'DELETE') {
        await env.DB.prepare('DELETE FROM saved_worlds WHERE id = ? AND account_id = ?')
          .bind(rowId, auth.accountId)
          .run();
        if (worldId !== 'default') {
          await env.DB.prepare('DELETE FROM planet_deltas WHERE account_id = ? AND planet_id LIKE ?')
            .bind(auth.accountId, `${worldId}:%`)
            .run();
        }
        return jsonResponse({ ok: true }, 200, undefined, corsOrigin);
      }
    }

    if (path.startsWith('world/')) {
      const auth = await authenticate(request, env);
      if (!auth) return jsonResponse({ error: 'Unauthorized' }, 401, undefined, corsOrigin);

      const planetId = path.slice('world/'.length).trim().toLowerCase();
      if (!PLANET_IDS.has(planetId)) {
        return jsonResponse({ error: 'Invalid planet id' }, 400, undefined, corsOrigin);
      }
      const worldId = sanitizeWorldId(url.searchParams.get('worldId'));
      const compositeKey = `${worldCompositePrefix(auth.accountId, worldId)}${planetId}`;
      const scopedPlanetId = worldId === 'default' ? planetId : `${worldId}:${planetId}`;

      if (method === 'GET') {
        const row = await env.DB.prepare('SELECT * FROM planet_deltas WHERE composite_key = ? AND account_id = ?')
          .bind(compositeKey, auth.accountId)
          .first<DeltaRow>();

        await ensureSavedWorldsTable(env.DB);
        const worldMeta = await env.DB.prepare('SELECT seed FROM saved_worlds WHERE id = ? AND account_id = ?')
          .bind(`${auth.accountId}_${worldId}`, auth.accountId)
          .first<{ seed: number }>();

        let defaultSeed = 1337;
        for (let i = 0; i < planetId.length; i++) {
          defaultSeed = ((defaultSeed * 31 + planetId.charCodeAt(i)) & 0x7fffffff) >>> 0;
        }
        const computedSeed = worldMeta ? planetSeedForWorld(worldMeta.seed, planetId) : defaultSeed + 1337;
        return jsonResponse(
          {
            worldId,
            planetId,
            seed: row ? row.seed : computedSeed,
            deltas: row ? decodeDeltas(row.deltas_encoded) : {},
          },
          200,
          undefined,
          corsOrigin
        );
      }

      if (method === 'PUT') {
        const body = (await request.json().catch(() => null)) as Record<string, unknown> | null;
        if (!body) return jsonResponse({ error: 'Invalid JSON payload' }, 400, undefined, corsOrigin);

        const seed = Number.isFinite(Number(body.seed)) ? Math.trunc(Number(body.seed)) : 133742;
        const rawDeltas = body.deltas && typeof body.deltas === 'object' ? (body.deltas as Record<string, unknown>) : {};
        const cleanDeltas: Record<string, number> = {};
        for (const [k, v] of Object.entries(rawDeltas)) {
          if (/^-?\d+_-?\d+_-?\d+$/.test(k) && Number.isFinite(Number(v))) {
            cleanDeltas[k] = Math.trunc(Number(v));
          }
        }
        const now = Date.now();
        await env.DB.prepare(
          `INSERT INTO planet_deltas (composite_key, account_id, planet_id, seed, deltas_encoded, updated_at_ms)
           VALUES (?, ?, ?, ?, ?, ?)
           ON CONFLICT(composite_key) DO UPDATE SET
             seed = excluded.seed,
             deltas_encoded = excluded.deltas_encoded,
             updated_at_ms = excluded.updated_at_ms`
        )
          .bind(compositeKey, auth.accountId, scopedPlanetId, seed, encodeDeltas(cleanDeltas), now)
          .run();

        await ensureSavedWorldsTable(env.DB);
        await env.DB.prepare('UPDATE saved_worlds SET active_planet_id = ?, last_played_at_ms = ? WHERE id = ? AND account_id = ?')
          .bind(planetId, now, `${auth.accountId}_${worldId}`, auth.accountId)
          .run();

        return jsonResponse({ ok: true }, 200, undefined, corsOrigin);
      }

      if (method === 'DELETE') {
        await env.DB.prepare('DELETE FROM planet_deltas WHERE composite_key = ? AND account_id = ?')
          .bind(compositeKey, auth.accountId)
          .run();
        return jsonResponse({ ok: true }, 200, undefined, corsOrigin);
      }
    }

    return jsonResponse({ error: 'Not found' }, 404, undefined, corsOrigin);
  } catch (err) {
    console.error('COSMO API error:', err);
    return jsonResponse({ error: 'Internal server error' }, 500, undefined, corsOrigin);
  }
}

export const onRequest: PagesFunction<Env> = async (context) => {
  return handleApiRequest(context.request, context.env);
};
