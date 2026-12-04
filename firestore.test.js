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
const ADMIN_UID = "admin_uid_999";
const ADMIN_EMAIL = "vishalsaini60223@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const SAMPLE_HASH = "a".repeat(64);

function buildUserPayload(uid, mobile, name, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    mobileNumber: mobile,
    fullName: name,
    passwordHash: SAMPLE_HASH,
    walletBalance: 0,
    totalDeposited: 0,
    totalCommissionEarned: 0,
    vipTier: "Gold Member",
    blocked: false,
    linkedBanksCount: 0,
    primaryBankSummary: "",
    googleEmail: "user@example.com",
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated context cannot read or write toppay_users or toppay_transactions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("toppay_users").get());
  await assertFails(
    unauthDb.collection("toppay_users").doc("9876543210").set(buildUserPayload(ALICE_UID, "9876543210", "Alice"))
  );
  await assertFails(unauthDb.collection("toppay_transactions").get());
});

test("Authenticated user can create own TopPay profile with zero starting balance and query own doc", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();

  await assertSucceeds(
    aliceDb.collection("toppay_users").doc("9876543210").set(buildUserPayload(ALICE_UID, "9876543210", "Alice"))
  );

  // Scoped query matches rule
  await assertSucceeds(
    aliceDb.collection("toppay_users").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered list query denied for non-admin
  await assertFails(aliceDb.collection("toppay_users").get());

  // Cannot self-credit on create
  await assertFails(
    aliceDb.collection("toppay_users").doc("9876543211").set(
      buildUserPayload(ALICE_UID, "9876543211", "Alice2", { walletBalance: 50000 })
    )
  );
});

test("Non-admin cannot read another user's bio-data or unblock themselves", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("toppay_users").doc("9111111111").set(
      buildUserPayload(BOB_UID, "9111111111", "Bob", { blocked: true })
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  await assertFails(aliceDb.collection("toppay_users").doc("9111111111").get());
  await assertFails(
    bobDb.collection("toppay_users").doc("9111111111").update({
      blocked: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Blocked user cannot update walletBalance
  await assertFails(
    bobDb.collection("toppay_users").doc("9111111111").update({
      walletBalance: 10000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Verified Admin can list all users online, credit any user balance, and block/unblock users; spoofed unverified email rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("toppay_users").doc("9876543210").set(
      buildUserPayload(ALICE_UID, "9876543210", "Alice")
    );
  });

  // Spoofed unverified admin email must fail
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  await assertFails(spoofDb.collection("toppay_users").get());

  // Verified Admin succeeds
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(adminDb.collection("toppay_users").get());

  // Credit money to Alice
  await assertSucceeds(
    adminDb.collection("toppay_users").doc("9876543210").update({
      walletBalance: 25000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Log ADMIN_CREDIT transaction
  await assertSucceeds(
    adminDb.collection("toppay_transactions").doc("tx_admin_1").set({
      userId: ALICE_UID,
      userMobile: "9876543210",
      title: "Admin Credit Bonus",
      category: "ADMIN_CREDIT",
      amount: 25000,
      bonusAmount: 0,
      status: "COMPLETED",
      referenceCode: "TP-ADM-001",
      bankSummary: "TopPay Admin Desk",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Block Alice
  await assertSucceeds(
    adminDb.collection("toppay_users").doc("9876543210").update({
      blocked: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
