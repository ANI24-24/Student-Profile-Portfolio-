import { useState } from "react";
import { api, ApiError } from "../api/client";
import { checkAll, useHealth } from "../api/health";
import { API_KEY, API_KEY_HEADER, SERVICE_LIST } from "../api/services";
import { useApi } from "../api/useApi";
import Notice from "../components/Notice";

// A protected endpoint on each service, used to show what the API key does.
const PROBES = {
  student: "/api/students",
  project: "/api/projects?studentId=1",
  user: "/api/users",
  message: "/api/messages/stats?studentId=1",
};

function maskKey(key) {
  if (key.length < 12) return "not set";
  return `${key.slice(0, 8)}${"•".repeat(8)}${key.slice(-4)}`;
}

function shorten(data) {
  if (Array.isArray(data) && data.length > 2) {
    return [...data.slice(0, 2), `... ${data.length - 2} more`];
  }
  return data;
}

function uptime(seconds) {
  if (seconds == null) return "";
  if (seconds < 60) return `${seconds} s`;
  if (seconds < 3600) return `${Math.floor(seconds / 60)} min`;
  return `${Math.floor(seconds / 3600)} h ${Math.floor((seconds % 3600) / 60)} min`;
}

function Probe({ service }) {
  const [result, setResult] = useState(null);
  const [busy, setBusy] = useState(false);

  async function send(label, apiKey, method = "GET", path = PROBES[service.id]) {
    setBusy(true);
    try {
      const data = await api(service.id, path, { apiKey, method });
      setResult({ label, method, path, status: 200, data: shorten(data) });
    } catch (e) {
      if (e instanceof ApiError) setResult({ label, method, path, status: e.status, data: e.body ?? e.message });
      else setResult({ label, method, path, status: 0, data: String(e) });
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="probe__row" style={{ "--accent": `var(--line-${service.id})` }}>
      <div className="server-name" style={{ "--c": `var(--line-${service.id})` }}>
        <i aria-hidden="true" />
        <div>
          {service.name}
          <div className="small muted">port {service.port}</div>
        </div>
      </div>
      <div>
        <div className="probe__buttons">
          <button className="btn btn--ghost btn--small" disabled={busy} onClick={() => send("No key", null)}>
            Send without a key
          </button>
          <button className="btn btn--ghost btn--small" disabled={busy} onClick={() => send("Wrong key", "spp_web_guess123")}>
            Send a wrong key
          </button>
          <button className="btn btn--small" disabled={busy} onClick={() => send("Correct key", API_KEY)}>
            Send the right key
          </button>
          {service.id === "project" && (
            <button
              className="btn btn--ghost btn--small"
              disabled={busy}
              onClick={() => send("Web key on an internal-only endpoint", API_KEY, "DELETE", "/api/projects?studentId=999")}
            >
              Try an internal-only endpoint
            </button>
          )}
        </div>
        {result ? (
          <pre className="code" aria-live="polite">
            <span className={`code__status ${result.status >= 200 && result.status < 300 ? "code__status--good" : "code__status--bad"}`}>
              {result.label}: {result.method} {result.path} answered {result.status || "nothing (server offline)"}
            </span>
            {"\n"}
            {typeof result.data === "string" ? result.data : JSON.stringify(result.data, null, 2)}
          </pre>
        ) : (
          <p className="muted small" style={{ paddingTop: 6 }}>
            Calls <code>GET {PROBES[service.id]}</code>. Without the key the interceptor answers 401 before the controller
            runs.
          </p>
        )}
      </div>
    </div>
  );
}

export default function SystemPage() {
  const health = useHealth();
  const [showKey, setShowKey] = useState(false);
  const attempts = useApi("user", "/api/users/login-attempts");
  const online = SERVICE_LIST.filter((s) => health[s.id].status === "online").length;

  return (
    <div className="page">
      <div className="page-head">
        <div className="page-head__row">
          <h1>System</h1>
          <button className="btn btn--ghost btn--small" onClick={checkAll}>
            Check again
          </button>
        </div>
        <p>
          Five servers run this portfolio: the React app and four Spring Boot microservices. Each service has its own port
          and its own database, and {online} of the 4 are answering right now. The status refreshes every 10 seconds.
        </p>
      </div>

      <div className="table-wrap">
        <table className="table">
          <thead>
            <tr>
              <th>Server</th>
              <th>Port</th>
              <th>Owns</th>
              <th>Database</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>
                <div className="server-name" style={{ "--c": "var(--ink)" }}>
                  <i aria-hidden="true" />
                  frontend (React + Vite)
                </div>
              </td>
              <td>5173</td>
              <td className="small">The pages you're looking at</td>
              <td className="small muted">None, it calls the services</td>
              <td>
                <span className="status status--online">Online</span>
              </td>
            </tr>
            {SERVICE_LIST.map((s) => {
              const h = health[s.id];
              const db = h.info?.database;
              return (
                <tr key={s.id}>
                  <td>
                    <div className="server-name" style={{ "--c": `var(--line-${s.id})` }}>
                      <i aria-hidden="true" />
                      <div>
                        {s.name}
                        <ul className="endpoint-list">
                          {s.endpoints.map((e) => (
                            <li key={e}>{e}</li>
                          ))}
                        </ul>
                      </div>
                    </div>
                  </td>
                  <td>{s.port}</td>
                  <td className="small">{s.owns}</td>
                  <td className="small">
                    {db && db.product !== "unreachable" ? (
                      <>
                        {db.product}
                        <div className="muted">
                          <code style={{ wordBreak: "break-all" }}>{db.url.split("?")[0]}</code>
                        </div>
                        <div className="muted">
                          {db.rows} rows in {db.table}
                        </div>
                      </>
                    ) : (
                      <span className="muted">{s.database}</span>
                    )}
                  </td>
                  <td style={{ whiteSpace: "nowrap" }}>
                    <span className={`status status--${h.status === "degraded" ? "offline" : h.status}`}>
                      {h.status === "online" ? "Online" : h.status === "offline" ? "Offline" : h.status === "degraded" ? "Database down" : "Checking"}
                    </span>
                    {h.status === "online" && (
                      <div className="small muted">
                        {h.ms} ms, up {uptime(h.info?.uptimeSeconds)}
                      </div>
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      <section className="section" style={{ marginTop: 40 }}>
        <div className="section__head">
          <h2>API keys</h2>
        </div>
        <div className="two-col">
          <div style={{ display: "grid", gap: 14 }}>
            <p>
              Every request to <code>/api/**</code> must carry a key in the <code>{API_KEY_HEADER}</code> header. An
              interceptor in each service checks it before the controller runs. Only <code>/api/health</code> is open.
            </p>
            <p>
              The React app sends the <strong>web-frontend</strong> key below. When the Student Service calls the Project
              Service it sends a separate <strong>internal-services</strong> key, which never reaches the browser. Some
              endpoints, like deleting all of a student's projects, accept only the internal key.
            </p>
          </div>
          <div style={{ display: "grid", gap: 10, alignContent: "start" }}>
            <p className="small muted">Key this browser sends</p>
            <div className="key">
              <code>{showKey ? API_KEY : maskKey(API_KEY)}</code>
              <button className="btn btn--ghost btn--small" onClick={() => setShowKey(!showKey)}>
                {showKey ? "Hide" : "Show"}
              </button>
            </div>
            <p className="small muted">
              Set in <code>frontend/.env</code> as <code>VITE_API_KEY</code>. A key shipped to a browser identifies the
              app; it isn't a secret from the person using it.
            </p>
          </div>
        </div>

        <div className="probe" style={{ marginTop: 28 }}>
          {SERVICE_LIST.map((s) => (
            <Probe key={s.id} service={s} />
          ))}
        </div>
      </section>

      <section className="section">
        <div className="section__head">
          <h2>Recent sign-in attempts</h2>
          <button className="btn btn--ghost btn--small" onClick={attempts.reload}>
            Refresh
          </button>
        </div>
        <p className="muted" style={{ marginBottom: 18, maxWidth: "64ch" }}>
          The User Service records every sign-in attempt in its <code>login_attempts</code> table. Five wrong passwords
          in a row lock the account for five minutes.
        </p>
        <Notice error={attempts.error} />
        {attempts.data && attempts.data.length === 0 && <p className="empty">No sign-in attempts yet.</p>}
        {attempts.data && attempts.data.length > 0 && (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Time</th>
                  <th>Email</th>
                  <th>Result</th>
                </tr>
              </thead>
              <tbody>
                {attempts.data.map((a) => (
                  <tr key={a.id}>
                    <td>{new Date(a.attemptedAt).toLocaleTimeString()}</td>
                    <td>{a.email}</td>
                    <td>
                      <span className={`status ${a.successful ? "status--online" : "status--offline"}`}>{a.outcome}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
