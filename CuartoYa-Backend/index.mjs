import { DynamoDBClient } from "@aws-sdk/client-dynamodb";
import {
  DynamoDBDocumentClient, ScanCommand, GetCommand, PutCommand, UpdateCommand, DeleteCommand,
  TransactWriteCommand
} from "@aws-sdk/lib-dynamodb";
import { S3Client, GetObjectCommand, PutObjectCommand } from "@aws-sdk/client-s3";
import { getSignedUrl } from "@aws-sdk/s3-request-presigner";
import { createHash, createHmac, randomUUID, randomBytes, scryptSync, timingSafeEqual } from "node:crypto";
import { readFileSync } from "node:fs";

const db = DynamoDBDocumentClient.from(new DynamoDBClient({ endpoint: process.env.DYNAMODB_ENDPOINT }), {
  marshallOptions: { removeUndefinedValues: true }
});
const s3 = new S3Client({});

const T = {
  usuario: process.env.TABLA_USUARIO || "USUARIO",
  habitacion: process.env.TABLA_HABITACION || "HABITACION",
  imagen: process.env.TABLA_IMAGEN_HABITACION || "IMAGEN_HABITACION",
  caracteristica: process.env.TABLA_CARACTERISTICA || "CARACTERISTICA",
  habitacionCaracteristica: process.env.TABLA_HABITACION_CARACTERISTICA || "HABITACION_CARACTERISTICA",
  favorito: process.env.TABLA_FAVORITO || "FAVORITO",
  conversacion: process.env.TABLA_CONVERSACION || "CONVERSACION",
  mensaje: process.env.TABLA_MENSAJE || "MENSAJE",
  visita: process.env.TABLA_VISITA || "VISITA",
  resena: process.env.TABLA_RESENA || "RESENA"
};
const BUCKET = process.env.BUCKET_IMAGENES || "";
const SECRETO = process.env.SESSION_SECRET || "";
const DIA = 24 * 60 * 60;
const fronteras = JSON.parse(readFileSync(new URL("./peru.geojson", import.meta.url), "utf8"));
const poligonosPeru = fronteras.type === "Polygon" ? [fronteras.coordinates] : fronteras.coordinates;

class ErrorApi extends Error {
  constructor(codigo, mensaje) {
    super(mensaje);
    this.codigo = codigo;
  }
}

const ahora = () => new Date().toISOString();
const nuevoId = () => randomUUID();

const respuesta = (codigo, data) => ({
  statusCode: codigo,
  headers: {
    "Content-Type": "application/json",
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Headers": "Content-Type,Authorization",
    "Access-Control-Allow-Methods": "GET,POST,PUT,PATCH,DELETE,OPTIONS"
  },
  body: JSON.stringify({ success: true, data, timestamp: ahora() })
});

const fallo = (codigo, mensaje) => ({
  statusCode: codigo,
  headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" },
  body: JSON.stringify({ success: false, data: null, mensaje, timestamp: ahora() })
});

const lista = (items) => ({ items, nextKey: null });

async function todos(tabla, filtro) {
  const items = [];
  let clave;
  do {
    const r = await db.send(new ScanCommand({ TableName: tabla, ExclusiveStartKey: clave, ConsistentRead: true }));
    items.push(...(r.Items || []));
    clave = r.LastEvaluatedKey;
  } while (clave);
  return filtro ? items.filter(filtro) : items;
}

async function obtener(tabla, id) {
  const r = await db.send(new GetCommand({ TableName: tabla, Key: { id }, ConsistentRead: true }));
  return r.Item;
}

async function obtenerO404(tabla, id, nombre) {
  const item = await obtener(tabla, id);
  if (!item) throw new ErrorApi(404, `${nombre} no encontrado`);
  return item;
}

const guardar = (tabla, item) => db.send(new PutCommand({ TableName: tabla, Item: item }));
const borrar = (tabla, id) => db.send(new DeleteCommand({ TableName: tabla, Key: { id } }));

async function guardarSiFalta(tabla, item) {
  try {
    await db.send(new PutCommand({ TableName: tabla, Item: item, ConditionExpression: "attribute_not_exists(id)" }));
    return true;
  } catch (error) {
    if (error.name !== "ConditionalCheckFailedException") throw error;
    return false;
  }
}

async function cambiarCampo(tabla, id, campo, valor) {
  const r = await db.send(new UpdateCommand({
    TableName: tabla,
    Key: { id },
    UpdateExpression: "SET #c = :v",
    ConditionExpression: "attribute_exists(id)",
    ExpressionAttributeNames: { "#c": campo },
    ExpressionAttributeValues: { ":v": valor },
    ReturnValues: "ALL_NEW"
  }));
  return r.Attributes;
}

function requerir(cuerpo, campos) {
  const faltan = campos.filter((c) => cuerpo[c] === undefined || cuerpo[c] === null || String(cuerpo[c]).trim() === "");
  if (faltan.length) throw new ErrorApi(400, `Faltan campos: ${faltan.join(", ")}`);
}

function elegir(cuerpo, campos) {
  const r = {};
  for (const c of campos) if (cuerpo[c] !== undefined) r[c] = cuerpo[c];
  return r;
}

function cifrar(password) {
  const sal = randomBytes(16).toString("hex");
  const hash = scryptSync(password, sal, 64).toString("hex");
  return `scrypt$${sal}$${hash}`;
}

