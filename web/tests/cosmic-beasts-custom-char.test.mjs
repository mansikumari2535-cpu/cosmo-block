import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';

const WEB_ROOT = path.resolve(import.meta.dirname, '..');

test('shared JS bridge exposes all 6 Cosmic Beasts, Custom Character Creator, and Sun-only End Portal', async () => {
  const sharedMod = await import(pathToFileURL(path.join(WEB_ROOT, 'src/vendor/cosmo-shared/cosmo-shared.mjs')).href);
  const bridge = sharedMod.CosmoWebBridge.getInstance();

  const catalog = JSON.parse(bridge.getCatalogJson());
  const endPlanet = catalog.planets.find((p) => p.id === 'end');
  assert.ok(endPlanet, 'Expected End dimension in catalog');
  assert.equal(endPlanet.boss.name, 'Void Titan');

  const presets = JSON.parse(bridge.getCustomCharacterPresetsJson());
  assert.ok(presets.skinPresets.length >= 5);
  assert.ok(presets.hairStyles.length >= 5);
  assert.ok(presets.faceStyles.length >= 4);
  assert.ok(presets.accessories.length >= 6);

  // Verify live 3D parts differ when custom encoded string changes
  const encodedA = 'n=NovaOne|sk=FFE2B592|hs=SPIKY|hc=FF3E2723|fs=HEROIC|ec=FF38BDF8|sh=FF2563EB|pa=FF1E293B|bo=FF0F172A|ac=FF00F5D4|ax=PILOT_WINGS';
  const encodedB = 'n=NovaTwo|sk=FF6B3E26|hs=BALD|hc=FF111827|fs=CYBER_VISOR|ec=FFEF4444|sh=FFDC2626|pa=FF0F172A|bo=FF334155|ac=FFFACC15|ax=NONE';
  const partsA = bridge.getCharacterPreviewParts('custom_player', 0.25, 'IDLE', 0.4, encodedA);
  const partsB = bridge.getCharacterPreviewParts('custom_player', 0.25, 'IDLE', 0.4, encodedB);
  assert.ok(partsA.length > partsB.length, 'Accessory + hair should add extra 3D preview geometry');

  // Verify WebGameSession enforces Sun-only End travel even in CREATIVE mode, supports custom character save, and summons all 6 Cosmic Beasts
  const session = new sharedMod.WebGameSession('Tester', () => {}, () => {});
  session.setGameMode('CREATIVE');
  session.switchWorldWithDeltas('earth', 1001, [], []);
  assert.equal(session.canTravelToPlanet('end'), false, 'Must block End travel from Earth');
  session.switchWorldWithDeltas('mars', 1002, [], []);
  assert.equal(session.canTravelToPlanet('end'), false, 'Must block End travel from Mars');
  session.switchWorldWithDeltas('sun', 1003, [], []);
  assert.equal(session.canTravelToPlanet('end'), true, 'Must allow End travel from The Sun');

  session.saveCustomCharacter(encodedA, true);
  const profileJson = JSON.parse(session.getProfileJson());
  assert.equal(profileJson.selectedCharacterId, 'custom_player');
  assert.equal(profileJson.customCharacterEncoded, encodedA);

  // Switch to End and summon all 6 Cosmic Beasts
  session.switchWorldWithDeltas('end', 1004, [], []);
  for (const beast of ['LUMIFOX', 'VOIDLING', 'MAGMOX', 'CRYSTHORN', 'FLORABEAST', 'VOID_TITAN']) {
    session.summonCosmicBeast(beast);
  }
  const hudPayload = JSON.parse(session.stepAndRenderData(0.016, 800, 450));
  assert.equal(hudPayload.hud.activeBossName, 'Void Titan');
});
