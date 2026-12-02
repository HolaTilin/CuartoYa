import assert from "node:assert/strict";
import { randomBytes } from "node:crypto";
import { test } from "node:test";
import { CreateTableCommand, DynamoDBClient, PutItemCommand, waitUntilTableExists } from "@aws-sdk/client-dynamodb";

const tablas = [
  "USUARIO", "HABITACION", "IMAGEN_HABITACION", "CARACTERISTICA", "HABITACION_CARACTERISTICA",
  "FAVORITO", "CONVERSACION", "MENSAJE", "VISITA", "RESENA"
];
const endpoint = process.env.DYNAMODB_ENDPOINT;
if (endpoint) {
  const url = new URL(endpoint);
  assert.equal(url.protocol, "http:");
  assert.ok(["localhost", "127.0.0.1"].includes(url.hostname), "Usa DynamoDB Local");
}

// Las pruebas siempre usan credenciales ficticias y tablas con un prefijo único.
process.env.AWS_REGION = "us-east-1";
process.env.AWS_ACCESS_KEY_ID = "local";
process.env.AWS_SECRET_ACCESS_KEY = "local";
delete process.env.AWS_SESSION_TOKEN;
process.env.SESSION_SECRET = randomBytes(32).toString("hex");
process.env.BUCKET_IMAGENES = "cuartoya-pruebas-locales";
const prefijo = "test-" + randomBytes(4).toString("hex") + "-";
for (const tabla of tablas) process.env["TABLA_" + tabla] = prefijo + tabla;
const { handler } = await import("./index.mjs");

async function llamar(metodo, ruta, { cuerpo, token, consulta } = {}) {
  const response = await handler({
    version: "2.0",
    rawPath: ruta,
    headers: token ? { authorization: "Bearer " + token } : {},
    requestContext: { domainName: "api.example.invalid", stage: "dev", http: { method: metodo } },
    queryStringParameters: consulta,
    body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo)
  });
  const body = response.body ? JSON.parse(response.body) : {};
  return { status: response.statusCode, data: body.data, error: body.mensaje, location: response.headers?.Location };
}

async function verificar(metodo, ruta, status, opciones) {
  const resultado = await llamar(metodo, ruta, opciones);
  assert.equal(resultado.status, status, metodo + " " + ruta + " " + (resultado.error || ""));
  return resultado.data;
}

test("estado de la API y carga de datos reservada a Lambda", async () => {
  const estado = await verificar("GET", "/dev/health", 200);
  assert.equal(estado.estado, "ok");
  await verificar("GET", "/seed", 404);
  await verificar("POST", "/seed", 404, { cuerpo: { accion: "seed" } });
  await verificar("GET", "/habitaciones/habitacion/imagenes/extra", 404);
});

test("fotos con enlace temporal y carga protegida", async () => {
  const foto = await llamar("GET", "/imagenes/9cb9e090-789a-4c86-aaf4-c50d76dfd927.jpg");
  assert.equal(foto.status, 302);
  const destino = new URL(foto.location);
  assert.equal(destino.protocol, "https:");
  assert.equal(destino.searchParams.get("X-Amz-Expires"), "300");
  await verificar("POST", "/imagenes", 401, { cuerpo: { imagenBase64: "eA==" } });
  await verificar("GET", "/imagenes/no-existe", 404);
});

