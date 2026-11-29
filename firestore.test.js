const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_badal";
const ADMIN_EMAIL = "ghostman44vx@gmail.com";
const ALICE_UID = "alice_player";
const ALICE_EMAIL = "alice@gmail.com";
const BOB_UID = "bob_player";
const BOB_EMAIL = "bob@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function playerContext(uid, email) {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: true,
  });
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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("Users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("Matches").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("AppConfig").doc("tournament").get());
  await assertFails(unauthDb.collection("Joins").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("Payments").where("userId", "==", ALICE_UID).get());
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("AppConfig").doc("tournament").set({
      ownerName: "BR BADAL 1M",
      ownerTitle: "Tournament Owner",
      upiId: "badal@upi",
      tournamentLink: "https://badaltournament.app/join",
      contactNumber: "8208713691",
      adminWalletBalance: 0,
      updatedAt: now,
    })
  );
  await assertFails(spoofDb.collection("Users").get());
});

test("Users PII isolation & self-registration vs role escalation", async () => {
  const aliceDb = playerContext(ALICE_UID, ALICE_EMAIL).firestore();
  const bobDb = playerContext(BOB_UID, BOB_EMAIL).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 1000);

  // Alice cannot self-assign admin role or non-zero balance
  await assertFails(
    aliceDb.collection("Users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      mobileNumber: "9999999999",
      email: ALICE_EMAIL,
      country: "India",
      ffName: "AliceFF",
      ffUid: "12345678",
      role: "admin",
      walletBalance: 0,
      totalKills: 0,
      matchesPlayed: 0,
      totalWon: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice valid registration succeeds
  await assertSucceeds(
    aliceDb.collection("Users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Gamer",
      mobileNumber: "9876543210",
      email: ALICE_EMAIL,
      country: "India",
      ffName: "AliceFF",
      ffUid: "12345678",
      role: "player",
      walletBalance: 0,
      totalKills: 0,
      matchesPlayed: 0,
      totalWon: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's PII or list Users
  await assertFails(bobDb.collection("Users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("Users").get());

  // Admin can read/list Users
  await assertSucceeds(adminDb.collection("Users").get());
});

test("Matches, RoomSecrets, Joins, and Payments Kotlin-aligned flows", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = playerContext(ALICE_UID, ALICE_EMAIL).firestore();
  const bobDb = playerContext(BOB_UID, BOB_EMAIL).firestore();
  const past = new Date(Date.now() - 2000);

  // Setup AppConfig and User
  await assertSucceeds(
    adminDb.collection("AppConfig").doc("tournament").set({
      ownerName: "BR BADAL 1M",
      ownerTitle: "Tournament Owner",
      upiId: "badal@upi",
      tournamentLink: "https://badaltournament.app/join",
      contactNumber: "8208713691",
      adminWalletBalance: 0,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("Users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      mobileNumber: "9876543210",
      email: ALICE_EMAIL,
      country: "India",
      ffName: "AliceFF",
      ffUid: "12345678",
      role: "player",
      walletBalance: 0,
      totalKills: 0,
      matchesPlayed: 0,
      totalWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Player cannot create a Match
  await assertFails(
    aliceDb.collection("Matches").doc("match_1").set({
      mapType: "BR SURVIVAL",
      title: "Fake Match",
      mapName: "Bermuda",
      entryFee: 50,
      prizePool: 500,
      winnerPrize: 300,
      runnerUpPrize: 200,
      perKill: 10,
      matchTime: "08:00 PM",
      matchDate: "29 Nov 2026",
      startAtMillis: Date.now() + 600000,
      mode: "SOLO",
      maxPlayers: 48,
      joinedCount: 0,
      roomReleased: false,
      status: "UPCOMING",
      visibility: "public",
      createdBy: ALICE_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Admin creates Match and private room secret
  await assertSucceeds(
    adminDb.collection("Matches").doc("match_1").set({
      mapType: "BR SURVIVAL",
      title: "Evening Solo Clash",
      mapName: "Bermuda",
      priceList: "1st: ₹300 | 2nd: ₹150 | Per Kill: ₹10",
      entryFee: 20,
      prizePool: 500,
      winnerPrize: 300,
      runnerUpPrize: 150,
      perKill: 10,
      matchTime: "08:00 PM",
      matchDate: "29 Nov 2026",
      startAtMillis: Date.now() + 600000,
      mode: "SOLO",
      maxPlayers: 48,
      joinedCount: 0,
      roomReleased: false,
      status: "UPCOMING",
      thumbnailKey: "br_badal_default",
      visibility: "public",
      createdBy: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    adminDb.collection("Matches").doc("match_1").collection("room_secrets").doc("info").set({
      roomId: "99887766",
      roomPassword: "BADAL",
      released: false,
      updatedAt: past,
    })
  );

  // Unfiltered Matches query fails; filtered Kotlin query succeeds
  await assertFails(aliceDb.collection("Matches").get());
  await assertSucceeds(aliceDb.collection("Matches").where("visibility", "==", "public").get());

  // Before joining or release, Alice cannot read room_secrets
  await assertFails(
    aliceDb.collection("Matches").doc("match_1").collection("room_secrets").doc("info").get()
  );

  // Alice adds money & joins match
  await assertSucceeds(
    aliceDb.collection("Users").doc(ALICE_UID).update({
      walletBalance: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("Joins").doc(`${ALICE_UID}_match_1`).set({
      userId: ALICE_UID,
      matchId: "match_1",
      mapType: "BR SURVIVAL",
      matchTitle: "Evening Solo Clash",
      ffName: "AliceFF",
      ffUid: "12345678",
      entryFee: 20,
      status: "JOINED",
      kills: 0,
      position: 0,
      prizeAmount: 0,
      payoutPaid: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("Matches").doc("match_1").update({
      joinedCount: 1,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertSucceeds(
    aliceDb.collection("AppConfig").doc("tournament").update({
      adminWalletBalance: 20,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Still unreleased -> Alice cannot read room_secrets
  await assertFails(
    aliceDb.collection("Matches").doc("match_1").collection("room_secrets").doc("info").get()
  );

  // Admin releases Room ID in one click
  await assertSucceeds(
    adminDb.collection("Matches").doc("match_1").collection("room_secrets").doc("info").update({
      released: true,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Now joined Alice CAN read room_secrets, while unjoined Bob CANNOT
  await assertSucceeds(
    aliceDb.collection("Matches").doc("match_1").collection("room_secrets").doc("info").get()
  );
  await assertFails(
    bobDb.collection("Matches").doc("match_1").collection("room_secrets").doc("info").get()
  );

  // Alice filtered Joins & Payments queries succeed; Bob cannot read Alice's Joins or Payments
  await assertSucceeds(aliceDb.collection("Joins").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("Joins").where("userId", "==", ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("Payments").doc("pay_1").set({
      userId: ALICE_UID,
      fromUserId: ALICE_UID,
      toUserId: "ADMIN",
      participantUids: [ALICE_UID, "ADMIN"],
      type: "JOIN_ENTRY",
      amount: 20,
      method: "WALLET",
      matchId: "match_1",
      note: "Joined Evening Solo Clash",
      status: "COMPLETED",
      createdAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("Payments").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    bobDb.collection("Payments").where("participantUids", "array-contains", ALICE_UID).get()
  );
});