function verificar(password, guardado) {
  const [tipo, sal, hash] = String(guardado || "").split("$");
  if (tipo !== "scrypt" || !sal || !hash) return false;
  const calculado = scryptSync(password, sal, 64);
  const esperado = Buffer.from(hash, "hex");
  return esperado.length === calculado.length && timingSafeEqual(calculado, esperado);
}

function firma(datos) {
  if (!/^[a-f0-9]{64}$/i.test(SECRETO)) throw new ErrorApi(503, "Falta configurar SESSION_SECRET");
  return createHmac("sha256", Buffer.from(SECRETO, "hex")).update(datos).digest();
}

function conSesion(usuario) {
  const vence = Math.floor(Date.now() / 1000) + DIA;
  const datos = Buffer.from(JSON.stringify([usuario.id, vence])).toString("base64url");
  return {
    ...usuarioPrivado(usuario),
    token: datos + "." + firma(datos).toString("base64url"),
    expira_en: vence
  };
}

async function autorizar(cabeceras) {
  const authorization = Object.entries(cabeceras).find(([k]) => k.toLowerCase() === "authorization")?.[1];
  const match = /^Bearer ([A-Za-z0-9_-]{1,256})\.([A-Za-z0-9_-]{43})$/i.exec(authorization || "");
  const error = new ErrorApi(401, "Inicia sesión nuevamente");
  if (!match) throw error;
  const [, datos, prueba] = match;
  const esperado = firma(datos);
  const recibido = Buffer.from(prueba, "base64url");
  if (recibido.length !== esperado.length || !timingSafeEqual(esperado, recibido)) throw error;
  let payload;
  try {
    payload = JSON.parse(Buffer.from(datos, "base64url").toString("utf8"));
  } catch {
    throw error;
  }
  if (!Array.isArray(payload) || typeof payload[0] !== "string" ||
      !Number.isSafeInteger(payload[1]) || payload[1] <= Math.floor(Date.now() / 1000)) throw error;
  const usuario = await obtener(T.usuario, payload[0]);
  if (!usuario?.correo || usuario.estado !== "activo") throw error;
  return usuario;
}

function titular(actual, esperado) {
  if (actual !== esperado) throw new ErrorApi(403, "No tienes permiso para esta operación");
}

function conUsuario(b, actor) {
  if (b.id_usuario !== undefined) titular(actor, b.id_usuario);
  return { ...b, id_usuario: actor };
}

const usuarioPrivado = ({ password, ...resto }) => resto;
const usuarioPublico = (u) => elegir(u, [
  "id", "nombre", "apellidos", "tipo_usuario", "biografia", "foto_perfil", "verificado"
]);

const CAMPOS_USUARIO = ["nombre", "apellidos", "telefono", "carrera", "biografia", "foto_perfil"];
const CAMPOS_HABITACION = ["titulo", "descripcion", "precio", "ubicacion", "estado"];
const ROLES = new Set(["estudiante", "arrendador"]);
const ESTADOS_HABITACION = new Set(["disponible", "pausada", "ocupada"]);
const idCorreo = (correo) => "correo#" + createHash("sha256").update(correo).digest("hex");
const idRelacion = (tipo, a, b) => tipo + "-" + createHash("sha256").update(JSON.stringify([a, b])).digest("hex");

async function usuarioPorCorreo(correo) {
  const indice = await obtener(T.usuario, idCorreo(correo));
  if (indice) return obtener(T.usuario, indice.id_usuario);
  // Las cuentas anteriores al índice de correo se encuentran por su campo original.
  const [usuario] = await todos(T.usuario, (u) => u.correo === correo);
  return usuario;
}

async function registrar(b) {
  requerir(b, ["nombre", "apellidos", "correo", "password"]);
  const correo = String(b.correo).trim().toLowerCase();
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo)) throw new ErrorApi(400, "Correo no válido");
  if (typeof b.password !== "string" || b.password.length < 8 || b.password.length > 128) {
    throw new ErrorApi(400, "La contraseña debe tener entre 8 y 128 caracteres");
  }
  if (b.tipo_usuario !== undefined && !ROLES.has(b.tipo_usuario)) throw new ErrorApi(400, "Tipo de usuario no válido");
  if (await usuarioPorCorreo(correo)) throw new ErrorApi(409, "Ya existe una cuenta con ese correo");
  const usuario = {
    id: nuevoId(),
    nombre: String(b.nombre).trim(),
    apellidos: String(b.apellidos).trim(),
    correo,
    password: cifrar(String(b.password)),
    telefono: b.telefono || "",
    tipo_usuario: b.tipo_usuario || "estudiante",
    carrera: b.carrera || "",
    biografia: b.biografia || "",
    foto_perfil: b.foto_perfil || "",
    verificado: false,
    estado: "activo",
    fecha_registro: ahora()
  };
  const sesion = conSesion(usuario);
  try {
    await db.send(new TransactWriteCommand({
      TransactItems: [
        { Put: { TableName: T.usuario, Item: { id: idCorreo(correo), id_usuario: usuario.id }, ConditionExpression: "attribute_not_exists(id)" } },
        { Put: { TableName: T.usuario, Item: usuario, ConditionExpression: "attribute_not_exists(id)" } }
      ]
    }));
  } catch (error) {
    if (error.name === "TransactionCanceledException" && await obtener(T.usuario, idCorreo(correo))) {
      throw new ErrorApi(409, "Ya existe una cuenta con ese correo");
    }
    throw error;
  }
  return respuesta(201, sesion);
}

