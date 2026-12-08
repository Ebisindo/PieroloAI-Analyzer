const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const ADMIN1_UID = "admin_pierolo_uid";
const ADMIN1_EMAIL = "pierolocorpinternational@gmail.com";
const ADMIN2_UID = "admin_ebisindo_uid";
const ADMIN2_EMAIL = "ebisindojames@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 1000) {
  return new Date(Date.now() - msOffset);
}

function validUserOnboardingPayload(uid, email = "alice@gmail.com", overrides = {}) {
  const now = pastDate(2000);
  return {
    userId: uid,
    email,
    displayName: "Alice Trader",
    planId: "FREE",
    subscriptionStatus: "ACTIVE",
    isSuperAdmin: false,
    dailyAuditsLimit: 5,
    dailyAuditsUsed: 0,
    usageDateUtc: "2026-12-07",
    accountOperatingMode: "ANALYSIS_ONLY",
    minEquityUsd: 20.0,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserOnboardingPayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection("payment_gateway_config").doc("saas_gateways").get());
  await assertFails(unauthDb.collection("payment_orders").get());
});

test("Standard Google users onboard ONLY onto FREE (isSuperAdmin=false) and cannot self-promote or bypass paid tier verification", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();

  // Valid FREE onboarding
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserOnboardingPayload(ALICE_UID))
  );

  // Reject spoofing isSuperAdmin=true on create or update
  await assertFails(
    testEnv.authenticatedContext("spoof_1", { email: "spoof@gmail.com", email_verified: true })
      .firestore()
      .collection("users")
      .doc("spoof_1")
      .set(validUserOnboardingPayload("spoof_1", "spoof@gmail.com", { isSuperAdmin: true }))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isSuperAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject upgrading self directly to GOLD/PREMIUM without Admin/payment verification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planId: "GOLD",
      subscriptionStatus: "ACTIVE",
      dailyAuditsLimit: 999999,
      dailyAuditsUsed: 0,
      updatedAt: pastDate(400),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planId: "PREMIUM",
      subscriptionStatus: "ACTIVE",
      dailyAuditsLimit: 100,
      dailyAuditsUsed: 0,
      updatedAt: pastDate(400),
    })
  );

  // Allow consuming 1 daily audit credit cleanly
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyAuditsUsed: 1,
      usageDateUtc: "2026-12-07",
      updatedAt: pastDate(300),
    })
  );
});

