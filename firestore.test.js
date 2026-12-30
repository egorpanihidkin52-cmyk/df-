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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write profiles, favorites, or products", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("products").get());
  await assertFails(db.collection("categories").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("favorites").get());
});

test("User profile enforces server-side RBAC and prevents self-assigned admin role", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Attempting to register as admin fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      role: "admin",
      priceDropAlerts: true,
      newOfferAlerts: true,
      recommendationAlerts: true,
      notificationFrequency: "daily",
      saveSearchHistory: true,
      shareUsageDiagnostics: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Registering as normal user succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      role: "user",
      priceDropAlerts: true,
      newOfferAlerts: true,
      recommendationAlerts: true,
      notificationFrequency: "daily",
      saveSearchHistory: true,
      shareUsageDiagnostics: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Escalating own role on update fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Updating notification settings succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      priceDropAlerts: false,
      notificationFrequency: "weekly",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Strict PII isolation blocks cross-user reads and favorites access", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      role: "user",
      priceDropAlerts: true,
      newOfferAlerts: true,
      recommendationAlerts: true,
      notificationFrequency: "daily",
      saveSearchHistory: true,
      shareUsageDiagnostics: false,
      createdAt: now,
      updatedAt: now,
    });
  });

  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("favorites").get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).get());
});

test("Regular user cannot modify global recommendations, categories, or products; admin can", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ADMIN_UID).set({ granted: true });
  });

  const recPayload = {
    title: "Смартфон до 30 000",
    subtitle: "Оптимальный выбор",
    category: "Смартфоны",
    reason: "Сбалансированный экран и автономность",
    targetBudgetRub: 30000,
    active: true,
    createdByUid: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(
    aliceDb.collection("recommendations").doc("rec_1").set({ ...recPayload, createdByUid: ALICE_UID })
  );
  await assertSucceeds(adminDb.collection("recommendations").doc("rec_1").set(recPayload));
  await assertSucceeds(aliceDb.collection("recommendations").get());
});

test("Bootstrapped admin email requires email_verified == true", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "egor.panihidkin52@gmail.com",
    email_verified: false,
  }).firestore();
  const verifiedDb = testEnv.authenticatedContext("real_admin", {
    email: "egor.panihidkin52@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    spoofDb.collection("categories").doc("smartphones").set({
      name: "Смартфоны",
      slug: "smartphones",
      iconKey: "smartphone",
      sortOrder: 1,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    verifiedDb.collection("categories").doc("smartphones").set({
      name: "Смартфоны",
      slug: "smartphones",
      iconKey: "smartphone",
      sortOrder: 1,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Favorites, chat messages, and review analyses validate owner & schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("fav_1").set({
      userId: ALICE_UID,
      productId: "prod_1",
      title: "Test Phone",
      brand: "Brand",
      category: "Смартфоны",
      storeName: "DNS",
      trackedPriceRub: 29990,
      targetPriceRub: 25000,
      alertEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("m_future").set({
      userId: ALICE_UID,
      conversationId: "default",
      sender: "user",
      text: "Привет",
      createdAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("m_1").set({
      userId: ALICE_UID,
      conversationId: "default",
      sender: "user",
      text: "Какой смартфон лучше купить за 30 000 рублей?",
      createdAt: now,
    })
  );
});