async function login(b) {
  requerir(b, ["correo", "password"]);
  const correo = String(b.correo).trim().toLowerCase();
  const usuario = await usuarioPorCorreo(correo);
  if (typeof b.password !== "string" || b.password.length > 128 || !usuario || !verificar(b.password, usuario.password)) {
    throw new ErrorApi(401, "Correo o contraseña incorrectos");
  }
  if (usuario.estado && usuario.estado !== "activo") throw new ErrorApi(403, "La cuenta no está activa");
  return respuesta(200, conSesion(usuario));
}

function dentroAnillo(longitud, latitud, anillo) {
  let dentro = false;
  for (let i = 0, j = anillo.length - 1; i < anillo.length; j = i++) {
    const [x1, y1] = anillo[i];
    const [x2, y2] = anillo[j];
    if ((y1 > latitud) !== (y2 > latitud) &&
        longitud < ((x2 - x1) * (latitud - y1)) / (y2 - y1) + x1) dentro = !dentro;
  }
  return dentro;
}

function ubicacionPeru(ubicacion) {
  if (typeof ubicacion !== "string") return false;
  const [direccion, punto, extra] = ubicacion.split("|");
  const [lat, lon, resto] = (punto || "").split(",");
  if (!direccion.trim() || !lat?.trim() || !lon?.trim() || resto !== undefined || extra !== undefined) return false;
  const latitud = Number(lat);
  const longitud = Number(lon);
  if (!Number.isFinite(latitud) || !Number.isFinite(longitud)) return false;
  return poligonosPeru.some(([contorno, ...huecos]) =>
    dentroAnillo(longitud, latitud, contorno) &&
    !huecos.some((hueco) => dentroAnillo(longitud, latitud, hueco))
  );
}

function validarHabitacion(h) {
  if (typeof h.titulo !== "string" || h.titulo.trim().length < 4 || h.titulo.length > 120 ||
      typeof h.descripcion !== "string" || h.descripcion.trim().length < 10 || h.descripcion.length > 2000) {
    throw new ErrorApi(400, "El título debe tener entre 4 y 120 caracteres y la descripción entre 10 y 2000");
  }
  if (!Number.isFinite(Number(h.precio)) || Number(h.precio) <= 0) {
    throw new ErrorApi(400, "El precio debe ser mayor a 0");
  }
  if (!ESTADOS_HABITACION.has(h.estado)) throw new ErrorApi(400, "Estado de habitación no válido");
  if (!ubicacionPeru(h.ubicacion)) throw new ErrorApi(400, "Marca una ubicación dentro de Perú");
}

async function completarHabitaciones(habitaciones) {
  if (!habitaciones.length) return [];
  const [imagenes, relaciones, caracteristicas, resenas] = await Promise.all([
    todos(T.imagen), todos(T.habitacionCaracteristica), todos(T.caracteristica), todos(T.resena)
  ]);
  const porId = new Map(caracteristicas.map((c) => [c.id, c]));
  return habitaciones.map((h) => {
    const propias = resenas.filter((r) => r.id_habitacion === h.id);
    const promedio = propias.length
      ? Math.round((propias.reduce((s, r) => s + Number(r.calificacion || 0), 0) / propias.length) * 10) / 10
      : null;
    return {
      ...h,
      imagenes: imagenes.filter((i) => i.id_habitacion === h.id),
      caracteristicas: relaciones
        .filter((r) => r.id_habitacion === h.id)
        .map((r) => porId.get(r.id_caracteristica))
        .filter(Boolean),
      calificacion_promedio: promedio,
      total_resenas: propias.length
    };
  });
}

function listaDeCadenas(valor, max, campo) {
  if (!Array.isArray(valor) || valor.length > max ||
      !valor.every((item) => typeof item === "string" && item.length <= 2000 && item.trim())) {
    throw new ErrorApi(400, 'Lista no válida: ' + campo);
  }
  return [...new Set(valor)];
}

function urlHttps(valor) {
  let url;
  try { url = new URL(valor); } catch { throw new ErrorApi(400, "URL de imagen no válida"); }
  if (url.protocol !== "https:" || url.username || url.password) throw new ErrorApi(400, "La imagen debe usar HTTPS");
  return url.href;
}

async function cambiosRelacion(tabla, idHabitacion, campo, valores, actualizando) {
  const actuales = actualizando ? await todos(tabla, (item) => item.id_habitacion === idHabitacion) : [];
  return [
    ...actuales.map(({ id }) => ({ Delete: { TableName: tabla, Key: { id } } })),
    ...valores.map((valor) => ({
      Put: { TableName: tabla, Item: { id: nuevoId(), id_habitacion: idHabitacion, [campo]: valor } }
    }))
  ];
}

function condicionVersion(actual) {
  if (!actual) return { ConditionExpression: "attribute_not_exists(id)" };
  if (actual.version === undefined) return { ConditionExpression: "attribute_exists(id) AND attribute_not_exists(#v)", ExpressionAttributeNames: { "#v": "version" } };
  return {
    ConditionExpression: "#v = :v",
    ExpressionAttributeNames: { "#v": "version" },
    ExpressionAttributeValues: { ":v": actual.version }
  };
}

