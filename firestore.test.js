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

test("Group Split groups and expenses enforce schema parity, participant bounds, and isolation", async () => {
  await seedFamilyWithAliceAndBob();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = tsPast();

  // Alice creates a 5-person dining group (shared)
  await assertSucceeds(
    aliceDb.collection("families").doc(FAMILY_ID).collection("splitGroups").doc("grp_1").set({
      familyId: FAMILY_ID,
      name: "Mess Dining",
      participantNames: ["Alice", "Bob", "Karim", "Hasan", "Arif"],
      visibility: "shared",
      active: true,
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob can read shared group and add a split expense for 3 selected participants out of 5
  await assertSucceeds(bobDb.collection("families").doc(FAMILY_ID).collection("splitGroups").doc("grp_1").get());
  await assertSucceeds(
    bobDb.collection("families").doc(FAMILY_ID).collection("splitExpenses").doc("sp_1").set({
      familyId: FAMILY_ID,
      groupId: "grp_1",
      entryType: "expense",
      title: "Lunch",
      amountMinor: 90000,
      paidByName: "Bob",
      participantNames: ["Bob", "Karim", "Hasan"],
      participantSharesMinor: [30000, 30000, 30000],
      splitMode: "equal",
      occurredAtMillis: Date.now() - 1000,
      note: "3 people ate",
      visibility: "shared",
      deleted: false,
      createdBy: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject mismatched participantNames vs participantSharesMinor lengths
  await assertFails(
    aliceDb.collection("families").doc(FAMILY_ID).collection("splitExpenses").doc("sp_bad").set({
      familyId: FAMILY_ID,
      groupId: "grp_1",
      entryType: "expense",
      title: "Dinner",
      amountMinor: 50000,
      paidByName: "Alice",
      participantNames: ["Alice", "Bob"],
      participantSharesMinor: [50000],
      splitMode: "equal",
      occurredAtMillis: Date.now() - 1000,
      note: "",
      visibility: "shared",
      deleted: false,
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Charlie (outsider) cannot read or write splitGroups or splitExpenses
  await assertFails(charlieDb.collection("families").doc(FAMILY_ID).collection("splitGroups").doc("grp_1").get());
  await assertFails(charlieDb.collection("families").doc(FAMILY_ID).collection("splitExpenses").doc("sp_1").get());

  // Multi-payer split expense succeeds when payerNames & payerAmountsMinor match length
  await assertSucceeds(
    aliceDb.collection("families").doc(FAMILY_ID).collection("splitExpenses").doc("sp_multi").set({
      familyId: FAMILY_ID,
      groupId: "grp_1",
      entryType: "expense",
      title: "Group Dinner",
      amountMinor: 100000,
      paidByName: "Alice, Bob",
      payerNames: ["Alice", "Bob"],
      payerAmountsMinor: [60000, 40000],
      participantNames: ["Alice", "Bob", "Karim", "Hasan"],
      participantSharesMinor: [25000, 25000, 25000, 25000],
      splitMode: "equal",
      occurredAtMillis: Date.now() - 1000,
      note: "2 people paid",
      visibility: "shared",
      deleted: false,
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject mismatched payerNames vs payerAmountsMinor lengths
  await assertFails(
    aliceDb.collection("families").doc(FAMILY_ID).collection("splitExpenses").doc("sp_multi_bad").set({
      familyId: FAMILY_ID,
      groupId: "grp_1",
      entryType: "expense",
      title: "Bad Dinner",
      amountMinor: 100000,
      paidByName: "Alice, Bob",
      payerNames: ["Alice", "Bob"],
      payerAmountsMinor: [100000],
      participantNames: ["Alice", "Bob"],
      participantSharesMinor: [50000, 50000],
      splitMode: "equal",
      occurredAtMillis: Date.now() - 1000,
      note: "",
      visibility: "shared",
      deleted: false,
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Optional accountNumber & referenceNumber on Account & TransactionRecord succeed
  await assertSucceeds(
    aliceDb.collection("families").doc(FAMILY_ID).collection("accounts").doc("acc_bkash").set({
      familyId: FAMILY_ID,
      name: "My bKash",
      accountType: "bkash",
      accountNumber: "01711223344",
      openingBalanceMinor: 50000,
      currency: "BDT",
      visibility: "personal",
      active: true,
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("families").doc(FAMILY_ID).collection("transactions").doc("tx_bkash").set({
      familyId: FAMILY_ID,
      type: "expense",
      amountMinor: 25000,
      currency: "BDT",
      categoryId: "food",
      accountId: "acc_bkash",
      paymentMethod: "bkash",
      referenceNumber: "01899887766",
      occurredAtMillis: Date.now() - 1000,
      note: "Send money",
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
});

test("First-time sign-up personal workspace provisioning succeeds with full starter batch", async () => {
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const personalId = `personal_${CHARLIE_UID}`;
  const past = tsPast();

  // Brand-new user observes empty profile, empty families query, and may check own non-existent personal doc
  await assertSucceeds(charlieDb.collection("users").doc(CHARLIE_UID).get());
  await assertSucceeds(charlieDb.collection("families").where("memberUids", "array-contains", CHARLIE_UID).get());
  await assertSucceeds(charlieDb.collection("families").doc(personalId).get());
  // Outsider still cannot probe Charlie's non-existent personal doc
  await assertFails(aliceDb.collection("families").doc(personalId).get());

  // Step 1: ensureUserProfile creates users/{uid}
  await assertSucceeds(
    charlieDb.collection("users").doc(CHARLIE_UID).set({
      userId: CHARLIE_UID,
      displayName: "Charlie",
      email: "charlie@example.com",
      language: "bn",
      themeMode: "system",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Step 2: ensurePersonalWorkspace atomic batch (family + member + 4 starter accounts + 18 starter categories + user activeFamilyId update)
  const batch = charlieDb.batch();
  const famRef = charlieDb.collection("families").doc(personalId);
  batch.set(famRef, {
    name: "ব্যক্তিগত হিসাব",
    ownerId: CHARLIE_UID,
    inviteCode: "",
    memberUids: [CHARLIE_UID],
    adminUids: [CHARLIE_UID],
    schemaVersion: 1,
    createdAt: past,
    updatedAt: past,
  });
  batch.set(famRef.collection("members").doc(CHARLIE_UID), {
    userId: CHARLIE_UID,
    familyId: personalId,
    displayName: "Charlie",
    role: "admin",
    memberUids: [CHARLIE_UID],
    active: true,
    createdAt: past,
    updatedAt: past,
  });
  const accountSeeds = [
    ["cash", "নগদ (Cash)", "cash"],
    ["bank", "ব্যাংক", "bank"],
    ["bkash", "বিকাশ", "bkash"],
    ["nagad", "নগদ ডিজিটাল", "nagad"],
  ];
  for (const [suffix, name, accountType] of accountSeeds) {
    batch.set(famRef.collection("accounts").doc(`acc_${suffix}`), {
      familyId: personalId,
      name,
      accountType,
      openingBalanceMinor: 0,
      currency: "BDT",
      visibility: "personal",
      active: true,
      createdBy: CHARLIE_UID,
      memberUids: [CHARLIE_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    });
  }
  const categoryKeys = [
    ["food", "expense"],
    ["groceries", "expense"],
    ["transport", "expense"],
    ["rent", "expense"],
    ["utilities", "expense"],
    ["mobile_internet", "expense"],
    ["medical", "expense"],
    ["education", "expense"],
    ["clothing", "expense"],
    ["personal", "expense"],
    ["entertainment", "expense"],
    ["gift", "expense"],
    ["other", "expense"],
    ["salary", "income"],
    ["business", "income"],
    ["extra_income", "income"],
    ["gift_income", "income"],
    ["other_income", "income"],
  ];
  for (const [key, categoryType] of categoryKeys) {
    batch.set(famRef.collection("categories").doc(`cat_${key}`), {
      familyId: personalId,
      key,
      name: key,
      categoryType,
      iconKey: "category",
      colorHex: "#EA580C",
      visibility: "personal",
      active: true,
      builtIn: true,
      createdBy: CHARLIE_UID,
      memberUids: [CHARLIE_UID],
      schemaVersion: 1,
      createdAt: past,
      updatedAt: past,
    });
  }
  batch.update(charlieDb.collection("users").doc(CHARLIE_UID), {
    activeFamilyId: personalId,
    updatedAt: tsPast(),
  });
  await assertSucceeds(batch.commit());
});


