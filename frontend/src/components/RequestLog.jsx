import { useEffect, useState, useSyncExternalStore } from "react";
import { clearLog, getLog, subscribeToLog } from "../api/client";
import { SERVICES, SERVICE_LIST } from "../api/services";

function codeClass(status) {
  if (status === "pending") return "";
  if (typeof status === "number" && status < 400) return "log__code--good";
  return "log__code--bad";
}

function codeLabel(status) {
  if (status === "pending") return "...";
  if (status === "offline") return "No answer";
  return status;
}

export default function RequestLog() {
  const entries = useSyncExternalStore(subscribeToLog, getLog);
  const [open, setOpen] = useState(false);
  const [expanded, setExpanded] = useState(null);

  useEffect(() => {
    if (!open) return;
    const onKey = (e) => e.key === "Escape" && setOpen(false);
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [open]);

  return (
    <>
      <button className="log-toggle" onClick={() => setOpen(!open)} aria-expanded={open} aria-controls="request-log">
        <span className="log-toggle__lines" aria-hidden="true">
          {SERVICE_LIST.map((s) => (
            <i key={s.id} style={{ "--c": `var(--line-${s.id})` }} />
          ))}
        </span>
        Requests
        <span className="log-toggle__count">{entries.length}</span>
      </button>

      {open && (
        <aside className="log" id="request-log" aria-label="Requests sent to the microservices">
          <div className="log__head">
            <div>
              <h3>Requests</h3>
              <p>Every call this page made, and which server answered it.</p>
            </div>
            <div className="form__actions">
              <button className="btn btn--ghost btn--small" onClick={clearLog} disabled={!entries.length}>
                Clear
              </button>
              <button className="btn btn--small" onClick={() => setOpen(false)}>
                Close
              </button>
            </div>
          </div>

          {entries.length === 0 ? (
            <p className="log__empty">No requests yet. Open a page or submit a form and they'll appear here.</p>
          ) : (
            <ul className="log__list">
              {entries.map((e) => {
                const s = SERVICES[e.service];
                const isOpen = expanded === e.id;
                return (
                  <li key={e.id} className="log__item">
                    <button onClick={() => setExpanded(isOpen ? null : e.id)} aria-expanded={isOpen}>
                      <span className="log__bar" style={{ "--c": `var(--line-${s.id})` }} />
                      <span className="log__path">
                        <b>{e.method}</b>
                        {e.path}
                      </span>
                      <span className={`log__code ${codeClass(e.status)}`}>{codeLabel(e.status)}</span>
                      <span className="log__meta">
                        {e.servedBy ? `Answered by ${e.servedBy}` : `Sent to ${s.name}:${s.port}`}
                        {e.ms != null && `, ${e.ms} ms`}
                        {!e.keySent && ", sent without an API key"}
                      </span>
                    </button>
                    {isOpen && (
                      <div className="log__detail">
                        <pre className="code">
                          {e.url}
                          {"\n\n"}
                          {e.response === undefined ? "Waiting for the answer" : JSON.stringify(e.response, null, 2)}
                        </pre>
                      </div>
                    )}
                  </li>
                );
              })}
            </ul>
          )}
        </aside>
      )}
    </>
  );
}