async function transaccionHabitacion(items) {
  try {
    await db.send(new TransactWriteCommand({ TransactItems: items }));
  } catch (error) {
    if (error.name === "TransactionCanceledException" &&
        error.CancellationReasons?.some(({ Code }) => Code === "ConditionalCheckFailed" || Code === "TransactionConflict")) {
      throw new ErrorApi(409, "La publicación cambió. Actualiza la pantalla e inténtalo de nuevo");
    }
    throw error;
  }
}

async function guardarHabitacion(habitacion, b, actual) {
  const imagenes = b.imagenes === undefined ? [] : await cambiosRelacion(
    T.imagen, habitacion.id, "url_imagen", listaDeCadenas(b.imagenes, 6, "imagenes").map(urlHttps), Boolean(actual)
  );
  let caracteristicas = [];
  if (b.caracteristicas !== undefined) {
    const ids = listaDeCadenas(b.caracteristicas, 30, "caracteristicas");
    for (const id of ids) await obtenerO404(T.caracteristica, id, "Característica");
    caracteristicas = await cambiosRelacion(T.habitacionCaracteristica, habitacion.id, "id_caracteristica", ids, Boolean(actual));
  }
  await transaccionHabitacion([
    { Put: { TableName: T.habitacion, Item: habitacion, ...condicionVersion(actual) } },
    ...imagenes,
    ...caracteristicas
  ]);
}

async function listarHabitaciones(q) {
  const texto = (q.q || "").toLowerCase();
  const min = q.precio_min !== undefined ? Number(q.precio_min) : null;
  const max = q.precio_max !== undefined ? Number(q.precio_max) : null;
  const habitaciones = await todos(T.habitacion, (h) =>
    (q.id_usuario ? h.id_usuario === q.id_usuario : h.estado === "disponible" && ubicacionPeru(h.ubicacion)) &&
    (!q.estado || h.estado === q.estado) &&
    (min === null || Number(h.precio) >= min) &&
    (max === null || Number(h.precio) <= max) &&
    (!texto || `${h.titulo} ${h.descripcion} ${h.ubicacion}`.toLowerCase().includes(texto)));
  habitaciones.sort((a, b) => String(b.fecha_publicacion).localeCompare(String(a.fecha_publicacion)));
  let items = await completarHabitaciones(habitaciones);
  if (q.id_caracteristica) {
    const pedidas = String(q.id_caracteristica).split(",");
    items = items.filter((h) => pedidas.every((p) => h.caracteristicas.some((c) => c.id === p)));
  }
  return respuesta(200, lista(items));
}

async function crearHabitacion(b) {
  requerir(b, ["id_usuario", "titulo", "descripcion", "precio", "ubicacion"]);
  const habitacion = {
    id: nuevoId(),
    id_usuario: b.id_usuario,
    titulo: String(b.titulo).trim(),
    descripcion: String(b.descripcion).trim(),
    precio: Number(b.precio),
    ubicacion: String(b.ubicacion).trim(),
    estado: b.estado || "disponible",
    fecha_publicacion: ahora(),
    version: 1
  };
  validarHabitacion(habitacion);
  await guardarHabitacion(habitacion, b);
  const [completa] = await completarHabitaciones([habitacion]);
  return respuesta(201, completa);
}

async function actualizarHabitacion(actual, b) {
  const cambios = elegir(b, CAMPOS_HABITACION);
  const habitacion = { ...actual, ...cambios, version: (actual.version || 0) + 1 };
  requerir(habitacion, ["titulo", "descripcion", "ubicacion"]);
  validarHabitacion(habitacion);
  habitacion.precio = Number(habitacion.precio);
  await guardarHabitacion(habitacion, b, actual);
  const [completa] = await completarHabitaciones([habitacion]);
  return respuesta(200, completa);
}

async function eliminarHabitacion(actual) {
  const { id } = actual;
  const [imagenes, relaciones] = await Promise.all([
    todos(T.imagen, (i) => i.id_habitacion === id),
    todos(T.habitacionCaracteristica, (r) => r.id_habitacion === id)
  ]);
  await transaccionHabitacion([
    { Delete: { TableName: T.habitacion, Key: { id }, ...condicionVersion(actual) } },
    ...imagenes.map((i) => ({ Delete: { TableName: T.imagen, Key: { id: i.id } } })),
    ...relaciones.map((r) => ({ Delete: { TableName: T.habitacionCaracteristica, Key: { id: r.id } } }))
  ]);
  return respuesta(200, { id });
}

async function subirImagen(b, baseUrl) {
  if (!BUCKET) throw new ErrorApi(501, "Falta configurar BUCKET_IMAGENES en la Lambda");
  if (!baseUrl) throw new ErrorApi(503, "La API no proporcionó su dirección");
  requerir(b, ["imagenBase64"]);
  const datos = Buffer.from(String(b.imagenBase64), "base64");
  if (datos[0] !== 0xff || datos[1] !== 0xd8 || datos[2] !== 0xff) throw new ErrorApi(400, "La imagen debe ser JPEG");
  if (datos.length > 3 * 1024 * 1024) throw new ErrorApi(413, "La imagen supera los 3 MB");
  const id = nuevoId() + ".jpg";
  const clave = "habitaciones/" + id;
  await s3.send(new PutObjectCommand({ Bucket: BUCKET, Key: clave, Body: datos, ContentType: "image/jpeg" }));
  return respuesta(201, { url_imagen: baseUrl + "/imagenes/" + id });
}

