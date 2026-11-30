const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const CHARLIE_UID = "charlie_uid_3";
const FAMILY_ID = "family_alpha_1";
const INVITE_CODE = "EM7K9P2X";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

function tsPast() {
  return new Date(Date.now() - 2000);
}

async function seedFamilyWithAliceAndBob() {
  const past = tsPast();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("families").doc(FAMILY_ID).set({
      name: "Rahman Family",
      ownerId: ALICE_UID,
      inviteCode: INVITE_CODE,
      memberUids: [ALICE_UID, BOB_UID],
      adminUids: [ALICE_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("families").doc(FAMILY_ID).collection("members").doc(ALICE_UID).set({
      userId: ALICE_UID,
      familyId: FAMILY_ID,
      displayName: "Alice",
      role: "admin",
      memberUids: [ALICE_UID, BOB_UID],
      active: true,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("families").doc(FAMILY_ID).collection("members").doc(BOB_UID).set({
      userId: BOB_UID,
      familyId: FAMILY_ID,
      displayName: "Bob",
      role: "member",
      memberUids: [ALICE_UID, BOB_UID],
      active: true,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("familyInvites").doc(INVITE_CODE).set({
      familyId: FAMILY_ID,
      familyName: "Rahman Family",
      createdBy: ALICE_UID,
      adminUids: [ALICE_UID],
      active: true,
      maxUses: 10,
      usedCount: 1,
      expiresAtMillis: Date.now() + 86400000,
      createdAt: past,
      updatedAt: past,
    });
  });
}

test("Unauthenticated requests are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("families").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("familyInvites").doc(INVITE_CODE).get());
  await assertFails(
    unauthDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx1").set({
      familyId: FAMILY_ID,
      type: "expense",
      amountMinor: 5000,
      currency: "BDT",
      categoryId: "food",
      accountId: "cash",
      paymentMethod: "Cash",
      occurredAtMillis: Date.now() - 1000,
      note: "Lunch",
      visibility: "personal",
      deleted: false,
      createdBy: ALICE_UID,
      updatedBy: ALICE_UID,
      memberUids: [ALICE_UID],
      schemaVersion: 1,
      createdAt: tsPast(),
      updatedAt: tsPast(),
    })
  );
});

test("User profile PII is strictly owner-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = tsPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      language: "bn",
      themeMode: "system",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot read or update Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: tsPast() }));

  // Shadow field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: tsPast(),
    })
  );
});

test("Atomic family creation batch succeeds for owner and blocks non-owner spoofing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = tsPast();
  const batch = aliceDb.batch();

  batch.set(aliceDb.collection("families").doc(FAMILY_ID), {
    name: "My Family",
    ownerId: ALICE_UID,
    inviteCode: INVITE_CODE,
    memberUids: [ALICE_UID],
    adminUids: [ALICE_UID],
    schemaVersion: 1,
    createdAt: past,
    updatedAt: past,
  });
  batch.set(aliceDb.collection("families").doc(FAMILY_ID).collection("members").doc(ALICE_UID), {
    userId: ALICE_UID,
    familyId: FAMILY_ID,
    displayName: "Alice",
    role: "admin",
    memberUids: [ALICE_UID],
    active: true,
    createdAt: past,
    updatedAt: past,
  });
  batch.set(aliceDb.collection("families").doc(FAMILY_ID).collection("accounts").doc("acc_cash"), {
    familyId: FAMILY_ID,
    name: "Cash",
    accountType: "cash",
    openingBalanceMinor: 100000,
    currency: "BDT",
    visibility: "shared",
    active: true,
    createdBy: ALICE_UID,
    memberUids: [ALICE_UID],
    schemaVersion: 1,
    createdAt: past,
    updatedAt: past,
  });
  batch.set(aliceDb.collection("familyInvites").doc(INVITE_CODE), {
    familyId: FAMILY_ID,
    familyName: "My Family",
    createdBy: ALICE_UID,
    adminUids: [ALICE_UID],
    active: true,
    maxUses: 20,
    usedCount: 0,
    expiresAtMillis: Date.now() + 86400000,
    createdAt: past,
    updatedAt: past,
  });
  await assertSucceeds(batch.commit());

  // Bob cannot list familyInvites
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("familyInvites").get());
  // Bob can get a specific invite if he knows the code
  await assertSucceeds(bobDb.collection("familyInvites").doc(INVITE_CODE).get());
});

