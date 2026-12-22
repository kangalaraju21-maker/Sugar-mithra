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

function validClinicPayload(ownerId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    ownerId,
    name: "Sri Sai Medical Store",
    type: "PHARMACY",
    village: "Vijayawada",
    phone: "9848012345",
    address: "MG Road, Labbipet, Vijayawada",
    distanceKm: 1.2,
    open24Hours: true,
    supportsTeleOrder: true,
    published: true,
    latitude: 16.5062,
    longitude: 80.648,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user cannot read or write clinics or user profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("clinics").where("published", "==", true).get()
  );
  await assertFails(
    unauthDb
      .collection("clinics")
      .doc("store_1")
      .set(validClinicPayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("Signed-in user can register a medical store and others can discover it via filtered query", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("clinics")
      .doc("store_vja_1")
      .set(validClinicPayload(ALICE_UID))
  );

  // Filtered query matches Kotlin CloudClinicRepository query
  await assertSucceeds(
    bobDb.collection("clinics").where("published", "==", true).get()
  );

  // Unfiltered list query must be rejected
  await assertFails(bobDb.collection("clinics").get());

  // Bob can read published store doc
  await assertSucceeds(bobDb.collection("clinics").doc("store_vja_1").get());

  // Bob CANNOT edit or delete Alice's store
  await assertFails(
    bobDb
      .collection("clinics")
      .doc("store_vja_1")
      .update({ name: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(bobDb.collection("clinics").doc("store_vja_1").delete());
});

test("Owner can update allowed fields, rejects shadow fields, future timestamps, and immutable mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb
      .collection("clinics")
      .doc("clinic_1")
      .set(validClinicPayload(ALICE_UID))
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb
      .collection("clinics")
      .doc("clinic_1")
      .update({
        phone: "9848099999",
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Shadow/ghost field rejected on create
  await assertFails(
    aliceDb
      .collection("clinics")
      .doc("clinic_ghost")
      .set(validClinicPayload(ALICE_UID, { isVerified: true }))
  );

  // @DocumentId `id` key rejected inside payload
  await assertFails(
    aliceDb
      .collection("clinics")
      .doc("clinic_with_id")
      .set(validClinicPayload(ALICE_UID, { id: "clinic_with_id" }))
  );

  // Invalid clinic type rejected
  await assertFails(
    aliceDb
      .collection("clinics")
      .doc("clinic_bad_type")
      .set(validClinicPayload(ALICE_UID, { type: "UNKNOWN" }))
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("clinics")
      .doc("clinic_future")
      .set(
        validClinicPayload(ALICE_UID, {
          createdAt: new Date(Date.now() + 60000),
          updatedAt: new Date(Date.now() + 60000),
        })
      )
  );

  // OwnerId spoofing rejected
  await assertFails(
    aliceDb
      .collection("clinics")
      .doc("clinic_spoof")
      .set(validClinicPayload(BOB_UID))
  );

  // Owner can delete own store
  await assertSucceeds(aliceDb.collection("clinics").doc("clinic_1").delete());
});

test("Private user profile is strictly isolated per UID", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      phoneNumber: "+919848012345",
      displayName: "రాజు",
      areaName: "Vijayawada",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid phoneNumber format rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phoneNumber: "invalid-phone",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or overwrite Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      areaName: "Guntur",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Family share snapshot allows exact-code read, blocks broad listing, and enforces owner-only writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const sharePayload = {
    ownerId: ALICE_UID,
    patientName: "రాజు",
    latestSugar: "145 mg/dL",
    latestSugarDate: "20 Dec",
    latestBp: "126/82 mmHg",
    latestBpDate: "20 Dec",
    medsTakenCount: 1,
    medsTotalCount: 2,
    missedMedsSummary: "Metformin 500mg (08:00 AM)",
    medicinesSummary: "✓ Amlodipine 5mg\n✕ Metformin 500mg",
    recentLogsSummary: "Sugar: 145 mg/dL",
    emergencyPhone: "9848012345",
    createdAt: now,
    updatedAt: now,
  };

  // Unauthenticated blocked
  await assertFails(unauthDb.collection("familyShares").doc("482910").get());

  // Owner can create share snapshot
  await assertSucceeds(
    aliceDb.collection("familyShares").doc("482910").set(sharePayload)
  );

  // Signed-in family member WITH the exact code can read
  await assertSucceeds(bobDb.collection("familyShares").doc("482910").get());

  // Signed-in stranger CANNOT list all familyShares
  await assertFails(bobDb.collection("familyShares").get());

  // Owner CAN query own shares
  await assertSucceeds(
    aliceDb.collection("familyShares").where("ownerId", "==", ALICE_UID).get()
  );

  // Family member CANNOT modify or delete Alice's share
  await assertFails(
    bobDb.collection("familyShares").doc("482910").update({
      latestSugar: "999",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("familyShares").doc("482910").delete());

  // Owner CAN update and delete
  await assertSucceeds(
    aliceDb.collection("familyShares").doc("482910").update({
      medsTakenCount: 2,
      missedMedsSummary: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(aliceDb.collection("familyShares").doc("482910").delete());
});