async function obtenerImagen(id) {
  if (!BUCKET || !/^[a-f0-9-]{36}\.jpg$/i.test(id)) throw new ErrorApi(404, "Imagen no encontrada");
  const url = await getSignedUrl(s3, new GetObjectCommand({
    Bucket: BUCKET,
    Key: "habitaciones/" + id
  }), { expiresIn: 300 });
  return { statusCode: 302, headers: { Location: url, "Cache-Control": "no-store" }, body: "" };
}

async function conversacionesDe(idUsuario) {
  const [conversaciones, habitaciones, mensajes] = await Promise.all([
    todos(T.conversacion), todos(T.habitacion), todos(T.mensaje)
  ]);
  const duenoDe = new Map(habitaciones.map((h) => [h.id, h]));
  return conversaciones
    .filter((c) => c.id_usuario === idUsuario || (c.id_propietario || duenoDe.get(c.id_habitacion)?.id_usuario) === idUsuario)
    .map((c) => {
      const propios = mensajes
        .filter((m) => m.id_conversacion === c.id)
        .sort((a, b) => String(a.fecha_envio).localeCompare(String(b.fecha_envio)));
      const habitacion = duenoDe.get(c.id_habitacion);
      return {
        ...c,
        titulo_habitacion: habitacion?.titulo || c.titulo_habitacion || "",
        id_propietario: habitacion?.id_usuario || c.id_propietario || "",
        ultimo_mensaje: propios.at(-1) || null,
        no_leidos: propios.filter((m) => m.id_usuario !== idUsuario && m.estado !== "leido").length
      };
    })
    .sort((a, b) => String(b.ultimo_mensaje?.fecha_envio || b.fecha_creacion)
      .localeCompare(String(a.ultimo_mensaje?.fecha_envio || a.fecha_creacion)));
}

async function abrirConversacion(b) {
  requerir(b, ["id_usuario", "id_habitacion"]);
  const habitacion = await obtenerO404(T.habitacion, b.id_habitacion, "Habitación");
  if (habitacion.id_usuario === b.id_usuario) throw new ErrorApi(400, "No puedes escribirte en tu propia publicación");
  const [existente] = await todos(T.conversacion, (c) =>
    c.id_usuario === b.id_usuario && c.id_habitacion === b.id_habitacion);
  if (existente) return respuesta(200, existente);
  if (!habitacionPublicada(habitacion)) throw new ErrorApi(409, "La habitación no está disponible");
  const conversacion = {
    id: idRelacion("conversacion", b.id_usuario, b.id_habitacion),
    id_usuario: b.id_usuario, id_habitacion: b.id_habitacion, id_propietario: habitacion.id_usuario,
    titulo_habitacion: habitacion.titulo, fecha_creacion: ahora()
  };
  const nueva = await guardarSiFalta(T.conversacion, conversacion);
  return respuesta(nueva ? 201 : 200, nueva ? conversacion : await obtenerO404(T.conversacion, conversacion.id, "Conversación"));
}

async function enviarMensaje(idConversacion, b) {
  requerir(b, ["id_usuario", "contenido"]);
  const contenido = String(b.contenido).trim();
  if (contenido.length > 2000) throw new ErrorApi(400, "El mensaje supera los 2000 caracteres");
  const mensaje = {
    id: nuevoId(), id_conversacion: idConversacion, id_usuario: b.id_usuario,
    contenido, fecha_envio: ahora(), estado: "enviado"
  };
  await guardar(T.mensaje, mensaje);
  return respuesta(201, mensaje);
}

async function marcarLeidos(idConversacion, b) {
  requerir(b, ["id_usuario"]);
  const pendientes = await todos(T.mensaje, (m) =>
    m.id_conversacion === idConversacion && m.id_usuario !== b.id_usuario && m.estado !== "leido");
  await Promise.all(pendientes.map((m) => cambiarCampo(T.mensaje, m.id, "estado", "leido")));
  return respuesta(200, { actualizados: pendientes.length });
}

async function agregarFavorito(b) {
  requerir(b, ["id_usuario", "id_habitacion"]);
  const habitacion = await obtenerO404(T.habitacion, b.id_habitacion, "Habitación");
  if (!habitacionPublicada(habitacion)) throw new ErrorApi(409, "La habitación no está disponible");
  const [existente] = await todos(T.favorito, (f) =>
    f.id_usuario === b.id_usuario && f.id_habitacion === b.id_habitacion);
  if (existente) return respuesta(200, existente);
  const favorito = {
    id: idRelacion("favorito", b.id_usuario, b.id_habitacion),
    id_usuario: b.id_usuario, id_habitacion: b.id_habitacion, fecha_agregado: ahora()
  };
  const nuevo = await guardarSiFalta(T.favorito, favorito);
  return respuesta(nuevo ? 201 : 200, nuevo ? favorito : await obtenerO404(T.favorito, favorito.id, "Favorito"));
}

async function quitarFavorito(q) {
  requerir(q, ["id_usuario", "id_habitacion"]);
  const encontrados = await todos(T.favorito, (f) =>
    f.id_usuario === q.id_usuario && f.id_habitacion === q.id_habitacion);
  await Promise.all(encontrados.map((f) => borrar(T.favorito, f.id)));
  return respuesta(200, { eliminados: encontrados.length });
}

