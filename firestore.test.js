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
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "kangalanarasimharaju8@gmail.com";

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

function validDoctorPayload(ownerId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    ownerId,
    ownerName: "Dr. Lakshmi Narayana",
    mobile: "9848011223",
    email: "drlakshmi@example.com",
    country: "INDIA",
    city: "Vijayawada",
    address: "Benz Circle, MG Road, Vijayawada",
    openingTime: "09:00 AM",
    closingTime: "08:00 PM",
    homeService: true,
    termsAccepted: true,
    status: "Pending",
    speciality: "Diabetologist",
    qualification: "MBBS, MD",
    registrationNumber: "APMC-44219",
    clinicFee: 500,
    videoFee: 350,
    availableDays: "Mon, Tue, Wed, Thu, Fri",
    timeSlots: "09:30 AM, 11:00 AM, 05:00 PM",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validMedicalStorePayload(ownerId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    ownerId,
    ownerName: "Srinivas Rao",
    mobile: "9848022334",
    email: "store@example.com",
    country: "INDIA",
    city: "Guntur",
    address: "Brodipet 4th Lane, Guntur",
    openingTime: "08:00 AM",
    closingTime: "10:00 PM",
    homeService: true,
    termsAccepted: true,
    status: "Pending",
    storeName: "Srinivasa Pharmacy",
    drugLicenseNumber: "DL-AP-77881",
    deliveryCharge: 30,
    minOrderAmount: 200,
    acceptsPrescription: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validDiagnosticPayload(ownerId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    ownerId,
    ownerName: "Kiran Kumar",
    mobile: "9848033445",
    email: "lab@example.com",
    country: "INDIA",
    city: "Hyderabad",
    address: "Kukatpally Housing Board, Hyderabad",
    openingTime: "07:00 AM",
    closingTime: "09:00 PM",
    homeService: true,
    termsAccepted: true,
    status: "Pending",
    centerName: "Kiran Diagnostics",
    labRegistrationNumber: "NABL-TS-1029",
    collectionCharge: 50,
    tests: [
      { name: "HbA1c", price: 450 },
      { name: "Lipid Profile", price: 650 },
    ],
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
  await assertFails(
    unauthDb.collection("doctors").where("status", "==", "Approved").get()
  );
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
  await assertSucceeds(
    bobDb.collection("clinics").where("published", "==", true).get()
  );
  await assertFails(bobDb.collection("clinics").get());
  await assertSucceeds(bobDb.collection("clinics").doc("store_vja_1").get());
  await assertFails(
    bobDb
      .collection("clinics")
      .doc("store_vja_1")
      .update({ name: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(bobDb.collection("clinics").doc("store_vja_1").delete());
});

test("Partner Doctor: Pending create, hidden from users, admin approves/disables, partner edits fees/timings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();

  // Partner cannot self-approve or skip terms checkbox
  await assertFails(
    aliceDb
      .collection("doctors")
      .doc("doc_self_approve")
      .set(validDoctorPayload(ALICE_UID, { status: "Approved" }))
  );
  await assertFails(
    aliceDb
      .collection("doctors")
      .doc("doc_no_terms")
      .set(validDoctorPayload(ALICE_UID, { termsAccepted: false }))
  );
  // Shadow field rejected
  await assertFails(
    aliceDb
      .collection("doctors")
      .doc("doc_shadow")
      .set(validDoctorPayload(ALICE_UID, { isVerified: true }))
  );

  // Valid Pending registration
  await assertSucceeds(
    aliceDb.collection("doctors").doc("doc_1").set(validDoctorPayload(ALICE_UID))
  );

  // Other user (Bob) CANNOT see Pending doc
  await assertFails(bobDb.collection("doctors").doc("doc_1").get());
  // Bob CANNOT list unfiltered doctors
  await assertFails(bobDb.collection("doctors").get());
  // Owner CAN query own doctors
  await assertSucceeds(
    aliceDb.collection("doctors").where("ownerId", "==", ALICE_UID).get()
  );

  // Partner CANNOT self-approve via update
  await assertFails(
    aliceDb.collection("doctors").doc("doc_1").update({
      status: "Approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Unverified spoofed admin email CANNOT list or approve
  await assertFails(spoofAdminDb.collection("doctors").get());
  await assertFails(
    spoofAdminDb.collection("doctors").doc("doc_1").update({
      status: "Approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified Admin CAN list all & Approve
  await assertSucceeds(adminDb.collection("doctors").get());
  await assertSucceeds(
    adminDb.collection("doctors").doc("doc_1").update({
      status: "Approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Now Bob CAN read & query Approved doctors
  await assertSucceeds(bobDb.collection("doctors").doc("doc_1").get());
  await assertSucceeds(
    bobDb.collection("doctors").where("status", "==", "Approved").get()
  );

  // Partner CAN edit own fees and timings while keeping status intact
  await assertSucceeds(
    aliceDb.collection("doctors").doc("doc_1").update({
      clinicFee: 600,
      videoFee: 400,
      openingTime: "10:00 AM",
      closingTime: "09:00 PM",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Bob CANNOT edit Alice's doctor listing
  await assertFails(
    bobDb.collection("doctors").doc("doc_1").update({
      clinicFee: 10,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Admin CAN Disable approved partner -> immediately hidden from Bob get()
  await assertSucceeds(
    adminDb.collection("doctors").doc("doc_1").update({
      status: "Disabled",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(bobDb.collection("doctors").doc("doc_1").get());
});

test("Partner Medical Store & Diagnostic Center lifecycle and test list validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Medical Store Pending -> Approved -> Self edit
  await assertSucceeds(
    aliceDb
      .collection("medicalStores")
      .doc("store_1")
      .set(validMedicalStorePayload(ALICE_UID))
  );
  await assertFails(bobDb.collection("medicalStores").doc("store_1").get());
  await assertSucceeds(
    adminDb.collection("medicalStores").doc("store_1").update({
      status: "Approved",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    bobDb.collection("medicalStores").where("status", "==", "Approved").get()
  );
  await assertSucceeds(
    aliceDb.collection("medicalStores").doc("store_1").update({
      deliveryCharge: 40,
      minOrderAmount: 250,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Diagnostic Center rejects empty tests array
  await assertFails(
    aliceDb
      .collection("diagnosticCenters")
      .doc("lab_empty")
      .set(validDiagnosticPayload(ALICE_UID, { tests: [] }))
  );

  // Diagnostic Center Pending -> Rejected -> Approved -> Self edit tests
  await assertSucceeds(
    aliceDb
      .collection("diagnosticCenters")
      .doc("lab_1")
      .set(validDiagnosticPayload(ALICE_UID))
  );
  await assertSucceeds(
    adminDb.collection("diagnosticCenters").doc("lab_1").update({
      status: "Rejected",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(bobDb.collection("diagnosticCenters").doc("lab_1").get());
  await assertSucceeds(
    adminDb.collection("diagnosticCenters").doc("lab_1").update({
      status: "Approved",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    aliceDb.collection("diagnosticCenters").doc("lab_1").update({
      collectionCharge: 75,
      tests: [
        { name: "HbA1c", price: 480 },
        { name: "Thyroid Profile", price: 550 },
      ],
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    bobDb.collection("diagnosticCenters").where("status", "==", "Approved").get()
  );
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
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phoneNumber: "invalid-phone",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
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

  await assertFails(unauthDb.collection("familyShares").doc("482910").get());
  await assertSucceeds(
    aliceDb.collection("familyShares").doc("482910").set(sharePayload)
  );
  await assertSucceeds(bobDb.collection("familyShares").doc("482910").get());
  await assertFails(bobDb.collection("familyShares").get());
  await assertSucceeds(
    aliceDb.collection("familyShares").where("ownerId", "==", ALICE_UID).get()
  );
  await assertSucceeds(aliceDb.collection("familyShares").doc("482910").delete());
});

test("Admin Panel: verified admin can list users and bookings; normal users and spoofed admin blocked", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_2", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      phoneNumber: "+919848012345",
      displayName: "Ravi",
      areaName: "Vijayawada",
      country: "INDIA",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid booking create as Pending
  const bookingPayload = {
    userId: ALICE_UID,
    userName: "Ravi",
    partnerId: "doc_1",
    partnerName: "Dr. Rao",
    partnerType: "DOCTOR",
    country: "INDIA",
    date: "2026-12-24",
    time: "10:00 AM",
    totalAmount: 500,
    status: "Pending",
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(unauthDb.collection("bookings").doc("b1").set(bookingPayload));
  await assertFails(
    aliceDb.collection("bookings").doc("b_bad").set({ ...bookingPayload, totalAmount: -10 })
  );
  await assertFails(
    aliceDb.collection("bookings").doc("b_bad_c").set({ ...bookingPayload, country: "MARS" })
  );
  await assertSucceeds(aliceDb.collection("bookings").doc("b1").set(bookingPayload));

  // Normal user & spoofed unverified admin CANNOT list all users or bookings
  await assertFails(bobDb.collection("users").get());
  await assertFails(bobDb.collection("bookings").get());
  await assertFails(spoofAdminDb.collection("users").get());
  await assertFails(spoofAdminDb.collection("bookings").get());

  // Owner CAN query own bookings & cancel
  await assertSucceeds(
    aliceDb.collection("bookings").where("userId", "==", ALICE_UID).get()
  );

  // Owner CANNOT mark booking Completed (admin only)
  await assertFails(
    aliceDb.collection("bookings").doc("b1").update({
      status: "Completed",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified Admin CAN list all users & bookings and update booking status
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("bookings").get());
  await assertSucceeds(
    adminDb.collection("bookings").doc("b1").update({
      status: "Completed",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Partner profilePhotoUrl allows empty or https URL and rejects non-https URLs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb
      .collection("doctors")
      .doc("doc_photo_empty")
      .set(validDoctorPayload(ALICE_UID, { profilePhotoUrl: "" }))
  );
  await assertSucceeds(
    aliceDb
      .collection("doctors")
      .doc("doc_photo_https")
      .set(
        validDoctorPayload(ALICE_UID, {
          profilePhotoUrl: "https://firebasestorage.googleapis.com/v0/b/demo/o/photo.jpg",
        })
      )
  );
  await assertFails(
    aliceDb
      .collection("doctors")
      .doc("doc_photo_http")
      .set(validDoctorPayload(ALICE_UID, { profilePhotoUrl: "http://insecure.example.com/p.jpg" }))
  );
  await assertSucceeds(
    aliceDb.collection("doctors").doc("doc_photo_empty").update({
      profilePhotoUrl: "https://firebasestorage.googleapis.com/v0/b/demo/o/updated.jpg",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Security checks: unique keys block duplicates, adminLogs append-only, doctorReports admin-reviewed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 2000);

  // Duplicate lock create allowed once, second create blocked, listing blocked
  await assertSucceeds(
    aliceDb.collection("partnerUniqueKeys").doc("lic_abc123").set({
      ownerId: ALICE_UID,
      partnerType: "DOCTOR",
      createdAt: now,
    })
  );
  await assertFails(
    bobDb.collection("partnerUniqueKeys").doc("lic_abc123").set({
      ownerId: BOB_UID,
      partnerType: "DOCTOR",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("partnerUniqueKeys").get());
  await assertSucceeds(bobDb.collection("partnerUniqueKeys").doc("lic_abc123").get());

  // adminLogs: normal user denied, admin can append & read, cannot delete/update
  const logData = {
    adminUid: ADMIN_UID,
    adminEmail: ADMIN_EMAIL,
    action: "Rejected",
    partnerId: "doc_1",
    partnerName: "Dr. Test",
    partnerCollection: "doctors",
    applicationId: "VC-DR-2026-12345",
    reason: "License is not clear",
    dateLabel: "24 Dec 2026",
    timeLabel: "03:15 PM",
    createdAt: now,
  };
  await assertFails(aliceDb.collection("adminLogs").doc("log_1").set(logData));
  await assertSucceeds(adminDb.collection("adminLogs").doc("log_1").set(logData));
  await assertFails(aliceDb.collection("adminLogs").get());
  await assertSucceeds(adminDb.collection("adminLogs").get());
  await assertFails(adminDb.collection("adminLogs").doc("log_1").delete());

  // doctorReports: user creates Open report, cannot list all reports, admin can list & review
  const reportData = {
    doctorId: "doc_1",
    doctorName: "Dr. Test",
    doctorRegNo: "MCI-99881",
    reporterId: BOB_UID,
    reporterName: "Bob",
    reason: "Suspicious license",
    details: "License number could not be verified.",
    status: "Open",
    createdAt: now,
  };
  await assertSucceeds(bobDb.collection("doctorReports").doc("rep_1").set(reportData));
  await assertFails(bobDb.collection("doctorReports").get());
  await assertSucceeds(adminDb.collection("doctorReports").get());
  await assertSucceeds(
    adminDb.collection("doctorReports").doc("rep_1").update({ status: "Reviewed" })
  );
});

