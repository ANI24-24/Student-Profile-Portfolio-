import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import { useApi } from "../api/useApi";
import Notice from "../components/Notice";
import ServedBy from "../components/ServedBy";
import { useAuth } from "../auth/AuthContext";
import { OWNER_STUDENT_ID } from "../config";

const STAGES = [
  { status: "PLANNED", label: "Planned", next: "IN_PROGRESS", nextLabel: "Start" },
  { status: "IN_PROGRESS", label: "In progress", next: "COMPLETED", nextLabel: "Mark completed" },
  { status: "COMPLETED", label: "Completed", next: null },
];

const EMPTY_FORM = { title: "", description: "", techStack: "", githubUrl: "", status: "PLANNED" };

function ProjectItem({ project, canEdit, onChanged, onDeleted }) {
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const stage = STAGES.find((s) => s.status === project.status);

  async function run(action) {
    setBusy(true);
    setError(null);
    try {
      await action();
    } catch (e) {
      setError(e);
    } finally {
      setBusy(false);
    }
  }

  const move = (status) =>
    run(async () => onChanged(await api("project", `/api/projects/${project.id}/status?value=${status}`, { method: "PUT" })));
  const feature = (value) =>
    run(async () => onChanged(await api("project", `/api/projects/${project.id}/feature?value=${value}`, { method: "PUT" })));
  const remove = () =>
    run(async () => {
      await api("project", `/api/projects/${project.id}`, { method: "DELETE" });
      onDeleted(project.id);
    });

  return (
    <article className={`project ${project.featured ? "project--featured" : ""}`}>
      <div className="project__top">
        <h3>{project.title}</h3>
        {project.featured && <span className="project__star">Featured</span>}
      </div>
      {project.description && <p>{project.description}</p>}
      {project.techStack && <p className="stack">{project.techStack}</p>}
      {project.githubUrl && (
        <p className="small">
          <a href={project.githubUrl} target="_blank" rel="noreferrer">
            View code
          </a>
        </p>
      )}
      {canEdit && (
        <div className="project__actions">
          {stage.next && (
            <button className="btn btn--ghost btn--small" disabled={busy} onClick={() => move(stage.next)}>
              {stage.nextLabel}
            </button>
          )}
          {project.status !== "PLANNED" && (
            <button
              className="btn btn--ghost btn--small"
              disabled={busy}
              onClick={() => move(project.status === "COMPLETED" ? "IN_PROGRESS" : "PLANNED")}
            >
              Move back
            </button>
          )}
          <button className="btn btn--ghost btn--small" disabled={busy} onClick={() => feature(!project.featured)}>
            {project.featured ? "Unfeature" : "Feature"}
          </button>
          <button className="btn btn--danger btn--small" disabled={busy} onClick={remove}>
            Delete
          </button>
        </div>
      )}
      {error && (
        <div style={{ marginTop: 10 }}>
          <Notice error={error} />
        </div>
      )}
    </article>
  );
}

export default function ProjectsPage() {
  const { user, student } = useAuth();
  const [studentId, setStudentId] = useState(OWNER_STUDENT_ID);
  const students = useApi("student", "/api/students");
  const projects = useApi("project", `/api/projects?studentId=${studentId}`);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState(null);
  const [saved, setSaved] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (student) setStudentId(student.id);
  }, [student]);

  const list = projects.data || [];
  const canEdit = Boolean(user);
  const selected = (students.data || []).find((s) => s.id === studentId);

  const replace = (updated) => projects.setData(list.map((p) => (p.id === updated.id ? updated : p)));
  const drop = (id) => projects.setData(list.filter((p) => p.id !== id));

  async function addProject(event) {
    event.preventDefault();
    setSaving(true);
    setFormError(null);
    setSaved("");
    try {
      const created = await api("project", "/api/projects", { method: "POST", body: { ...form, studentId } });
      projects.setData([...list, created]);
      setForm(EMPTY_FORM);
      setSaved(`Added "${created.title}".`);
    } catch (e) {
      setFormError(e);
    } finally {
      setSaving(false);
    }
  }

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  return (
    <div className="page" style={{ "--accent": "var(--line-project)" }}>
      <div className="page-head">
        <div className="page-head__row">
          <div style={{ display: "grid", gap: 10 }}>
            <h1>Projects</h1>
            <ServedBy services={["project"]} />
          </div>
          <label className="field" style={{ minWidth: 240 }}>
            Whose projects
            <select className="select" value={studentId} onChange={(e) => setStudentId(Number(e.target.value))}>
              {(students.data || [{ id: OWNER_STUDENT_ID, name: "G. Anirudh" }]).map((s) => (
                <option key={s.id} value={s.id}>
                  {s.name}
                </option>
              ))}
            </select>
          </label>
        </div>
        <p>
          A portfolio holds up to five projects. Only completed projects can be featured, and a project that moves out
          of Completed loses its featured mark. The Project Service enforces both rules.
        </p>
        {!canEdit && (
          <p className="small">
            <Link to="/login">Sign in</Link> to add, move or feature projects.
          </p>
        )}
      </div>

      {canEdit && (
        <div style={{ marginBottom: 28 }}>
          {!showForm ? (
            <button className="btn" onClick={() => setShowForm(true)}>
              Add a project{selected ? ` for ${selected.name}` : ""}
            </button>
          ) : (
            <form className="panel form" onSubmit={addProject}>
              <h3>Add a project{selected ? ` for ${selected.name}` : ""}</h3>
              <div className="form__row">
                <label className="field">
                  Title
                  <input className="input" value={form.title} onChange={set("title")} required maxLength={100} />
                </label>
                <label className="field">
                  Status
                  <select className="select" value={form.status} onChange={set("status")}>
                    {STAGES.map((s) => (
                      <option key={s.status} value={s.status}>
                        {s.label}
                      </option>
                    ))}
                  </select>
                </label>
              </div>
              <label className="field">
                Description
                <textarea className="textarea" value={form.description} onChange={set("description")} maxLength={1000} />
              </label>
              <div className="form__row">
                <label className="field">
                  Tech stack
                  <input className="input" value={form.techStack} onChange={set("techStack")} placeholder="Java, React" />
                </label>
                <label className="field">
                  GitHub link
                  <input className="input" type="url" value={form.githubUrl} onChange={set("githubUrl")} placeholder="https://github.com/..." />
                </label>
              </div>
              <Notice error={formError} />
              {saved && <Notice>{saved}</Notice>}
              <div className="form__actions">
                <button className="btn" type="submit" disabled={saving}>
                  {saving ? "Adding" : "Add project"}
                </button>
                <button className="btn btn--ghost" type="button" onClick={() => setShowForm(false)}>
                  Close
                </button>
              </div>
            </form>
          )}
        </div>
      )}

      {projects.error && (
        <div style={{ marginBottom: 28 }}>
          <Notice error={projects.error} />
        </div>
      )}

      {!projects.error && (
      <div className="board">
        {STAGES.map((stage) => {
          const items = list.filter((p) => p.status === stage.status);
          return (
            <section key={stage.status} className="board__stage" aria-label={stage.label}>
              <div className="board__title">
                <h2 style={{ fontSize: 22 }}>{stage.label}</h2>
                <span className="board__count">{items.length}</span>
              </div>
              {projects.loading && !projects.data && <p className="empty">Loading from port 8083.</p>}
              {projects.data && items.length === 0 && <p className="empty">Nothing here.</p>}
              {items.map((p) => (
                <ProjectItem key={p.id} project={p} canEdit={canEdit} onChanged={replace} onDeleted={drop} />
              ))}
            </section>
          );
        })}
      </div>
      )}
    </div>
  );
}