test("Both designated Super Admin emails automatically receive GOLD Institutional + isSuperAdmin and can govern plans & gateways", async () => {
  for (const [uid, email] of [[ADMIN1_UID, ADMIN1_EMAIL], [ADMIN2_UID, ADMIN2_EMAIL]]) {
    const adminDb = testEnv.authenticatedContext(uid, {
      email,
      email_verified: true,
    }).firestore();

    await assertSucceeds(
      adminDb.collection("users").doc(uid).set(
        validUserOnboardingPayload(uid, email, {
          planId: "GOLD",
          isSuperAdmin: true,
          dailyAuditsLimit: 999999,
        })
      )
    );

    await assertSucceeds(
      adminDb.collection("users").doc(uid).collection("subscription_events").doc("evt_admin_" + uid).set({
        userId: uid,
        eventType: "SUPER_ADMIN_GOLD_GRANTED",
        fromPlan: "NONE",
        toPlan: "GOLD",
        note: "Designated Super Admin automatically granted Gold Institutional & isSuperAdmin.",
        createdAt: pastDate(500),
      })
    );
  }

  // ebisindojames@gmail.com configures Stripe & Paystack payment gateways
  const admin2Db = testEnv.authenticatedContext(ADMIN2_UID, {
    email: ADMIN2_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    admin2Db.collection("payment_gateway_config").doc("saas_gateways").set({
      stripeEnabled: true,
      stripePremiumUrl: "https://buy.stripe.com/test_premium_29",
      stripeGoldUrl: "https://buy.stripe.com/test_gold_79",
      paystackEnabled: true,
      paystackPremiumUrl: "https://paystack.com/pay/pierolo-premium",
      paystackGoldUrl: "https://paystack.com/pay/pierolo-gold",
      cryptoEnabled: true,
      updatedByUid: ADMIN2_UID,
      updatedAt: pastDate(500),
    })
  );

  // Reject unverified admin email spoof
  const spoofDb = testEnv.authenticatedContext("evil_uid", {
    email: ADMIN2_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofDb.collection("payment_gateway_config").doc("saas_gateways").set({
      stripeEnabled: true,
      stripePremiumUrl: "https://buy.stripe.com/evil",
      stripeGoldUrl: "https://buy.stripe.com/evil",
      paystackEnabled: false,
      paystackPremiumUrl: "",
      paystackGoldUrl: "",
      cryptoEnabled: false,
      updatedByUid: "evil_uid",
      updatedAt: pastDate(500),
    })
  );
});

test("Stripe, Paystack, and Crypto payment_orders workflow & Super Admin settlement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@gmail.com",
    email_verified: true,
  }).firestore();
  const admin1Db = testEnv.authenticatedContext(ADMIN1_UID, {
    email: ADMIN1_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserOnboardingPayload(ALICE_UID))
  );

  // Alice submits USDT Tron remittance with exact allowlisted address
  await assertSucceeds(
    aliceDb.collection("payment_orders").doc("ord_crypto_1").set({
      userId: ALICE_UID,
      userEmail: "alice@gmail.com",
      targetPlan: "GOLD",
      amountUsd: 79.0,
      method: "CRYPTO",
      cryptoAsset: "USDT",
      cryptoNetwork: "Tron (TRC-20)",
      walletAddress: "TZ6zPq17FahJAZyYfxWqdiLWQrcK65zBee",
      referenceOrTxHash: "0xabcdef1234567890tron_tx_hash",
      status: "PENDING_VERIFICATION",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Alice clicks "Transfer Done" on USDT Tron remittance (without manual TX hash)
  await assertSucceeds(
    aliceDb.collection("payment_orders").doc("ord_crypto_transfer_done").set({
      userId: ALICE_UID,
      userEmail: "alice@gmail.com",
      targetPlan: "PREMIUM",
      amountUsd: 29.0,
      method: "CRYPTO",
      cryptoAsset: "USDT",
      cryptoNetwork: "Tron (TRC-20)",
      walletAddress: "TZ6zPq17FahJAZyYfxWqdiLWQrcK65zBee",
      referenceOrTxHash: "TRANSFER_DONE_PENDING_CONFIRMATION",
      status: "PENDING_VERIFICATION",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Reject attacker substituting non-allowlisted crypto wallet address
  await assertFails(
    aliceDb.collection("payment_orders").doc("ord_crypto_bad").set({
      userId: ALICE_UID,
      userEmail: "alice@gmail.com",
      targetPlan: "GOLD",
      amountUsd: 79.0,
      method: "CRYPTO",
      cryptoAsset: "USDT",
      cryptoNetwork: "Tron (TRC-20)",
      walletAddress: "TAttackerFakeWalletAddress123456",
      referenceOrTxHash: "0xabcdef1234567890tron_tx_hash",
      status: "PENDING_VERIFICATION",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Reject subscriber self-approving their own payment order
  await assertFails(
    aliceDb.collection("payment_orders").doc("ord_crypto_1").update({
      status: "VERIFIED_ACTIVE",
      updatedAt: pastDate(500),
    })
  );

  // Alice initiates Stripe checkout and then submits reference; filtered query succeeds while unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("payment_orders").doc("ord_stripe_1").set({
      userId: ALICE_UID,
      userEmail: "alice@gmail.com",
      targetPlan: "PREMIUM",
      amountUsd: 29.0,
      method: "STRIPE",
      referenceOrTxHash: "stripe_checkout_started",
      status: "CHECKOUT_INITIATED",
      createdAt: pastDate(900),
      updatedAt: pastDate(900),
    })
  );
  await assertSucceeds(
    aliceDb.collection("payment_orders").doc("ord_stripe_1").update({
      referenceOrTxHash: "cs_live_test_ref_98765",
      status: "PENDING_VERIFICATION",
      updatedAt: pastDate(700),
    })
  );
  await assertSucceeds(aliceDb.collection("payment_orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("payment_orders").get());
  await assertFails(bobDb.collection("payment_orders").doc("ord_crypto_1").get());

  // Super Admin lists orders, approves ord_crypto_1, and upgrades Alice to GOLD
  await assertSucceeds(admin1Db.collection("payment_orders").get());
  await assertSucceeds(
    admin1Db.collection("payment_orders").doc("ord_crypto_1").update({
      status: "VERIFIED_ACTIVE",
      reviewedByUid: ADMIN1_UID,
      reviewNote: "Verified TRC-20 USDT deposit to platform wallet.",
      updatedAt: pastDate(300),
    })
  );
  await assertSucceeds(
    admin1Db.collection("users").doc(ALICE_UID).update({
      planId: "GOLD",
      subscriptionStatus: "ACTIVE",
      dailyAuditsLimit: 999999,
      updatedAt: pastDate(200),
    })
  );

  // After Super Admin upgrades Alice to GOLD, Alice can voluntarily downgrade back to FREE
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planId: "FREE",
      subscriptionStatus: "ACTIVE",
      dailyAuditsLimit: 5,
      dailyAuditsUsed: 0,
      updatedAt: pastDate(100),
    })
  );
});

test("MetaTrader 4/5 connections enforce $20 min equity, owner isolation, and valid MT4/MT5 platforms", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@gmail.com",
    email_verified: true,
  }).firestore();

  const created = pastDate(2000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mt_connections").doc("mt5_deriv_1").set({
      userId: ALICE_UID,
      platform: "MT5",
      brokerId: "deriv",
      brokerName: "Deriv",
      serverName: "Deriv-Demo",
      accountLogin: "40981234",
      accountMode: "DEMO",
      equityUsd: 50.0,
      activeConnection: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject equity below $20.00 minimum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("mt_connections").doc("mt4_low").set({
      userId: ALICE_UID,
      platform: "MT4",
      brokerId: "exness",
      brokerName: "Exness",
      serverName: "Exness-Real2",
      accountLogin: "1002345",
      accountMode: "LIVE",
      equityUsd: 15.0,
      activeConnection: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject cross-user read or write
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("mt_connections").doc("mt5_deriv_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("mt_connections").get()
  );
});

test("Trade Journal records enforce WIN/LOSS/BREAKEVEN/OPEN validation, date format, and owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@gmail.com",
    email_verified: true,
  }).firestore();

  const created = pastDate(3000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trade_journal").doc("tj_1").set({
      userId: ALICE_UID,
      pair: "V75",
      direction: "BUY",
      platformType: "MT5",
      brokerId: "deriv",
      outcome: "WIN",
      entryPrice: 120500.5,
      stopLoss: 119800.0,
      takeProfit: 122600.0,
      lotSize: 0.01,
      pnlUsd: 21.0,
      realizedR: 3.0,
      tradeDateUtc: "2026-12-07",
      notes: "M15 MSS + Discount OB reaction.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Update outcome from OPEN -> LOSS preserving createdAt succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trade_journal").doc("tj_1").update({
      outcome: "LOSS",
      pnlUsd: -7.0,
      realizedR: -1.0,
      updatedAt: pastDate(500),
    })
  );

  // Reject invalid tradeDateUtc format
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("trade_journal").doc("tj_bad_date").set({
      userId: ALICE_UID,
      pair: "EURUSD",
      direction: "SELL",
      platformType: "MT4",
      brokerId: "exness",
      outcome: "WIN",
      entryPrice: 1.085,
      stopLoss: 1.09,
      takeProfit: 1.07,
      lotSize: 0.1,
      pnlUsd: 150.0,
      realizedR: 3.0,
      tradeDateUtc: "12/07/2026",
      notes: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject cross-user journal access
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("trade_journal").doc("tj_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("trade_journal").get()
  );
});

test("Super Admins can publish broker_configs with IB referral links readable by signed-in users", async () => {
  const admin1Db = testEnv.authenticatedContext(ADMIN1_UID, {
    email: ADMIN1_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    admin1Db.collection("broker_configs").doc("deriv").set({
      brokerName: "Deriv",
      legalEntity: "Deriv Group (Deriv (FX) Ltd)",
      officialWebsite: "https://deriv.com",
      referralUrl: "https://track.deriv.com/_pierolo_ib_123/",
      ibPartnerId: "pierolo_ib_123",
      commissionModel: "REVENUE_SHARE",
      lifecycleState: "ACTIVE",
      publishedInDirectory: true,
      legalDisclosure: "24/7 Synthetics & MT5.",
      platformsCsv: "Deriv MT5 (DMT5), Deriv X",
      marketsCsv: "Volatility Indices, Forex",
      allowedHostsCsv: "deriv.com, track.deriv.com",
      extractedIbCode: "_pierolo_ib_123",
      customBroker: false,
      updatedByUid: ADMIN1_UID,
      updatedAt: pastDate(500),
    })
  );

  await assertSucceeds(aliceDb.collection("broker_configs").get());
  await assertFails(
    aliceDb.collection("broker_configs").doc("deriv").update({
      referralUrl: "https://evil.example.com",
      updatedAt: pastDate(200),
    })
  );
});
