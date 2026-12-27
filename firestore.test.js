const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validWorkshop(uid, nowPast) {
  return {
    userId: uid,
    shopName: "Circuit Bench",
    cash: 220,
    xp: 0,
    day: 1,
    reputation: 4.2,
    totalRepaired: 0,
    perfectCount: 0,
    bestShiftCash: 0,
    hapticsEnabled: true,
    upgrades: {
      driver: 1,
      solder: 1,
      multimeter: 1,
      cleaner: 1,
      mat: 1,
      parts: 1,
      qa_dock: 1,
      express: 1,
    },
    completedScenarios: [],
    createdAt: nowPast,
    updatedAt: nowPast,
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

test("Unauthenticated user cannot read or write workshops or repairs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validWorkshop(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("repairs").get()
  );
});

test("Owner can create workshop, update stats and upgrades, and reject invalid mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create valid workshop matching Kotlin WorkshopRepository payload
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validWorkshop(ALICE_UID, created))
  );

  // Read own workshop
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Valid partial upgrade purchase update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cash: 80,
      upgrades: {
        driver: 2,
        solder: 1,
        multimeter: 1,
        cleaner: 1,
        mat: 1,
        parts: 1,
        qa_dock: 1,
        express: 1,
      },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future updatedAt timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cash: 50,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject upgrade level out of bounds (>5)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      upgrades: {
        driver: 6,
        solder: 1,
        multimeter: 1,
        cleaner: 1,
        mat: 1,
        parts: 1,
        qa_dock: 1,
        express: 1,
      },
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject listing /users root
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user access to workshop and repair logs is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const past = new Date(Date.now() - 10000);
    await db.collection("users").doc(BOB_UID).set(validWorkshop(BOB_UID, past));
    await db.collection("users").doc(BOB_UID).collection("repairs").doc("r1").set({
      deviceName: "AeroPhone X",
      deviceType: "PHONE",
      scenarioName: "Day 1 Shift",
      payout: 160,
      qualityScore: 95,
      durationSec: 42,
      perfect: true,
      createdAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ cash: 9999 }));
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("repairs").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("repairs").doc("r1").delete()
  );
});

test("Owner can log immutable repair records and list them sorted by createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Empty list query succeeds without undefined property error
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("repairs")
      .orderBy("createdAt", "desc")
      .limit(50)
      .get()
  );

  // Valid repair record create (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("repairs").doc("rep_1").set({
      deviceName: "StationX 5",
      deviceType: "CONSOLE",
      scenarioName: "Console Solder Rescue",
      payout: 285,
      qualityScore: 98,
      durationSec: 74,
      perfect: true,
      createdAt: past,
    })
  );

  // Repair records are immutable (update denied)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("repairs").doc("rep_1").update({
      payout: 9999,
    })
  );

  // Invalid deviceType rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("repairs").doc("rep_2").set({
      deviceName: "Mystery Box",
      deviceType: "TABLET",
      scenarioName: "Day 1 Shift",
      payout: 100,
      qualityScore: 80,
      durationSec: 50,
      perfect: false,
      createdAt: past,
    })
  );

  // Extra @DocumentId `id` field rejected on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("repairs").doc("rep_3").set({
      id: "rep_3",
      deviceName: "Pixelia 9 Pro",
      deviceType: "PHONE",
      scenarioName: "Cafe Liquid Spill",
      payout: 195,
      qualityScore: 91,
      durationSec: 63,
      perfect: false,
      createdAt: past,
    })
  );
});
