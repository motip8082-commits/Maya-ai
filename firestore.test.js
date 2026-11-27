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

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Aarav",
    email: "aarav@example.com",
    selectedCharacterId: "maya",
    preferredLanguage: "hinglish",
    voiceEnabled: true,
    handsFreeEnabled: false,
    speechRate: 1.0,
    wakeWordEnabled: false,
    lowSpec2dFallback: false,
    currentMood: "Focused",
    cloudBackupEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user: denied on profile, memories, messages, tasks", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("memories").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("messages").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
});

test("Owner: valid UserProfile create, partial update, and immutable field protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedCharacterId: "nixon",
      currentMood: "Energetic",
      speechRate: 1.15,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid character enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedCharacterId: "unknown_bot",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner: MemoryItem create, update, list, and delete succeed; extra id field fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const memCol = aliceDb.collection("users").doc(ALICE_UID).collection("memories");

  await assertSucceeds(
    memCol.doc("mem_1").set({
      userId: ALICE_UID,
      title: "Morning Routine",
      content: "Remind me to hydrate at 8 AM.",
      category: "preference",
      favourite: true,
      characterId: "maya",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(memCol.get());

  await assertSucceeds(
    memCol.doc("mem_1").update({
      favourite: false,
      content: "Remind me to hydrate at 7:30 AM.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    memCol.doc("mem_2").set({
      id: "mem_2",
      userId: ALICE_UID,
      title: "Bad payload",
      content: "Should reject @DocumentId field",
      category: "note",
      favourite: false,
      characterId: "maya",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(memCol.doc("mem_1").delete());
});

test("Owner: ChatMessageItem & AssistantTask lifecycle and terminal task lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const msgCol = aliceDb.collection("users").doc(ALICE_UID).collection("messages");
  const taskCol = aliceDb.collection("users").doc(ALICE_UID).collection("tasks");

  await assertSucceeds(
    msgCol.doc("msg_1").set({
      userId: ALICE_UID,
      sender: "assistant",
      characterId: "babe",
      text: "Namaste! How can I help you today?",
      favourite: false,
      taskStepSummary: "Greeting initialized",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    msgCol.doc("msg_1").update({
      favourite: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    taskCol.doc("task_1").set({
      userId: ALICE_UID,
      title: "Open YouTube for lo-fi study music",
      steps: ["Parse intent", "Confirm launch", "Open YouTube"],
      status: "pending",
      actionType: "youtube",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    taskCol.doc("task_1").update({
      status: "completed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Completed tasks cannot be reopened or modified
  await assertFails(
    taskCol.doc("task_1").update({
      status: "running",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation & future timestamp rejection", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const bobDb = ctx.firestore();
    await bobDb.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, created));
    await bobDb.collection("users").doc(BOB_UID).collection("memories").doc("bob_mem").set({
      userId: BOB_UID,
      title: "Bob Secret",
      content: "Private note",
      category: "personal",
      favourite: false,
      characterId: "mh",
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("memories").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("memories").doc("bob_mem").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("memories").doc("future_mem").set({
      userId: ALICE_UID,
      title: "Future",
      content: "Tampered clock",
      category: "fact",
      favourite: false,
      characterId: "maya",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
