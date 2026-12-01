const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cosmo_123";
const BOB_UID = "bob_cosmo_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now = new Date(Date.now() - 1000)) {
  return {
    userId: uid,
    commanderName: "NovaExplorer",
    gameMode: "SURVIVAL",
    activePlanetId: "earth",
    equippedSuitId: "suit_basic",
    equippedToolId: "tool_hand",
    xp: 0,
    level: 1,
    health: 100,
    maxHealth: 100,
    unlockedPlanets: ["earth"],
    defeatedBosses: [],
    completedMissions: [],
    unlockedAchievements: [],
    hotbar: ["STONE", "DIRT", "WOOD"],
    inventory: { STONE: 4, WOOD: 2 },
    chestStorage: {},
    musicEnabled: true,
    sfxEnabled: true,
    thirdPersonCamera: false,
    createdAt: now,
    updatedAt: now,
  };
}

function validDeltaPayload(uid, planetId, now = new Date(Date.now() - 1000)) {
  return {
    userId: uid,
    planetId: planetId,
    seed: 133742,
    deltas: { "12_20_14": 0, "12_21_14": 3 },
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write profiles or planet deltas", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("planet_deltas").get()
  );
});

test("Authenticated owner can create, read, and partially update CommanderProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 120,
      level: 2,
      activePlanetId: "moon",
      unlockedPlanets: ["earth", "moon"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / @DocumentId field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid gameMode enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gameMode: "GOD_MODE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Alice cannot read or write Bob profile or deltas", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("planet_deltas").doc("earth").set(
      validDeltaPayload(BOB_UID, "earth")
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ xp: 9999 }));
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("planet_deltas").doc("earth").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("planet_deltas").get()
  );
});

test("Authenticated owner can create, list, and update PlanetDelta", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planet_deltas").doc("earth").set(
      validDeltaPayload(ALICE_UID, "earth", created)
    )
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planet_deltas").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planet_deltas").doc("earth").update({
      deltas: { "12_20_14": 0, "12_21_14": 3, "15_22_15": 10 },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mismatched planetId inside document
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("planet_deltas").doc("mars").set(
      validDeltaPayload(ALICE_UID, "earth", created)
    )
  );
});