async function crearVisita(b) {
  requerir(b, ["id_usuario", "id_habitacion", "fecha_visita", "hora_visita"]);
  if (!/^\d{4}-\d{2}-\d{2}$/.test(b.fecha_visita)) throw new ErrorApi(400, "fecha_visita debe ser AAAA-MM-DD");
  if (!/^\d{2}:\d{2}$/.test(b.hora_visita)) throw new ErrorApi(400, "hora_visita debe ser HH:MM");
  const habitacion = await obtenerO404(T.habitacion, b.id_habitacion, "Habitación");
  if (!habitacionPublicada(habitacion)) throw new ErrorApi(409, "La habitación no está disponible");
  const visita = {
    id: nuevoId(), id_usuario: b.id_usuario, id_habitacion: b.id_habitacion,
    fecha_visita: b.fecha_visita, hora_visita: b.hora_visita, estado: "pendiente"
  };
  await guardar(T.visita, visita);
  return respuesta(201, visita);
}

async function crearResena(b) {
  requerir(b, ["id_usuario", "id_habitacion", "calificacion"]);
  const calificacion = Number(b.calificacion);
  if (!Number.isInteger(calificacion) || calificacion < 1 || calificacion > 5) {
    throw new ErrorApi(400, "La calificación debe ser un número entero de 1 a 5");
  }
  const habitacion = await obtenerO404(T.habitacion, b.id_habitacion, "Habitación");
  if (!habitacionPublicada(habitacion)) throw new ErrorApi(409, "La habitación no está disponible");
  const resena = {
    id: nuevoId(), id_usuario: b.id_usuario, id_habitacion: b.id_habitacion,
    calificacion, comentario: String(b.comentario || "").trim(), fecha: ahora()
  };
  await guardar(T.resena, resena);
  return respuesta(201, resena);
}

const CARACTERISTICAS_BASE = [
  ["car-wifi", "Internet / Wifi alta velocidad"],
  ["car-agua", "Agua y gas incluidos"],
  ["car-luz", "Luz eléctrica incluida"],
  ["car-amueblado", "Totalmente amueblado"],
  ["car-bano", "Baño privado en la habitación"],
  ["car-lavado", "Lavadora y secadora"],
  ["car-estacionamiento", "Estacionamiento / Bici"],
  ["car-tranquilo", "Ambiente de estudio tranquilo"],
  ["car-mascotas", "Acepta mascotas"],
  ["car-visitas", "Visitas diurnas permitidas"]
];

async function cargarDemo() {
  const fecha = ahora();
  const usuarios = [
    ["demo-lima-norte", "Casa", "Estudiantil Norte"],
    ["demo-lima-centro", "Casa", "Estudiantil Centro"]
  ].map(([id, nombre, apellidos]) => ({
    id, nombre, apellidos, tipo_usuario: "arrendador",
    biografia: "Perfil ficticio para la demostración.", foto_perfil: "",
    verificado: false, estado: "activo", fecha_registro: fecha
  }));
  const habitaciones = [
    ["demo-hab-san-miguel", "demo-lima-centro", "Habitación individual en San Miguel", "Habitación privada con escritorio y cocina compartida.", 680, "San Miguel, Lima (referencial)|-12.078000,-77.089000", ["car-wifi", "car-agua", "car-amueblado"]],
    ["demo-hab-pueblo-libre", "demo-lima-centro", "Cuarto amueblado en Pueblo Libre", "Espacio para una persona con baño privado y acceso a lavandería.", 820, "Pueblo Libre, Lima (referencial)|-12.075000,-77.064000", ["car-wifi", "car-bano", "car-lavado"]],
    ["demo-hab-los-olivos", "demo-lima-norte", "Habitación para estudiantes en Los Olivos", "Cuarto luminoso con espacio de estudio y servicios incluidos.", 550, "Los Olivos, Lima (referencial)|-11.970000,-77.072000", ["car-wifi", "car-agua", "car-luz", "car-tranquilo"]],
    ["demo-hab-cercado", "demo-lima-centro", "Habitación cerca de Ciudad Universitaria", "Habitación individual con escritorio y acceso a cocina compartida.", 730, "Cercado de Lima (referencial)|-12.054000,-77.085000", ["car-wifi", "car-amueblado", "car-tranquilo"]]
  ];
  await Promise.all([
    ...usuarios.map((u) => guardarSiFalta(T.usuario, u)),
    ...CARACTERISTICAS_BASE.map(([id, nombre]) => guardarSiFalta(T.caracteristica, { id, nombre }))
  ]);
  for (const [id, dueno, titulo, descripcion, precio, ubicacion, caracteristicas] of habitaciones) {
    if (await obtener(T.habitacion, id)) continue;
    const h = { id, id_usuario: dueno, titulo, descripcion, precio, ubicacion, estado: "disponible", fecha_publicacion: fecha, version: 1 };
    validarHabitacion(h);
    try {
      await guardarHabitacion(h, { caracteristicas });
    } catch (error) {
      if (!(error instanceof ErrorApi && error.codigo === 409 && await obtener(T.habitacion, id))) throw error;
    }
  }
  return respuesta(200, { mensaje: "Catálogo ficticio de Lima disponible" });
}

async function habitacionPropia(id, actor) {
  const habitacion = await obtenerO404(T.habitacion, id, "Habitación");
  titular(actor, habitacion.id_usuario);
  return habitacion;
}

function habitacionPublicada(habitacion) {
  return habitacion.estado === "disponible" && ubicacionPeru(habitacion.ubicacion);
}

async function habitacionVisible(id, actor) {
  const habitacion = await obtenerO404(T.habitacion, id, "Habitación");
  if (!habitacionPublicada(habitacion)) titular(await actor(), habitacion.id_usuario);
  return habitacion;
}

