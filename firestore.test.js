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

function buildValidMovie(uid, ts, published = true) {
  return {
    title: "Kampala Nights",
    tagline: "Every neon reflection hides a secret.",
    description: "An investigator races across Kampala to recover an encrypted ledger.",
    genre: "Thriller",
    director: "Ssemakula Ronald",
    cast: ["Grace Nakato", "David Okello"],
    language: "English • Luganda",
    releaseYear: 2026,
    durationMinutes: 118,
    rating: 4.9,
    ageRating: "16+",
    posterUrl: "",
    posterKey: "img_poster_kampala_nights",
    priceUgx: 2000,
    published,
    featured: true,
    createdBy: uid,
    createdAt: ts,
    updatedAt: ts,
  };
}

function buildValidProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Bernluck Benks",
    email: "alice@example.com",
    phoneNumber: "0772123456",
    preferredProvider: "MTN_MOMO",
    favoriteGenre: "Action",
    avatarId: "gold_reel",
    bio: "Kampala cinema fan",
    watchlistIds: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function buildValidPurchase(uid, movieId, ts) {
  return {
    userId: uid,
    movieId,
    movieTitle: "Kampala Nights",
    amountUgx: 2000,
    paymentProvider: "MTN_MOMO",
    phoneNumber: "0772123456",
    transactionRef: "BNK-MOMO-928371",
    status: "COMPLETED",
    purchasedAt: ts,
  };
}

test("Public Movie catalog: anyone worldwide can read published movies; unpublished & unfiltered queries fail", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("movies").doc("kampala_nights").set(buildValidMovie(ALICE_UID, past, true));
    await db.collection("movies").doc("secret_draft").set(buildValidMovie(ALICE_UID, past, false));
  });

  // Anyone (even unauthenticated worldwide visitors) can fetch published movie details & list
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("movies").doc("kampala_nights").get());
  await assertSucceeds(unauthDb.collection("movies").doc("non_existent_id").get());
  await assertSucceeds(unauthDb.collection("movies").where("published", "==", true).get());

  // Cannot read unpublished draft or run unfiltered list query
  await assertFails(unauthDb.collection("movies").doc("secret_draft").get());
  await assertFails(unauthDb.collection("movies").get());

  // Unauthenticated cannot create/update/delete movies
  await assertFails(
    unauthDb.collection("movies").doc("new_movie").set(buildValidMovie(ALICE_UID, past, true))
  );
});

test("Movie catalog creation: authenticated user can seed valid movie; price tampering & updates fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("movies").doc("nile_horizon").set(buildValidMovie(ALICE_UID, past, true))
  );

  // Reject price tampering
  await assertFails(
    aliceDb.collection("movies").doc("bad_price").set({
      ...buildValidMovie(ALICE_UID, past, true),
      priceUgx: 100,
    })
  );

  // Reject client update or delete
  await assertFails(
    aliceDb.collection("movies").doc("nile_horizon").update({ title: "Tampered" })
  );
  await assertFails(aliceDb.collection("movies").doc("nile_horizon").delete());
});

test("Unauthenticated user cannot read or write user profiles or purchases", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("purchases").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("purchases")
      .doc("kampala_nights")
      .set(buildValidPurchase(ALICE_UID, "kampala_nights", past))
  );
});

test("Owner can create, read, partially update profile and watchlist", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Cinema",
      phoneNumber: "0701987654",
      preferredProvider: "AIRTEL_MONEY",
      favoriteGenre: "Thriller",
      avatarId: "crimson_ticket",
      bio: "Weekend movie lover",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      watchlistIds: ["kampala_nights", "nile_horizon"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Cross-user isolation: Alice cannot list users or access Bob's profile or purchases", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(buildValidProfile(BOB_UID, past));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("purchases")
      .doc("kampala_nights")
      .set(buildValidPurchase(BOB_UID, "kampala_nights", past));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("purchases").get()
  );
});

test("Movie purchases: owner can list empty/populated purchases and create UGX 2000 receipt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("purchases").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("purchases")
      .doc("kampala_nights")
      .set(buildValidPurchase(ALICE_UID, "kampala_nights", past))
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("purchases")
      .doc("cyber_victoria")
      .set({
        ...buildValidPurchase(ALICE_UID, "cyber_victoria", past),
        amountUgx: 500,
      })
  );
});
