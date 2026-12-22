const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";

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

test("notas_estudio: read, set, update, and delete succeed with exact 4 fields; other collections fail", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = Date.now();

  await assertSucceeds(db.collection("notas_estudio").get());

  await assertSucceeds(
    db.collection("notas_estudio").doc("nota_1").set({
      id: "nota_1",
      titulo: "Estudio Hebreos 4:12",
      contenido: "La palabra de Dios es viva y eficaz.",
      fechaActualizacion: now,
    })
  );

  await assertSucceeds(
    db.collection("notas_estudio").doc("nota_1").set({
      id: "nota_1",
      titulo: "Estudio Hebreos 4:12 (Editado)",
      contenido: "Actualización del estudio.",
      fechaActualizacion: now + 1000,
    })
  );

  // Reject mismatched id
  await assertFails(
    db.collection("notas_estudio").doc("nota_2").set({
      id: "otro_id",
      titulo: "Inválida",
      contenido: "Debe fallar",
      fechaActualizacion: now,
    })
  );

  // Reject extra fields
  await assertFails(
    db.collection("notas_estudio").doc("nota_3").set({
      id: "nota_3",
      titulo: "Extra",
      contenido: "Debe fallar",
      fechaActualizacion: now,
      extra: "no permitido",
    })
  );

  // Reject other collections
  await assertFails(db.collection("otra_coleccion").get());
  await assertFails(
    db.collection("otra_coleccion").doc("doc_1").set({ foo: "bar" })
  );

  await assertSucceeds(db.collection("notas_estudio").doc("nota_1").delete());
});
