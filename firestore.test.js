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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("profiles").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("videos").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("comments").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("likes").get());
  await assertFails(
    unauthDb.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "alice.dance",
      displayName: "Alice",
      bio: "",
      avatarColorHex: "#FFC145",
      visibility: "public",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Profiles: owner create, partial update, cross-user isolation, and filtered list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "alice.dance",
      displayName: "Alice Ngoma",
      bio: "Dar es Salaam",
      avatarColorHex: "#FFC145",
      visibility: "public",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered list query matches Kotlin repository
  await assertSucceeds(
    bobDb.collection("profiles").where("visibility", "==", "public").get()
  );

  // Unfiltered list rejected
  await assertFails(bobDb.collection("profiles").get());

  // Owner partial update (including avatarColorHex and avatarUri) succeeds
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      displayName: "Alice Updated",
      bio: "Ngoma za Pwani",
      avatarColorHex: "#10C98F",
      avatarUri: "file:///data/user/0/com.aistudio.ngoni.xkmzpq/files/ngoni_avatars/alice.jpg",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / immutable username mutation / cross-user update
  await assertFails(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      username: "hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("profiles").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Videos & Photos: owner create, engagement increments, immutability, delete, and query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("videos").doc("vid_1").set({
      userId: ALICE_UID,
      authorUsername: "alice.dance",
      authorDisplayName: "Alice Ngoma",
      authorColorHex: "#FFC145",
      videoUri: "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
      mediaType: "video",
      caption: "Ngoma leo #ngoma #dar",
      tags: ["ngoma", "dar"],
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner creates a photo post with mediaType: "image"
  await assertSucceeds(
    aliceDb.collection("videos").doc("img_1").set({
      userId: ALICE_UID,
      authorUsername: "alice.dance",
      authorDisplayName: "Alice Ngoma",
      authorColorHex: "#FFC145",
      videoUri: "file:///data/user/0/com.aistudio.ngoni.xkmzpq/files/ngoni_videos/img_1.jpg",
      mediaType: "image",
      caption: "Picha nzuri #picha",
      tags: ["picha"],
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid mediaType
  await assertFails(
    aliceDb.collection("videos").doc("bad_1").set({
      userId: ALICE_UID,
      authorUsername: "alice.dance",
      authorDisplayName: "Alice Ngoma",
      authorColorHex: "#FFC145",
      videoUri: "file:///tmp/bad.bin",
      mediaType: "audio",
      caption: "Bad",
      tags: [],
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matches Kotlin repository
  await assertSucceeds(
    bobDb.collection("videos").where("visibility", "==", "public").get()
  );
  await assertSucceeds(
    bobDb.collection("videos").where("visibility", "==", "public").where("userId", "==", ALICE_UID).get()
  );
  // Unfiltered list rejected
  await assertFails(bobDb.collection("videos").get());

  // Bob can increment likesCount by 1
  await assertSucceeds(
    bobDb.collection("videos").doc("vid_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject jump > 1
  await assertFails(
    bobDb.collection("videos").doc("vid_1").update({
      likesCount: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject Bob editing Alice's caption or Alice mutating mediaType
  await assertFails(
    bobDb.collection("videos").doc("vid_1").update({
      caption: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("videos").doc("img_1").update({
      mediaType: "video",
      caption: "Changed",
      tags: [],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner can delete own post; other user cannot
  await assertFails(bobDb.collection("videos").doc("img_1").delete());
  await assertSucceeds(aliceDb.collection("videos").doc("img_1").delete());
});

test("Comments & user-scoped likes/follows enforce strict ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("comments").doc("c_1").set({
      videoId: "v1",
      userId: ALICE_UID,
      authorUsername: "alice.dance",
      authorColorHex: "#FFC145",
      text: "Moto sana!",
      visibility: "public",
      createdAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("comments").where("visibility", "==", "public").where("videoId", "==", "v1").get()
  );
  await assertFails(bobDb.collection("comments").get());
  await assertFails(bobDb.collection("comments").doc("c_1").delete());

  // User-scoped likes & follows
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("likes").doc("v1").set({
      videoId: "v1",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("follows").doc("u_amani").set({
      targetUserId: "u_amani",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("likes").get()
  );

  // Cross-user read/write on likes/follows denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("likes").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("follows").doc("u_amani").set({
      targetUserId: "u_amani",
      createdAt: now,
    })
  );
});

test("Notifications: follower can notify recipient, only recipient can read/mark-read/delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Alice creates a follow notification for Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(BOB_UID).collection("notifications").doc("n_follow_alice").set({
      recipientId: BOB_UID,
      actorId: ALICE_UID,
      actorUsername: "alice.dance",
      actorDisplayName: "Alice Ngoma",
      actorColorHex: "#FFC145",
      actorAvatarUri: "",
      type: "follow",
      targetId: ALICE_UID,
      previewText: "ameanza kukufollow kwenye Ngoni",
      read: false,
      createdAt: now,
    })
  );

  // Alice cannot spoof actorId or notify herself
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("notifications").doc("n_spoof").set({
      recipientId: BOB_UID,
      actorId: "someone_else",
      actorUsername: "alice.dance",
      actorDisplayName: "Alice Ngoma",
      actorColorHex: "#FFC145",
      type: "follow",
      targetId: ALICE_UID,
      previewText: "spoof",
      read: false,
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_self").set({
      recipientId: ALICE_UID,
      actorId: ALICE_UID,
      actorUsername: "alice.dance",
      actorDisplayName: "Alice Ngoma",
      actorColorHex: "#FFC145",
      type: "follow",
      targetId: ALICE_UID,
      previewText: "self",
      read: false,
      createdAt: now,
    })
  );

  // Alice cannot read Bob's notifications; Bob can read and mark read
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("notifications").get()
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("notifications").get()
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("notifications").doc("n_follow_alice").update({
      read: true,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("notifications").doc("n_follow_alice").delete()
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("notifications").doc("n_follow_alice").delete()
  );
});
