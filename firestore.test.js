const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function makeValidUser(uid, createdAt) {
  return {
    userId: uid,
    displayName: "Alice Bee",
    email: "alice@example.com",
    photoUrl: "https://example.com/avatar.png",
    points: 0,
    totalEarned: 0,
    referralCode: "RB-ALICE1",
    completedTaskIds: [],
    createdAt,
    updatedAt: createdAt,
  };
}

function makeValidLeaderboard(uid, createdAt) {
  return {
    userId: uid,
    displayName: "Alice Bee",
    photoUrl: "https://example.com/avatar.png",
    points: 0,
    tasksCompleted: 0,
    visibility: "public",
    createdAt,
    updatedAt: createdAt,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(makeValidUser(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("leaderboard").where("visibility", "==", "public").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("redeemRequests").get()
  );
});

test("User profile: owner create, claim task, referral bonus, redeem deduct succeed; PII & tampering denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create with non-zero points must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...makeValidUser(ALICE_UID, created),
      points: 9999,
    })
  );

  // Create with ghost field must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...makeValidUser(ALICE_UID, created),
      isAdmin: true,
    })
  );

  // Create with future timestamp must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      makeValidUser(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Valid create succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeValidUser(ALICE_UID, created))
  );

  // Owner read succeeds; cross-user PII read fails; collection list fails
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Claim task action succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 900,
      totalEarned: 900,
      completedTaskIds: ["super_offer"],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Claiming excessive points in one shot fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 90000,
      totalEarned: 90000,
      completedTaskIds: ["super_offer", "mega_offer"],
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // One-time referral bonus succeeds (different code than own)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 1000,
      totalEarned: 1000,
      referredBy: "RB-FRIEND",
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Second referral bonus attempt fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 1100,
      totalEarned: 1100,
      referredBy: "RB-OTHER2",
      updatedAt: new Date(Date.now() - 1100),
    })
  );

  // Deduct points on redeem succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Tampering immutable referralCode or createdAt fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      referralCode: "RB-HACKED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Transactions subcollection: owner create/list succeed; update/delete & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_1")
      .set({
        userId: ALICE_UID,
        title: "SUPER OFFER Reward",
        type: "offer",
        points: 900,
        referenceId: "super_offer",
        createdAt: now,
      })
  );

  // List subcollection without extra filter succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );

  // Cross-user read & write denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_hack")
      .set({
        userId: BOB_UID,
        title: "Hack",
        type: "earn",
        points: 100,
        createdAt: now,
      })
  );

  // Ledger entries are immutable
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_1")
      .update({ points: 9999 })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_1")
      .delete()
  );
});

test("RedeemRequests subcollection: create pending, cancel pending, terminal lock enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Creating with status completed must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("redeemRequests")
      .doc("req_bad")
      .set({
        userId: ALICE_UID,
        rewardId: "gplay_50",
        rewardTitle: "Google Play Gift Card",
        rewardValue: "₹50 Code",
        pointsCost: 500,
        deliveryInfo: "alice@example.com",
        status: "completed",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Valid pending create succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("redeemRequests")
      .doc("req_1")
      .set({
        userId: ALICE_UID,
        rewardId: "gplay_50",
        rewardTitle: "Google Play Gift Card",
        rewardValue: "₹50 Code",
        pointsCost: 500,
        deliveryInfo: "alice@example.com",
        status: "pending",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("redeemRequests").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("redeemRequests").get()
  );

  // Owner can cancel a pending request
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("redeemRequests")
      .doc("req_1")
      .update({
        status: "cancelled",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Terminal state locking: cannot modify after cancelled
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("redeemRequests")
      .doc("req_1")
      .update({
        status: "pending",
        updatedAt: new Date(Date.now() - 500),
      })
  );
});

test("Leaderboard: public filtered query succeeds; unfiltered query fails; cross-user write fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("leaderboard")
      .doc(ALICE_UID)
      .set(makeValidLeaderboard(ALICE_UID, created))
  );

  // Update points & tasksCompleted succeeds for owner
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      points: 900,
      tasksCompleted: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered query matching rule succeeds for another signed-in user
  await assertSucceeds(
    bobDb.collection("leaderboard").where("visibility", "==", "public").get()
  );

  // Unfiltered query must fail
  await assertFails(bobDb.collection("leaderboard").get());

  // Cross-user overwrite must fail
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      points: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
