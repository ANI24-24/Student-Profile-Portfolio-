import { useSyncExternalStore } from "react";
import { api } from "./client";
import { SERVICE_LIST } from "./services";

// ------------------------------------------------------------------
// Polls GET /api/health on every microservice every 10 seconds.
// One shared poller for the whole app; components subscribe to it.
// ------------------------------------------------------------------

const POLL_MS = 10000;

let state = Object.fromEntries(
  SERVICE_LIST.map((s) => [s.id, { status: "checking", ms: null, info: null, checkedAt: null }])
);
const listeners = new Set();
let timer = null;

function emit() {
  listeners.forEach((fn) => fn());
}

async function checkOne(service) {
  const started = performance.now();
  try {
    const info = await api(service.id, "/api/health", { apiKey: null, background: true });
    state = {
      ...state,
      [service.id]: {
        status: info.status === "UP" ? "online" : "degraded",
        ms: Math.round(performance.now() - started),
        info,
        checkedAt: new Date(),
      },
    };
  } catch {
    state = {
      ...state,
      [service.id]: { status: "offline", ms: null, info: null, checkedAt: new Date() },
    };
  }
  emit();
}

export function checkAll() {
  return Promise.all(SERVICE_LIST.map(checkOne));
}

function start() {
  if (timer) return;
  checkAll();
  timer = setInterval(checkAll, POLL_MS);
}

function subscribe(fn) {
  listeners.add(fn);
  start();
  return () => {
    listeners.delete(fn);
    if (listeners.size === 0 && timer) {
      clearInterval(timer);
      timer = null;
    }
  };
}

export function useHealth() {
  return useSyncExternalStore(subscribe, () => state);
}
