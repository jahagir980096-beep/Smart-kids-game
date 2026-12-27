const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_123";
const BOB_UID = "bob_student_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    studentName: "सानो साथी",
    gradeLevel: "कक्षा १",
    avatarEmoji: "🦁",
    totalStars: 0,
    rewardPoints: 0,
    gamesPlayed: 0,
    correctAnswers: 0,
    totalQuestions: 0,
    learningTimeSeconds: 0,
    currentLevel: 1,
    dailyChallengeDate: "2026-12-22",
    dailyChallengeProgress: 0,
    dailyChallengeCompleted: false,
    unlockedBadges: [],
    completedGameIds: [],
    completedLessonIds: [],
    voiceEnabled: true,
    soundEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validSessionPayload(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    gameId: "nepali_swar_vyanjan",
    gameTitle: "नेपाली स्वर र व्यञ्जन",
    category: "NEPALI",
    difficulty: "EASY",
    score: 5,
    totalQuestions: 5,
    starsEarned: 6,
    durationSeconds: 42,
    completed: true,
    playedDate: "2026-12-22",
    createdAt: ts,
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

test("Unauthenticated user cannot read or write student profiles or game sessions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("game_sessions").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("game_sessions")
      .doc("sess_1")
      .set(validSessionPayload(ALICE_UID))
  );
});

test("Authenticated owner can create, read, and partially update StudentProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  // Action 1: Update profile name & audio settings
  await assertSucceeds(
    profileRef.update({
      studentName: "आरोहण",
      gradeLevel: "कक्षा २",
      voiceEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Record game progress, stars, daily challenge, and achievements
  await assertSucceeds(
    profileRef.update({
      totalStars: 6,
      rewardPoints: 60,
      gamesPlayed: 1,
      correctAnswers: 5,
      totalQuestions: 5,
      learningTimeSeconds: 42,
      currentLevel: 1,
      dailyChallengeDate: "2026-12-22",
      dailyChallengeProgress: 1,
      dailyChallengeCompleted: false,
      unlockedBadges: ["first_star"],
      completedGameIds: ["nepali_swar_vyanjan"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field ("shadow update")
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    profileRef.update({
      totalStars: 10,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject @DocumentId 'id' written inside create payload
  await assertFails(
    aliceDb.collection("users").doc("other_uid").set({
      ...validProfilePayload(ALICE_UID),
      id: "other_uid",
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID));
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("game_sessions")
      .doc("sess_alice_1")
      .set(validSessionPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      studentName: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("game_sessions").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("game_sessions")
      .doc("sess_bob_inject")
      .set(validSessionPayload(BOB_UID))
  );
  // Root collection listing of users is forbidden
  await assertFails(bobDb.collection("users").get());
});

test("GameSession subcollection: owner create, list, delete succeed; invalid payloads & updates fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sessionsCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("game_sessions");

  // Empty subcollection list query succeeds (no existing() reference on list)
  await assertSucceeds(sessionsCol.orderBy("createdAt", "desc").limit(100).get());

  // Valid create mirrors Kotlin repository
  await assertSucceeds(
    sessionsCol.doc("sess_20261222_001").set(validSessionPayload(ALICE_UID))
  );

  // Read back and list
  await assertSucceeds(sessionsCol.doc("sess_20261222_001").get());
  await assertSucceeds(sessionsCol.orderBy("createdAt", "desc").limit(100).get());

  // Append-only: updates to game_sessions must be denied
  await assertFails(
    sessionsCol.doc("sess_20261222_001").update({ score: 999 })
  );

  // Invalid category or score > totalQuestions must be denied
  await assertFails(
    sessionsCol.doc("sess_bad_cat").set({
      ...validSessionPayload(ALICE_UID),
      category: "INVALID",
    })
  );
  await assertFails(
    sessionsCol.doc("sess_bad_score").set({
      ...validSessionPayload(ALICE_UID),
      score: 10,
      totalQuestions: 5,
    })
  );

  // Owner can delete session (for Parent Dashboard progress reset)
  await assertSucceeds(sessionsCol.doc("sess_20261222_001").delete());
});
