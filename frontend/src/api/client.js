import { API_KEY, API_KEY_HEADER, SERVICES } from "./services";

// ------------------------------------------------------------------
// Request log: every call to a microservice (except the background health
// checks) is recorded here so the "Requests" panel and the service map can
// show which server answered.
// ------------------------------------------------------------------

const MAX_LOG = 60;
let log = [];
let sequence = 0;
const logListeners = new Set();
const trafficListeners = new Set();

function emitLog() {
  logListeners.forEach((fn) => fn());
}

export function subscribeToLog(fn) {
  logListeners.add(fn);
  return () => logListeners.delete(fn);
}

export function getLog() {
  return log;
}

export function clearLog() {
  log = [];
  emitLog();
}

/** Fires for every request start ("out") and finish ("back"). The map animates these. */
export function subscribeToTraffic(fn) {
  trafficListeners.add(fn);
  return () => trafficListeners.delete(fn);
}

function emitTraffic(event) {
  trafficListeners.forEach((fn) => fn(event));
}

function addEntry(entry) {
  log = [entry, ...log].slice(0, MAX_LOG);
  emitLog();
}

function updateEntry(id, changes) {
  log = log.map((entry) => (entry.id === id ? { ...entry, ...changes } : entry));
  emitLog();
}

export class ApiError extends Error {
  constructor(message, status, body, service) {
    super(message);
    this.status = status;
    this.body = body;
    this.service = service;
  }
}

function parse(text) {
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

/**
 * Calls one microservice.
 *
 *   api("project", "/api/projects?studentId=1")
 *   api("user", "/api/users/login", { method: "POST", body: { email, password } })
 *
 * Sends the API key in the X-API-KEY header unless { apiKey: null } is passed.
 */
export async function api(serviceId, path, options = {}) {
  const { method = "GET", body, apiKey = API_KEY, background = false } = options;
  const service = SERVICES[serviceId];
  const id = ++sequence;
  const started = performance.now();

  if (!background) addEntry({
    id,
    service: serviceId,
    method,
    path,
    url: service.url + path,
    keySent: Boolean(apiKey),
    background,
    status: "pending",
    time: new Date(),
  });
  if (!background) emitTraffic({ id, service: serviceId, phase: "out" });

  const headers = {};
  if (apiKey) headers[API_KEY_HEADER] = apiKey;
  if (body !== undefined) headers["Content-Type"] = "application/json";

  let response;
  try {
    response = await fetch(service.url + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    const ms = Math.round(performance.now() - started);
    if (!background) updateEntry(id, { status: "offline", ms });
    if (!background) emitTraffic({ id, service: serviceId, phase: "back", ok: false });
    throw new ApiError(
      `${service.name} on port ${service.port} isn't answering. Start that service and try again.`,
      0,
      null,
      service
    );
  }

  const ms = Math.round(performance.now() - started);
  const data = parse(await response.text());
  if (!background) updateEntry(id, {
    status: response.status,
    ms,
    servedBy: response.headers.get("X-Served-By"),
    response: data,
  });
  if (!background) emitTraffic({ id, service: serviceId, phase: "back", ok: response.ok });

  if (!response.ok) {
    const message =
      (data && typeof data === "object" && data.message) ||
      `${service.name} answered ${response.status}.`;
    throw new ApiError(message, response.status, data, service);
  }
  return data;
}
