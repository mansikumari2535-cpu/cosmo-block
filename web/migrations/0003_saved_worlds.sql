-- COSMO BLOCK D1 Migration 0003: Named Multi-World Saves (Start Game World List + New World)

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