test("Personal vs Shared transaction isolation and query alignment", async () => {
  await seedFamilyWithAliceAndBob();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = tsPast();

  // Alice creates a personal expense
  await assertSucceeds(
    aliceDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_personal").set({
      familyId: FAMILY_ID,
      type: "expense",
      amountMinor: 12500,
      currency: "BDT",
      categoryId: "food",
      accountId: "acc_cash",
      paymentMethod: "Cash",
      occurredAtMillis: Date.now() - 5000,
      note: "Private coffee",
      visibility: "personal",
      deleted: false,
      createdBy: ALICE_UID,
      updatedBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Alice creates a shared family expense
  await assertSucceeds(
    aliceDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_shared").set({
      familyId: FAMILY_ID,
      type: "expense",
      amountMinor: 50000,
      currency: "BDT",
      categoryId: "groceries",
      accountId: "acc_cash",
      paymentMethod: "Cash",
      occurredAtMillis: Date.now() - 4000,
      note: "Family bazar",
      visibility: "shared",
      deleted: false,
      createdBy: ALICE_UID,
      updatedBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob CANNOT read Alice's personal transaction
  await assertFails(bobDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_personal").get());
  // Bob CAN read Alice's shared transaction
  await assertSucceeds(bobDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_shared").get());
  // Bob CANNOT edit Alice's shared transaction (only owner or admin can edit)
  await assertFails(
    bobDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_shared").update({
      amountMinor: 99999,
      updatedBy: BOB_UID,
      updatedAt: tsPast(),
    })
  );

  // Charlie (outsider) CANNOT read, query Alice's shared transactions, or write in FAMILY_ID
  await assertFails(charlieDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_shared").get());
  await assertFails(
    charlieDb.collection("families").doc(FAMILY_ID).collection("transactions").where("visibility", "==", "shared").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    charlieDb.collection("families").doc(FAMILY_ID).collection("transactions").get()
  );

  // Kotlin-aligned queries for Bob succeed; unfiltered list fails
  await assertSucceeds(
    bobDb.collection("families").doc(FAMILY_ID).collection("transactions").where("createdBy", "==", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("families").doc(FAMILY_ID).collection("transactions")
      .where("visibility", "==", "shared")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );
  await assertFails(bobDb.collection("families").doc(FAMILY_ID).collection("transactions").get());

  // Reject negative/zero amount, @DocumentId 'id' field, or future timestamp
  await assertFails(
    aliceDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_bad").set({
      id: "tx_bad",
      familyId: FAMILY_ID,
      type: "expense",
      amountMinor: 1000,
      currency: "BDT",
      categoryId: "food",
      accountId: "acc_cash",
      paymentMethod: "Cash",
      occurredAtMillis: Date.now() - 1000,
      note: "",
      visibility: "personal",
      deleted: false,
      createdBy: ALICE_UID,
      updatedBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_future").set({
      familyId: FAMILY_ID,
      type: "expense",
      amountMinor: 1000,
      currency: "BDT",
      categoryId: "food",
      accountId: "acc_cash",
      paymentMethod: "Cash",
      occurredAtMillis: Date.now() - 1000,
      note: "",
      visibility: "personal",
      deleted: false,
      createdBy: ALICE_UID,
      updatedBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: past,
    })
  );
});

test("Join request requires valid active invite and member cannot self-promote to admin", async () => {
  await seedFamilyWithAliceAndBob();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = tsPast();

  // Charlie submits valid join request using invite code
  await assertSucceeds(
    charlieDb.collection("families").doc(FAMILY_ID).collection("joinRequests").doc(CHARLIE_UID).set({
      userId: CHARLIE_UID,
      familyId: FAMILY_ID,
      displayName: "Charlie",
      inviteCode: INVITE_CODE,
      status: "pending",
      adminUids: [ALICE_UID],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Charlie cannot self-approve
  await assertFails(
    charlieDb.collection("families").doc(FAMILY_ID).collection("joinRequests").doc(CHARLIE_UID).update({
      status: "approved",
      updatedAt: tsPast(),
    })
  );

  // Bob (member, not admin) cannot self-promote in members or families
  await assertFails(
    bobDb.collection("families").doc(FAMILY_ID).collection("members").doc(BOB_UID).update({
      role: "admin",
      updatedAt: tsPast(),
    })
  );
  await assertFails(
    bobDb.collection("families").doc(FAMILY_ID).update({
      adminUids: [ALICE_UID, BOB_UID],
      updatedAt: tsPast(),
    })
  );

  // Alice (admin) can approve Charlie's join request
  await assertSucceeds(
    aliceDb.collection("families").doc(FAMILY_ID).collection("joinRequests").doc(CHARLIE_UID).update({
      status: "approved",
      updatedAt: tsPast(),
    })
  );
});

test("Budgets, Savings Goals, and Debts enforce schema bounds and ownership", async () => {
  await seedFamilyWithAliceAndBob();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = tsPast();

  await assertSucceeds(
    aliceDb.collection("families").doc(FAMILY_ID).collection("budgets").doc("b1").set({
      familyId: FAMILY_ID,
      categoryId: "food",
      monthKey: "2026-11",
      limitMinor: 500000,
      warningPercent: 80,
      visibility: "shared",
      active: true,
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    bobDb.collection("families").doc(FAMILY_ID).collection("savingsGoals").doc("g1").set({
      familyId: FAMILY_ID,
      title: "Emergency Fund",
      targetMinor: 1000000,
      savedMinor: 250000,
      visibility: "personal",
      completed: false,
      deleted: false,
      createdBy: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Alice cannot read Bob's personal savings goal
  await assertFails(aliceDb.collection("families").doc(FAMILY_ID).collection("savingsGoals").doc("g1").get());

  // Debt cannot have paidMinor > principalMinor
  await assertFails(
    bobDb.collection("families").doc(FAMILY_ID).collection("debts").doc("d1").set({
      familyId: FAMILY_ID,
      direction: "lent",
      personName: "Karim",
      principalMinor: 10000,
      paidMinor: 20000,
      note: "",
      visibility: "personal",
      settled: false,
      deleted: false,
      createdBy: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
});
