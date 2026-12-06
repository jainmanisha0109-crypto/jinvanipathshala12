const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_seeker_1";
const BOB_UID = "bob_seeker_2";
const ADMIN_UID = "admin_user_1";
const ADMIN_EMAIL = "jain.manisha0109@gmail.com";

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

function adminContext(verified = true) {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: verified,
  });
}

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

// --- 1. UNAUTHENTICATED ACCESS DENIAL ---

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("suvichars").where("published", "==", true).get());
  await assertFails(unauthDb.collection("lessons").where("published", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

// --- 2. USER PROFILE & PROGRESS ISOLATION ---

test("User can create and update own profile & progress, but cannot access another user's data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // Mirror JinVaniRepository.ensureUserProfile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Jain",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Updated",
      updatedAt: pastDate(1000),
    })
  );

  // Reject ghost field (Shadow Update Test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice",
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Mirror JinVaniRepository.saveUserProgress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("main").set({
      userId: ALICE_UID,
      japCount: 27,
      malasCompleted: 2,
      selectedMantraId: "navkar",
      soundEnabled: true,
      vibrateEnabled: true,
      quizStreak: 4,
      lastQuizDate: "2026-12-06",
      lastQuizScore: 5,
      completedLessonIds: ["seed_les_1"],
      tambolaWins: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror JinVaniRepository.observeUserProgress & partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("main").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("main").update({
      japCount: 28,
      malasCompleted: 2,
      selectedMantraId: "bhaktamar",
      soundEnabled: true,
      vibrateEnabled: false,
      quizStreak: 4,
      lastQuizDate: "2026-12-06",
      lastQuizScore: 5,
      completedLessonIds: ["seed_les_1"],
      tambolaWins: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Reject out-of-bounds japCount (> 108)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("main").update({
      japCount: 500,
      updatedAt: pastDate(500),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("progress").doc("main").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("progress").doc("main").update({
      japCount: 0,
      updatedAt: pastDate(500),
    })
  );
});

// --- 3. REEL LIKES SUBCOLLECTION ---

test("User can toggle own reel likes and list own subcollection; Bob is blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reelLikes").doc("seed_reel_1").set({
      userId: ALICE_UID,
      reelId: "seed_reel_1",
      liked: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reelLikes").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reelLikes").doc("seed_reel_1").update({
      liked: false,
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reelLikes").get());
});

// --- 4. ADMIN RBAC, EMAIL SPOOFING, AND CONTENT CRUD ---

test("Verified admin can create/update/delete spiritual content; unverified email & regular users are blocked", async () => {
  const adminDb = adminContext(true).firestore();
  const spoofedAdminDb = adminContext(false).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  const suvicharPayload = {
    quoteHindi: "अहिंसा सबसे बड़ा धर्म है",
    quoteEnglish: "Non-violence is the highest religion.",
    author: "Bhagwan Mahavira",
    published: true,
    createdAt: created,
    updatedAt: created,
  };

  // Email Spoofing Test (email matches admin, email_verified == false -> MUST FAIL)
  await assertFails(
    spoofedAdminDb.collection("suvichars").doc("suv_1").set(suvicharPayload)
  );

  // Regular user cannot write admin content
  await assertFails(
    aliceDb.collection("suvichars").doc("suv_1").set(suvicharPayload)
  );

  // Verified admin succeeds
  await assertSucceeds(
    adminDb.collection("suvichars").doc("suv_1").set(suvicharPayload)
  );

  // Future timestamp rejected
  await assertFails(
    adminDb.collection("suvichars").doc("suv_future").set({
      ...suvicharPayload,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // @DocumentId `id` field rejected in payload
  await assertFails(
    adminDb.collection("suvichars").doc("suv_bad_id").set({
      id: "suv_bad_id",
      ...suvicharPayload,
    })
  );

  // Admin updates suvichar cleanly
  await assertSucceeds(
    adminDb.collection("suvichars").doc("suv_1").update({
      quoteHindi: "अहिंसा परमो धर्मः",
      quoteEnglish: "Non-violence is the supreme duty.",
      author: "Bhagwan Mahavira",
      published: true,
      updatedAt: pastDate(1000),
    })
  );

  // Admin creates lesson, bhajan, reel, quizQuestion, tambolaTerm
  await assertSucceeds(
    adminDb.collection("lessons").doc("les_1").set({
      title: "Nav Tattva",
      titleHindi: "नव तत्व",
      category: "Tattva",
      summary: "Nine fundamentals of Jain reality.",
      content: "Jiva, Ajiva, Punya, Papa, Asrava, Bandha, Samvara, Nirjara, Moksha.",
      keyTakeaway: "Practice awareness daily.",
      readMinutes: 4,
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("bhajans").doc("bhj_1").set({
      title: "Navkar Mahamantra",
      titleHindi: "णमोकार महामंत्र",
      artist: "Traditional",
      durationSeconds: 95,
      lyrics: "णमो अरिहंताणं",
      audioUrl: "",
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("reels").doc("reel_1").set({
      title: "Essence of Ahimsa",
      quoteHindi: "अहिंसा परमो धर्मः",
      caption: "Begin with gentle thoughts.",
      author: "Bhagwan Mahavira",
      category: "Ahimsa",
      themeIndex: 0,
      videoUrl: "",
      baseLikes: 108,
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("quizQuestions").doc("q_1").set({
      question: "How many beads are in one Jap Mala?",
      questionHindi: "एक जप माला में कितने मनके होते हैं?",
      options: ["54", "72", "108", "124"],
      correctIndex: 2,
      explanation: "108 represents the virtues of Panch Parmeshthi.",
      category: "Mantra",
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("tambolaTerms").doc("t_1").set({
      term: "Anekantavada",
      termHindi: "अनेकांतवाद",
      meaning: "Truth has many valid viewpoints.",
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Regular signed-in user can list published collections with aligned filter
  await assertSucceeds(aliceDb.collection("suvichars").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("lessons").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("bhajans").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("reels").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("quizQuestions").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("tambolaTerms").where("published", "==", true).get());

  // Unfiltered list queries MUST FAIL (Query Trust Test)
  await assertFails(aliceDb.collection("suvichars").get());
  await assertFails(aliceDb.collection("lessons").get());

  // Regular user cannot self-promote in /admins
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set({ role: "admin" }));

  // Admin can delete
  await assertSucceeds(adminDb.collection("suvichars").doc("suv_1").delete());
  await assertFails(aliceDb.collection("lessons").doc("les_1").delete());
});

// --- 5. PROFILES COLLECTION & ROLE-BASED ACCESS CONTROL ---

test("Profiles table assigns admin role only to verified bootstrapped email and blocks role escalation", async () => {
  const adminDb = adminContext(true).firestore();
  const spoofedAdminDb = adminContext(false).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // Verified bootstrapped admin creates profile with role: "admin"
  await assertSucceeds(
    adminDb.collection("profiles").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      email: ADMIN_EMAIL,
      displayName: "Manisha Jain",
      role: "admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Spoofed unverified admin email CANNOT create profile with role: "admin"
  await assertFails(
    spoofedAdminDb.collection("profiles").doc("spoofed_uid").set({
      userId: "spoofed_uid",
      email: ADMIN_EMAIL,
      displayName: "Spoofed",
      role: "admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Regular user CANNOT self-assign role: "admin" on signup
  await assertFails(
    aliceDb.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Regular user succeeds with role: "user"
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "user",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Regular user can update displayName but CANNOT escalate role to "admin"
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      displayName: "Alice Updated",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(500),
    })
  );

  // Cross-user PII isolation on /profiles
  await assertFails(bobDb.collection("profiles").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("profiles").get());
});

