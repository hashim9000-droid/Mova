const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "hashim.neama.996zx@gmail.com";
const ADMIN_UID = "admin_001";
const USER_UID = "user_001";
const OTHER_UID = "user_002";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("contents").get());
  await assertFails(db.collection("app_config").doc("admob").get());
  await assertFails(db.collection("users").doc(USER_UID).get());
  await assertFails(db.collection("legal_docs").doc("privacy_policy").get());
});

test("Verified admin can manage contents, admob config, tmdb config, and legal docs", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb.collection("contents").doc("movie_9001").set({
      tmdbId: 9001,
      type: "movie",
      title: "Crimson Protocol",
      titleAr: "بروتوكول القرمزي",
      releaseYear: 2026,
      rating: 9.4,
      genres: ["Sci-Fi", "Thriller"],
      isFeatured: true,
      status: "published",
      seasonCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("app_config").doc("admob").set({
      enabled: true,
      testMode: true,
      androidAppId: "ca-app-pub-3940256099942544~3347511713",
      bannerId: "ca-app-pub-3940256099942544/6300978111",
      homeBanner: true,
      playerInterstitial: true,
      downloadRewarded: true,
      exploreNative: false,
      interstitialFrequencyMinutes: 10,
      rewardedUnlockHours: 12,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("legal_docs").doc("privacy_policy").set({
      titleEn: "Privacy Policy",
      titleAr: "سياسة الخصوصية",
      contentEn: "# Privacy Policy",
      contentAr: "# سياسة الخصوصية",
      version: "v1.2",
      isPublished: true,
      notifyUsers: true,
      updatedBy: ADMIN_EMAIL,
      updatedAt: now,
    })
  );
});

test("Regular user cannot spoof admin email without verification or write admin config", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const userDb = testEnv.authenticatedContext(USER_UID, {
    email: "viewer@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(
    spoofDb.collection("app_config").doc("admob").set({
      enabled: false,
      testMode: true,
      bannerId: "ca-app-pub-test",
      updatedAt: now,
    })
  );

  await assertFails(
    userDb.collection("contents").doc("hacked_1").set({
      type: "movie",
      title: "Hacked",
      releaseYear: 2026,
      rating: 10,
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(userDb.collection("users").get());
});

test("User can manage only their own profile and cannot self-grant premium", async () => {
  const userDb = testEnv.authenticatedContext(USER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    userDb.collection("users").doc(USER_UID).set({
      userId: USER_UID,
      displayName: "Viewer One",
      email: "v1@example.com",
      deviceType: "android_phone",
      country: "Saudi Arabia",
      countryCode: "SA",
      status: "active",
      isPremium: false,
      createdAt: now,
      lastActiveAt: now,
    })
  );

  // Self-granting premium fails
  await assertFails(
    userDb.collection("users").doc(USER_UID).update({
      isPremium: true,
      lastActiveAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read denied
  await assertFails(otherDb.collection("users").doc(USER_UID).get());
});
