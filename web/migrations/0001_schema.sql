-- COSMO BLOCK Cloudflare D1 Schema (matches Android Room AccountEntity, SessionEntity, CommanderProgressEntity, PlanetDeltaEntity)

CREATE TABLE IF NOT EXISTS accounts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL,
    username_lower TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    created_at_ms INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_accounts_username_lower ON accounts(username_lower);

CREATE TABLE IF NOT EXISTS sessions (
    token_hash TEXT PRIMARY KEY NOT NULL,
    account_id INTEGER NOT NULL,
    created_at_ms INTEGER NOT NULL,
    expires_at_ms INTEGER NOT NULL,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_sessions_account ON sessions(account_id);

CREATE TABLE IF NOT EXISTS commander_profiles (
    account_id INTEGER PRIMARY KEY NOT NULL,
    commander_name TEXT NOT NULL,
    game_mode TEXT NOT NULL DEFAULT 'SURVIVAL',
    active_planet_id TEXT NOT NULL DEFAULT 'earth',
    equipped_suit_id TEXT NOT NULL DEFAULT 'suit_basic',
    equipped_tool_id TEXT NOT NULL DEFAULT 'tool_wood_pick',
    xp INTEGER NOT NULL DEFAULT 0,
    level INTEGER NOT NULL DEFAULT 1,
    health INTEGER NOT NULL DEFAULT 20,
    max_health INTEGER NOT NULL DEFAULT 20,
    hunger INTEGER NOT NULL DEFAULT 20,
    helmet_id TEXT NOT NULL DEFAULT '',
    chestplate_id TEXT NOT NULL DEFAULT '',
    leggings_id TEXT NOT NULL DEFAULT '',
    boots_id TEXT NOT NULL DEFAULT '',
    unlocked_planets_csv TEXT NOT NULL DEFAULT 'earth',
    defeated_bosses_csv TEXT NOT NULL DEFAULT '',
    completed_missions_csv TEXT NOT NULL DEFAULT '',
    unlocked_achievements_csv TEXT NOT NULL DEFAULT '',
    slots_encoded TEXT NOT NULL DEFAULT '',
    chest_encoded TEXT NOT NULL DEFAULT '',
    furnace_in_encoded TEXT NOT NULL DEFAULT '',
    furnace_fuel_encoded TEXT NOT NULL DEFAULT '',
    furnace_out_encoded TEXT NOT NULL DEFAULT '',
    music_enabled INTEGER NOT NULL DEFAULT 1,
    sfx_enabled INTEGER NOT NULL DEFAULT 1,
    third_person_camera INTEGER NOT NULL DEFAULT 0,
    pickaxe_upgrade INTEGER NOT NULL DEFAULT 0,
    weapon_upgrade INTEGER NOT NULL DEFAULT 0,
    armor_upgrade INTEGER NOT NULL DEFAULT 0,
    suit_upgrade INTEGER NOT NULL DEFAULT 0,
    furnace_upgrade INTEGER NOT NULL DEFAULT 0,
    selected_character_id TEXT NOT NULL DEFAULT 'alex_nova',
    unlocked_characters_csv TEXT NOT NULL DEFAULT 'alex_nova,luna_star,orion,blaze',
    graphics_quality TEXT NOT NULL DEFAULT 'MEDIUM',
    music_volume REAL NOT NULL DEFAULT 0.70,
    sfx_volume REAL NOT NULL DEFAULT 0.85,
    look_sensitivity REAL NOT NULL DEFAULT 1.0,
    touch_controls_enabled INTEGER NOT NULL DEFAULT 1,
    updated_at_ms INTEGER NOT NULL,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS planet_deltas (
    composite_key TEXT PRIMARY KEY NOT NULL,
    account_id INTEGER NOT NULL,
    planet_id TEXT NOT NULL,
    seed INTEGER NOT NULL,
    deltas_encoded TEXT NOT NULL DEFAULT '',
    updated_at_ms INTEGER NOT NULL,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_planet_deltas_account ON planet_deltas(account_id, planet_id);

CREATE TABLE IF NOT EXISTS saved_worlds (
    id TEXT PRIMARY KEY NOT NULL,
    account_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    seed INTEGER NOT NULL,
    game_mode TEXT NOT NULL DEFAULT 'SURVIVAL',
    active_planet_id TEXT NOT NULL DEFAULT 'earth',
    created_at_ms INTEGER NOT NULL,
    last_played_at_ms INTEGER NOT NULL,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_saved_worlds_account ON saved_worlds(account_id, last_played_at_ms DESC);