test("flujos de CuartoYa con DynamoDB Local", { skip: !endpoint }, async (t) => {
  const db = new DynamoDBClient({ endpoint });
  t.after(() => db.destroy());
  await Promise.all(tablas.map(async (tabla) => {
    const TableName = prefijo + tabla;
    await db.send(new CreateTableCommand({
      TableName,
      BillingMode: "PAY_PER_REQUEST",
      KeySchema: [{ AttributeName: "id", KeyType: "HASH" }],
      AttributeDefinitions: [{ AttributeName: "id", AttributeType: "S" }]
    }));
    await waitUntilTableExists({ client: db, maxWaitTime: 25 }, { TableName });
  }));

  for (let i = 0; i < 2; i++) {
    const demo = await handler({ accion: "seed" });
    assert.equal(demo.statusCode, 200, demo.body);
  }
  const catalogo = await verificar("GET", "/habitaciones", 200);
  assert.equal(catalogo.items.length, 4);
  assert.equal((await verificar("GET", "/caracteristicas", 200)).items.length, 10);
  const filtradas = await verificar("GET", "/habitaciones", 200, { consulta: { precio_max: "700" } });
  assert.equal(filtradas.items.length, 2);

  const datos = { nombre: "Persona", apellidos: "De prueba", password: "ClaveTemporal456!" };
  const a = await verificar("POST", "/usuarios/registro", 201, {
    cuerpo: { ...datos, correo: "arrendador@example.test", tipo_usuario: "arrendador" }
  });
  const b = await verificar("POST", "/usuarios/registro", 201, { cuerpo: { ...datos, correo: "estudiante@example.test" } });
  const c = await verificar("POST", "/usuarios/registro", 201, { cuerpo: { ...datos, correo: "otro@example.test" } });
  const duplicadas = await Promise.all([1, 2].map(() =>
    llamar("POST", "/usuarios/registro", { cuerpo: { ...datos, correo: "concurrencia@example.test" } })
  ));
  assert.deepEqual(duplicadas.map(x => x.status).sort(), [201, 409]);
  assert.ok(!a.password && !b.password && !c.password);
  const sesion = await verificar("POST", "/usuarios/login", 200, {
    cuerpo: { correo: b.correo, password: datos.password }
  });
  assert.equal(sesion.id, b.id);
  const sesionArrendador = await verificar("POST", "/usuarios/login", 200, {
    cuerpo: { correo: a.correo, password: datos.password }
  });
  assert.equal(sesionArrendador.tipo_usuario, "arrendador");
  await verificar("POST", "/usuarios/login", 401, { cuerpo: { correo: a.correo, password: "OtraClave123" } });
  await verificar("GET", "/usuarios/" + b.id, 401);
  const publico = await verificar("GET", "/usuarios/" + a.id, 200, { token: b.token });
  assert.ok(!("correo" in publico) && !("telefono" in publico));
  await verificar("PUT", "/usuarios/" + a.id, 403, { token: b.token, cuerpo: { nombre: "Cambio" } });
  const perfil = await verificar("PUT", "/usuarios/" + b.id, 200, {
    token: b.token, cuerpo: { nombre: "Nombre actualizado", tipo_usuario: "estudiante" }
  });
  assert.equal(perfil.tipo_usuario, "estudiante");
  await verificar("PUT", "/usuarios/" + b.id, 403, { token: b.token, cuerpo: { tipo_usuario: "arrendador" } });
  await verificar("GET", "/usuarios/" + b.id + "/favoritos", 403, { token: c.token });
  await verificar("POST", "/imagenes", 400, { token: a.token, cuerpo: { imagenBase64: "eA==" } });
  await verificar("POST", "/imagenes", 400, { token: b.token, cuerpo: { imagenBase64: "eA==" } });

  const nueva = {
    titulo: "Cuarto de prueba en San Miguel",
    descripcion: "Anuncio ficticio para probar la API.",
    precio: 650,
    ubicacion: "San Miguel, Lima (referencial)|-12.078000,-77.089000",
    caracteristicas: ["car-wifi"]
  };
  await verificar("POST", "/habitaciones", 401, { cuerpo: nueva });
  await verificar("POST", "/habitaciones", 403, { token: b.token, cuerpo: nueva });
  await verificar("POST", "/habitaciones", 403, { token: b.token, cuerpo: { ...nueva, id_usuario: a.id } });
  await verificar("POST", "/habitaciones", 400, {
    token: a.token, cuerpo: { ...nueva, ubicacion: "Ciudad de México|19.43,-99.13" }
  });
  const h = await verificar("POST", "/habitaciones", 201, { token: a.token, cuerpo: nueva });
  assert.equal(h.id_usuario, a.id);
  assert.equal(h.caracteristicas[0].id, "car-wifi");
  const ruta = "/habitaciones/" + h.id;
  await verificar("PUT", ruta, 403, { token: b.token, cuerpo: { precio: 1 } });
  const idAnterior = "publicacion-anterior";
  await db.send(new PutItemCommand({
    TableName: prefijo + "HABITACION",
    Item: {
      id: { S: idAnterior },
      id_usuario: { S: b.id },
      titulo: { S: nueva.titulo },
      descripcion: { S: nueva.descripcion },
      precio: { N: String(nueva.precio) },
      ubicacion: { S: nueva.ubicacion },
      estado: { S: "pausada" }
    }
  }));
  const rutaAnterior = "/habitaciones/" + idAnterior;
  await verificar("GET", rutaAnterior, 200, { token: b.token });
  await verificar("PUT", rutaAnterior, 403, { token: b.token, cuerpo: { precio: 700 } });
  await verificar("PATCH", rutaAnterior + "/estado", 403, { token: b.token, cuerpo: { estado: "disponible" } });
  await verificar("POST", rutaAnterior + "/imagenes", 403, {
    token: b.token, cuerpo: { url_imagen: "https://example.test/imagen.jpg" }
  });
  await verificar("DELETE", rutaAnterior, 403, { token: b.token });
  await verificar("PUT", ruta, 404, { token: a.token, cuerpo: { precio: 750, caracteristicas: ["desconocida"] } });
  assert.equal((await verificar("GET", ruta, 200)).precio, 650);
  assert.equal((await verificar("PUT", ruta, 200, { token: a.token, cuerpo: { precio: 700 } })).precio, 700);
  const favorito = await verificar("POST", "/favoritos", 201, { token: b.token, cuerpo: { id_habitacion: h.id } });
  assert.equal((await verificar("POST", "/favoritos", 200, { token: b.token, cuerpo: { id_habitacion: h.id } })).id, favorito.id);
  assert.equal((await verificar("GET", "/usuarios/" + b.id + "/favoritos", 200, { token: b.token })).items[0].habitacion.id, h.id);

  const conversacion = await verificar("POST", "/conversaciones", 201, { token: b.token, cuerpo: { id_habitacion: h.id } });
  assert.equal((await verificar("POST", "/conversaciones", 200, { token: b.token, cuerpo: { id_habitacion: h.id } })).id, conversacion.id);
  const mensajes = "/conversaciones/" + conversacion.id + "/mensajes";
  await verificar("POST", mensajes, 201, { token: b.token, cuerpo: { contenido: "¿Está disponible?" } });
  await verificar("GET", mensajes, 403, { token: c.token });
  assert.equal((await verificar("GET", mensajes, 200, { token: a.token })).items.length, 1);

  const visita = await verificar("POST", "/visitas", 201, {
    token: b.token, cuerpo: { id_habitacion: h.id, fecha_visita: "2030-11-20", hora_visita: "10:00" }
  });
  const estado = "/visitas/" + visita.id + "/estado";
  await verificar("PATCH", estado, 403, { token: b.token, cuerpo: { estado: "confirmada" } });
  await verificar("PATCH", estado, 200, { token: a.token, cuerpo: { estado: "confirmada" } });
  await verificar("POST", "/resenas", 201, { token: b.token, cuerpo: { id_habitacion: h.id, calificacion: 5 } });
  await verificar("PATCH", ruta + "/estado", 200, { token: a.token, cuerpo: { estado: "pausada" } });
  assert.ok(!(await verificar("GET", "/habitaciones", 200)).items.some(item => item.id === h.id));
  await verificar("DELETE", ruta, 403, { token: c.token });
  await verificar("DELETE", ruta, 200, { token: a.token });
  await verificar("GET", ruta, 404);
});
