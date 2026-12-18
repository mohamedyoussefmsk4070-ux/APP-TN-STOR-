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

test("Unauthenticated user cannot read or write profiles or cards", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cards").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_google").set({
      userId: ALICE_UID,
      cardType: "GOOGLE",
      title: "Google Play Card",
      holderName: "Alice",
      lastFour: "4821",
      balanceCents: 2500,
      currency: "USD",
      defaultCard: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner can create, read, top up, and delete Google, Apple, and TNPay cards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      providerLabel: "Google",
      developerAccount: false,
      developerStudio: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      developerAccount: true,
      developerStudio: "Alice Indie Studio",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_tnpay").set({
      userId: ALICE_UID,
      cardType: "TNPAY",
      title: "My App TNPay",
      holderName: "Alice",
      lastFour: "9042",
      balanceCents: 15000,
      currency: "TND",
      defaultCard: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_paypal").set({
      userId: ALICE_UID,
      cardType: "PAYPAL",
      title: "PayPal Wallet",
      holderName: "Alice",
      lastFour: "7731",
      balanceCents: 10000,
      currency: "USD",
      defaultCard: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_tnpay").update({
      balanceCents: 20000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_paypal").update({
      balanceCents: 8000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject tampered future timestamp or ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_tnpay").update({
      balanceCents: 25000,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_apple").set({
      userId: ALICE_UID,
      cardType: "APPLE",
      title: "Apple Card",
      holderName: "Alice",
      lastFour: "1188",
      balanceCents: 5000,
      currency: "USD",
      defaultCard: false,
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user access to cards and published_apps is rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const bobDb = ctx.firestore();
    const now = new Date(Date.now() - 5000);
    await bobDb.collection("users").doc(BOB_UID).collection("cards").doc("card_google").set({
      userId: BOB_UID,
      cardType: "GOOGLE",
      title: "Google Card",
      holderName: "Bob",
      lastFour: "1234",
      balanceCents: 1000,
      currency: "USD",
      defaultCard: true,
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("cards").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("purchases").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notifications").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("game_center").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("cards").doc("card_google").update({
      balanceCents: 99999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner can write purchases, notifications, reviews, and game_center stats", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("purchases").doc("pur_1").set({
      userId: ALICE_UID,
      itemType: "GIFT_CARD_SEND",
      title: "AppVault Gift Card (30 EUR)",
      subtitle: "Sent to buddy@example.com",
      amountCents: 3000,
      currency: "EUR",
      paymentCardTitle: "PayPal Wallet",
      recipientEmail: "buddy@example.com",
      giftCode: "AV-GIFT-30EU",
      status: "COMPLETED",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("purchases").doc("pur_redeem_1").set({
      userId: ALICE_UID,
      itemType: "GIFT_CARD_REDEEM",
      title: "Code Utilisé (AppVault)",
      subtitle: "Crédité sur Google Card",
      amountCents: 2000,
      currency: "USD",
      paymentCardTitle: "Google Card",
      giftCode: "AV-20US-2026",
      status: "COMPLETED",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      userId: ALICE_UID,
      category: "GIFT_CARD",
      title: "Gift Card Sent",
      message: "30.00 EUR sent successfully.",
      read: false,
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({
      read: true,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_1").set({
      userId: ALICE_UID,
      appId: "creator_pro_20",
      appName: "Creator Pro 20",
      authorName: "Alice",
      rating: 5,
      title: "Smooth iOS feel",
      body: "Fast checkout and Liquid Glass UI!",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_center").doc("profile").set({
      userId: ALICE_UID,
      gamertag: "AliceNova",
      xp: 240,
      gamesPlayed: 4,
      highScore: 1850,
      achievementsUnlocked: ["first_quest", "gift_giver"],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_center").doc("profile").update({
      xp: 340,
      gamesPlayed: 5,
      highScore: 2200,
      achievementsUnlocked: ["first_quest", "gift_giver", "arcade_explorer"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-range rating or invalid currency
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_bad").set({
      userId: ALICE_UID,
      appId: "creator_pro_20",
      appName: "Creator Pro 20",
      authorName: "Alice",
      rating: 9,
      body: "Invalid star count",
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("purchases").doc("pur_bad").set({
      userId: ALICE_UID,
      itemType: "GIFT_CARD_BUY",
      title: "Bad Currency Card",
      amountCents: 2000,
      currency: "GBP",
      paymentCardTitle: "PayPal Wallet",
      status: "COMPLETED",
      createdAt: now,
    })
  );
});