async function permitirConversacion(id, actor) {
  const c = await obtenerO404(T.conversacion, id, "Conversación");
  const propietario = c.id_propietario || (await obtener(T.habitacion, c.id_habitacion))?.id_usuario;
  if (c.id_usuario !== actor && propietario !== actor) throw new ErrorApi(403, "No perteneces a esta conversación");
}

async function cambiarImagen(idHabitacion, actor, cambio) {
  const h = await habitacionPropia(idHabitacion, actor);
  if (cambio.Put) {
    const imagenes = await todos(T.imagen, (i) => i.id_habitacion === idHabitacion);
    if (imagenes.length >= 6) throw new ErrorApi(400, "La publicación admite hasta seis fotos");
  }
  await transaccionHabitacion([
    {
      Put: {
        TableName: T.habitacion,
        Item: { ...h, version: (h.version || 0) + 1 },
        ...condicionVersion(h)
      }
    },
    cambio
  ]);
}

function leerEvento(evento) {
  const metodo = (evento.httpMethod || evento.requestContext?.http?.method || "GET").toUpperCase();
  let ruta = evento.rawPath || evento.path || "/";
  const etapa = evento.requestContext?.stage;
  if (etapa && etapa !== "$default" && ruta.startsWith("/" + etapa + "/")) ruta = ruta.slice(etapa.length + 1);
  const dominio = evento.requestContext?.domainName;
  const baseUrl = typeof dominio === "string" && /^[a-z0-9.-]+$/i.test(dominio)
    ? "https://" + dominio + (etapa && etapa !== "$default" ? "/" + encodeURIComponent(etapa) : "")
    : null;
  try {
    const partes = ruta.split("/").filter(Boolean).map(decodeURIComponent);
    const texto = evento.isBase64Encoded ? Buffer.from(evento.body || "", "base64").toString("utf8") : evento.body;
    const b = texto ? JSON.parse(texto) : {};
    if (b === null || typeof b !== "object" || Array.isArray(b)) throw new Error();
    return { metodo, partes, q: evento.queryStringParameters || {}, b, cabeceras: evento.headers || {}, baseUrl };
  } catch {
    throw new ErrorApi(400, "Verifica la ruta y el cuerpo JSON de la petición");
  }
}

