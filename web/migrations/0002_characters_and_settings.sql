-- COSMO BLOCK D1 Migration 0002: 20-Character System + Audio/Visual/Control Settings

ALTER TABLE commander_profiles ADD COLUMN selected_character_id TEXT NOT NULL DEFAULT 'alex_nova';
ALTER TABLE commander_profiles ADD COLUMN unlocked_characters_csv TEXT NOT NULL DEFAULT 'alex_nova,luna_star,orion,blaze';
ALTER TABLE commander_profiles ADD COLUMN graphics_quality TEXT NOT NULL DEFAULT 'MEDIUM';
ALTER TABLE commander_profiles ADD COLUMN music_volume REAL NOT NULL DEFAULT 0.70;
ALTER TABLE commander_profiles ADD COLUMN sfx_volume REAL NOT NULL DEFAULT 0.85;
ALTER TABLE commander_profiles ADD COLUMN look_sensitivity REAL NOT NULL DEFAULT 1.0;
ALTER TABLE commander_profiles ADD COLUMN touch_controls_enabled INTEGER NOT NULL DEFAULT 1;
