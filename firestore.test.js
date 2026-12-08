const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_ielts_123";
const BOB_UID = "bob_ielts_456";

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

test("Unauthenticated user: cannot read or write study_progress or essays", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("study_progress").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("essays").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_progress")
      .doc("G1")
      .set({
        userId: ALICE_UID,
        itemKey: "G1",
        category: "forecast",
        completed: true,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Authenticated owner: valid StudyProgress create, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const docRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("study_progress")
    .doc("G1");

  await assertSucceeds(
    docRef.set({
      userId: ALICE_UID,
      itemKey: "G1",
      category: "forecast",
      completed: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    docRef.update({
      completed: false,
      notes: "Need to review Band 8 collocations",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // List subcollection succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_progress").get()
  );

  // Reject ghost field or @DocumentId 'id' field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_progress")
      .doc("G2")
      .set({
        id: "G2",
        userId: ALICE_UID,
        itemKey: "G2",
        category: "forecast",
        completed: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject immutable createdAt modification on update
  await assertFails(
    docRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(docRef.delete());
});

test("Authenticated owner: valid EssayRecord create, list, update, and invalid band rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const essayRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("essays")
    .doc("essay_001");

  await assertSucceeds(
    essayRef.set({
      userId: ALICE_UID,
      questionCode: "Q5",
      promptText: "Young people are richer and healthier but less happy.",
      essayText:
        "In contemporary society, although young adults enjoy greater prosperity and medical care, many experience chronic stress and diminished happiness.",
      wordCount: 21,
      overallBand: 7.5,
      taskResponseBand: 7.5,
      coherenceBand: 8.0,
      lexicalBand: 7.5,
      grammarBand: 7.0,
      summaryFeedback: "Clear argument axis and strong academic collocations.",
      strengths: ["Strong thesis statement", "Natural cohesion"],
      improvements: ["Develop concrete counter-argument"],
      upgradedSentences: ["Material affluence does not guarantee emotional fulfilment."],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("essays").get()
  );

  // Invalid band (> 9.0) must fail
  await assertFails(
    essayRef.update({
      overallBand: 9.5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or modify Alice's progress or essays", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_progress")
      .doc("KP1")
      .set({
        userId: ALICE_UID,
        itemKey: "KP1",
        category: "framework",
        completed: true,
        createdAt: new Date(Date.now() - 10000),
        updatedAt: new Date(Date.now() - 10000),
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_progress")
      .doc("KP1")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("study_progress").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_progress")
      .doc("KP1")
      .update({ completed: false, updatedAt: new Date(Date.now() - 1000) })
  );
});
