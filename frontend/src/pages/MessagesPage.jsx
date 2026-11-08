import { useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import { useApi } from "../api/useApi";
import Notice from "../components/Notice";
import ServedBy from "../components/ServedBy";
import { useAuth } from "../auth/AuthContext";
import { OWNER_NAME, OWNER_STUDENT_ID } from "../config";

const EMPTY = { senderName: "", senderEmail: "", subject: "", body: "" };

const when = (iso) =>
  new Date(iso).toLocaleString(undefined, { day: "numeric", month: "short", hour: "numeric", minute: "2-digit" });

function Inbox({ studentId }) {
  const inbox = useApi("message", `/api/messages?studentId=${studentId}`);
  const [error, setError] = useState(null);
  const messages = inbox.data || [];
  const unread = messages.filter((m) => !m.read).length;

  async function toggleRead(m) {
    setError(null);
    try {
      const updated = await api("message", `/api/messages/${m.id}/read?value=${!m.read}`, { method: "PUT" });
      inbox.setData(messages.map((x) => (x.id === m.id ? updated : x)));
    } catch (e) {
      setError(e);
    }
  }

  async function remove(m) {
    setError(null);
    try {
      await api("message", `/api/messages/${m.id}`, { method: "DELETE" });
      inbox.setData(messages.filter((x) => x.id !== m.id));
    } catch (e) {
      setError(e);
    }
  }

  return (
    <div>
      <div className="section__head" style={{ marginBottom: 8 }}>
        <h2>Inbox</h2>
        {inbox.data && (
          <span className="muted">
            {messages.length} messages, {unread} unread
          </span>
        )}
      </div>
      <Notice error={inbox.error || error} />
      {inbox.loading && !inbox.data && <p className="empty">Loading from port 8084.</p>}
      {inbox.data && messages.length === 0 && <p className="empty">No messages yet.</p>}
      <ul className="inbox">
        {messages.map((m) => (
          <li key={m.id} className={m.read ? "" : "unread"}>
            <div className="inbox__head">
              <span className="inbox__from">
                {m.senderName}
                {m.subject ? `: ${m.subject}` : ""}
              </span>
              <span className="small muted">{when(m.receivedAt)}</span>
            </div>
            <p className="small muted">{m.senderEmail}</p>
            <p className="inbox__body">{m.body}</p>
            <div className="project__actions">
              <button className="btn btn--ghost btn--small" onClick={() => toggleRead(m)}>
                {m.read ? "Mark unread" : "Mark read"}
              </button>
              <a className="btn btn--ghost btn--small" href={`mailto:${m.senderEmail}?subject=${encodeURIComponent("Re: " + (m.subject || "your message"))}`}>
                Reply by email
              </a>
              <button className="btn btn--danger btn--small" onClick={() => remove(m)}>
                Delete
              </button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default function MessagesPage() {
  const { user, student } = useAuth();
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState(null);
  const [sent, setSent] = useState("");
  const [sending, setSending] = useState(false);

  async function send(event) {
    event.preventDefault();
    setSending(true);
    setError(null);
    setSent("");
    try {
      await api("message", "/api/messages", { method: "POST", body: { ...form, studentId: OWNER_STUDENT_ID } });
      setSent(`Message sent to ${OWNER_NAME}. You'll get a reply at ${form.senderEmail}.`);
      setForm(EMPTY);
    } catch (e) {
      setError(e);
    } finally {
      setSending(false);
    }
  }

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  return (
    <div className="page" style={{ "--accent": "var(--line-message)" }}>
      <div className="page-head">
        <h1>Messages</h1>
        <ServedBy services={["message"]} />
        <p>
          The contact form posts to the Message Service on port 8084. One email address can send three messages every
          ten minutes.
        </p>
      </div>

      <div className="two-col">
        <form className="form" onSubmit={send}>
          <h2>Send {OWNER_NAME} a message</h2>
          <div className="form__row">
            <label className="field">
              Your name
              <input className="input" value={form.senderName} onChange={set("senderName")} required maxLength={80} autoComplete="name" />
            </label>
            <label className="field">
              Your email
              <input className="input" type="email" value={form.senderEmail} onChange={set("senderEmail")} required autoComplete="email" />
            </label>
          </div>
          <label className="field">
            <span>
              Subject <span className="field__hint">(optional)</span>
            </span>
            <input className="input" value={form.subject} onChange={set("subject")} maxLength={120} />
          </label>
          <label className="field">
            Message
            <textarea className="textarea" value={form.body} onChange={set("body")} required maxLength={2000} />
          </label>
          <Notice error={error} />
          {sent && <Notice>{sent}</Notice>}
          <div className="form__actions">
            <button className="btn" type="submit" disabled={sending}>
              {sending ? "Sending" : "Send message"}
            </button>
          </div>
        </form>

        <div>
          {user && student && <Inbox studentId={student.id} />}
          {user && !student && (
            <p className="empty">
              You're signed in as {user.name}, but there's no student profile with {user.email}, so there's no inbox to
              show. Add one on the <Link to="/students">Students</Link> page with the same email.
            </p>
          )}
          {!user && (
            <div>
              <h2>Inbox</h2>
              <p className="empty">
                <Link to="/login">Sign in</Link> to read the messages sent to your portfolio.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