async function enrutar({ metodo, partes, q, b, cabeceras, baseUrl }) {
  const [recurso, id, sub] = partes;
  if (partes.length > 3) throw new ErrorApi(404, "Ruta no encontrada");
  const ruta = metodo + " /" + [recurso, id ? ":id" : null, sub].filter(Boolean).join("/");
  let sesion;
  const usuarioActual = () => sesion ??= autorizar(cabeceras);
  const actor = async () => (await usuarioActual()).id;
  const arrendador = async () => {
    const usuario = await usuarioActual();
    if (usuario.tipo_usuario !== "arrendador") {
      throw new ErrorApi(403, "Solo los arrendadores pueden gestionar publicaciones");
    }
    return usuario.id;
  };

  switch (ruta) {
    case "GET /":
    case "GET /health":
      return respuesta(200, { servicio: "CuartoYa", estado: "ok" });
    case "POST /usuarios/:id":
      if (id === "registro") return registrar(b);
      if (id === "login") return login(b);
      break;
    case "GET /usuarios/:id": {
      const propio = await actor() === id;
      const usuario = await obtenerO404(T.usuario, id, "Usuario");
      if (!usuario.nombre) throw new ErrorApi(404, "Usuario no encontrado");
      return respuesta(200, propio ? usuarioPrivado(usuario) : usuarioPublico(usuario));
    }
    case "PUT /usuarios/:id": {
      const actual = await usuarioActual();
      titular(actual.id, id);
      if (b.tipo_usuario !== undefined && b.tipo_usuario !== (actual.tipo_usuario ?? "estudiante")) {
        throw new ErrorApi(403, "El tipo de cuenta se elige al registrarse");
      }
      const usuario = { ...actual, ...elegir(b, CAMPOS_USUARIO) };
      requerir(usuario, ["nombre", "apellidos"]);
      if (usuario.foto_perfil) usuario.foto_perfil = urlHttps(usuario.foto_perfil);
      await guardar(T.usuario, usuario);
      return respuesta(200, usuarioPrivado(usuario));
    }
    case "GET /usuarios/:id/favoritos": {
      titular(await actor(), id);
      const favoritos = await todos(T.favorito, (f) => f.id_usuario === id);
      const ids = new Set(favoritos.map((f) => f.id_habitacion));
      const habitaciones = await completarHabitaciones(await todos(T.habitacion, (h) => ids.has(h.id) && habitacionPublicada(h)));
      const visibles = new Map(habitaciones.map((h) => [h.id, h]));
      return respuesta(200, lista(favoritos.filter((f) => visibles.has(f.id_habitacion)).map((f) => ({
        ...f, habitacion: visibles.get(f.id_habitacion)
      }))));
    }
    case "GET /usuarios/:id/conversaciones":
      titular(await actor(), id);
      return respuesta(200, lista(await conversacionesDe(id)));
    case "GET /usuarios/:id/visitas": {
      titular(await actor(), id);
      const habitaciones = await todos(T.habitacion, (h) => h.id_usuario === id);
      const propias = new Set(habitaciones.map((h) => h.id));
      const visitas = await todos(T.visita, (v) => v.id_usuario === id || propias.has(v.id_habitacion));
      visitas.sort((a, c) => (a.fecha_visita + a.hora_visita).localeCompare(c.fecha_visita + c.hora_visita));
      return respuesta(200, lista(visitas));
    }

    case "GET /habitaciones":
      if (q.id_usuario) titular(await actor(), q.id_usuario);
      return listarHabitaciones(q);
    case "POST /habitaciones":
      return crearHabitacion(conUsuario(b, await arrendador()));
    case "GET /habitaciones/:id": {
      const [habitacion] = await completarHabitaciones([await habitacionVisible(id, actor)]);
      return respuesta(200, habitacion);
    }
    case "PUT /habitaciones/:id": {
      const usuario = await arrendador();
      return actualizarHabitacion(await habitacionPropia(id, usuario), conUsuario(b, usuario));
    }
    case "PATCH /habitaciones/:id/estado":
      requerir(b, ["estado"]);
      return actualizarHabitacion(await habitacionPropia(id, await arrendador()), { estado: b.estado });
    case "DELETE /habitaciones/:id":
      return eliminarHabitacion(await habitacionPropia(id, await arrendador()));
    case "GET /habitaciones/:id/imagenes":
      await habitacionVisible(id, actor);
      return respuesta(200, lista(await todos(T.imagen, (i) => i.id_habitacion === id)));
    case "POST /habitaciones/:id/imagenes": {
      const usuario = await arrendador();
      requerir(b, ["url_imagen"]);
      const imagen = { id: nuevoId(), id_habitacion: id, url_imagen: urlHttps(b.url_imagen) };
      await cambiarImagen(id, usuario, { Put: { TableName: T.imagen, Item: imagen } });
      return respuesta(201, imagen);
    }
    case "GET /habitaciones/:id/resenas": {
      await habitacionVisible(id, actor);
      const resenas = await todos(T.resena, (r) => r.id_habitacion === id);
      resenas.sort((a, c) => String(c.fecha).localeCompare(String(a.fecha)));
      return respuesta(200, lista(resenas));
    }

    case "POST /imagenes":
      await actor();
      return subirImagen(b, baseUrl);
    case "GET /imagenes/:id":
      return obtenerImagen(id);
    case "DELETE /imagenes/:id": {
      const usuario = await arrendador();
      const imagen = await obtenerO404(T.imagen, id, "Imagen");
      await cambiarImagen(imagen.id_habitacion, usuario, { Delete: { TableName: T.imagen, Key: { id } } });
      return respuesta(200, { id });
    }

    case "GET /caracteristicas":
      return respuesta(200, lista((await todos(T.caracteristica)).sort((a, c) => a.nombre.localeCompare(c.nombre))));
    case "POST /favoritos":
      return agregarFavorito(conUsuario(b, await actor()));
    case "DELETE /favoritos":
      return quitarFavorito(conUsuario(q, await actor()));
    case "DELETE /favoritos/:id": {
      const usuario = await actor();
      const favorito = await obtenerO404(T.favorito, id, "Favorito");
      titular(usuario, favorito.id_usuario);
      await borrar(T.favorito, id);
      return respuesta(200, { id });
    }

    case "POST /conversaciones":
      return abrirConversacion(conUsuario(b, await actor()));
    case "GET /conversaciones/:id/mensajes": {
      await permitirConversacion(id, await actor());
      const mensajes = await todos(T.mensaje, (m) => m.id_conversacion === id);
      mensajes.sort((a, c) => String(a.fecha_envio).localeCompare(String(c.fecha_envio)));
      return respuesta(200, lista(mensajes));
    }
    case "POST /conversaciones/:id/mensajes": {
      const usuario = await actor();
      await permitirConversacion(id, usuario);
      return enviarMensaje(id, conUsuario(b, usuario));
    }
    case "PATCH /conversaciones/:id/leido": {
      const usuario = await actor();
      await permitirConversacion(id, usuario);
      return marcarLeidos(id, conUsuario(b, usuario));
    }

    case "POST /visitas":
      return crearVisita(conUsuario(b, await actor()));
    case "PATCH /visitas/:id/estado": {
      const usuario = await actor();
      const visita = await obtenerO404(T.visita, id, "Visita");
      const casa = await obtener(T.habitacion, visita.id_habitacion);
      if (b.estado !== "confirmada" && b.estado !== "cancelada") throw new ErrorApi(400, "Estado de visita no válido");
      if (b.estado === "confirmada" || usuario !== visita.id_usuario) titular(usuario, casa?.id_usuario);
      return respuesta(200, await cambiarCampo(T.visita, id, "estado", b.estado));
    }

    case "POST /resenas":
      return crearResena(conUsuario(b, await actor()));
  }
  throw new ErrorApi(404, "Ruta no encontrada");
}

export const handler = async (evento) => {
  try {
    // Solo una invocación directa de Lambda con permisos de AWS puede cargar el catálogo.
    if (evento.accion === "seed" && !evento.requestContext && !evento.httpMethod && !evento.rawPath && !evento.path) {
      return await cargarDemo();
    }
    const peticion = leerEvento(evento);
    if (peticion.metodo === "OPTIONS") return respuesta(200, null);
    return await enrutar(peticion);
  } catch (error) {
    if (error instanceof ErrorApi) return fallo(error.codigo, error.message);
    console.error(error.name, error.message);
    return fallo(500, "Error del servidor");
  }
};
