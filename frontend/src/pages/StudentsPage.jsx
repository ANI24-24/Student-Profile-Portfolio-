import { Fragment, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import { useApi } from "../api/useApi";
import Notice from "../components/Notice";
import ServedBy from "../components/ServedBy";
import { useAuth } from "../auth/AuthContext";

const EMPTY_FORM = { name: "", email: "", department: "", yearOfStudy: 1, cgpa: "", bio: "", skills: "" };

function PortfolioDetail({ id }) {
  const { data, error, loading } = useApi("student", `/api/students/${id}/portfolio`);
  if (loading) return <p className="muted small">Asking student-service, which asks project-service.</p>;
  if (error) return <Notice error={error} />;
  return (
    <div style={{ display: "grid", gap: 12 }}>
      <ServedBy services={["student", "project"]} />
      {data.bio && <p>{data.bio}</p>}
      <p className="small">
        <strong>{data.academicStanding}</strong>, profile {data.profileCompleteness}% complete,{" "}
        {data.projectServiceAvailable
          ? `${data.totalProjects} ${data.totalProjects === 1 ? "project" : "projects"} (${data.completedProjects} completed)`
          : "projects unavailable because project-service is offline"}
        .
      </p>
      {data.skills.length > 0 && (
        <ul className="skills">
          {data.skills.map((s) => (
            <li key={s}>{s}</li>
          ))}
        </ul>
      )}
    </div>
  );
}

export default function StudentsPage() {
  const { user, isAdmin } = useAuth();
  const [department, setDepartment] = useState("");
  const all = useApi("student", "/api/students");
  const filtered = useApi("student", department ? `/api/students?department=${encodeURIComponent(department)}` : null);
  const [openId, setOpenId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState(null);
  const [notice, setNotice] = useState("");
  const [rowError, setRowError] = useState(null);

  const departments = useMemo(
    () => [...new Set((all.data || []).map((s) => s.department))].sort(),
    [all.data]
  );
  const rows = department ? filtered.data || [] : all.data || [];

  async function addStudent(event) {
    event.preventDefault();
    setFormError(null);
    setNotice("");
    try {
      const created = await api("student", "/api/students", {
        method: "POST",
        body: {
          ...form,
          yearOfStudy: Number(form.yearOfStudy),
          cgpa: Number(form.cgpa),
          skills: form.skills
            .split(",")
            .map((s) => s.trim())
            .filter(Boolean),
        },
      });
      all.setData([...(all.data || []), created]);
      setForm(EMPTY_FORM);
      setNotice(`Added ${created.name}.`);
    } catch (e) {
      setFormError(e);
    }
  }

  async function removeStudent(student) {
    setRowError(null);
    setNotice("");
    try {
      const result = await api("student", `/api/students/${student.id}`, { method: "DELETE" });
      all.setData((all.data || []).filter((s) => s.id !== student.id));
      if (department) filtered.setData((filtered.data || []).filter((s) => s.id !== student.id));
      setNotice(
        result.projectsRemoved
          ? `Deleted ${student.name}. student-service also asked project-service to delete their projects.`
          : `Deleted ${student.name}. project-service was offline, so their projects are still there.`
      );
    } catch (e) {
      setRowError(e);
    }
  }

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  return (
    <div className="page" style={{ "--accent": "var(--line-student)" }}>
      <div className="page-head">
        <div className="page-head__row">
          <div style={{ display: "grid", gap: 10 }}>
            <h1>Students</h1>
            <ServedBy services={["student"]} />
          </div>
          <label className="field" style={{ minWidth: 240 }}>
            Department
            <select className="select" value={department} onChange={(e) => setDepartment(e.target.value)}>
              <option value="">All departments</option>
              {departments.map((d) => (
                <option key={d} value={d}>
                  {d}
                </option>
              ))}
            </select>
          </label>
        </div>
        <p>
          Every student profile lives in the Student Service. Open a portfolio to watch it combine a profile from port
          8081 with project counts it fetches from port 8083.
        </p>
        {!user && (
          <p className="small">
            <Link to="/login">Sign in</Link> to add students.
          </p>
        )}
      </div>

      {user && (
        <div style={{ marginBottom: 28 }}>
          {!showForm ? (
            <button className="btn" onClick={() => setShowForm(true)}>
              Add a student
            </button>
          ) : (
            <form className="panel form" onSubmit={addStudent}>
              <h3>Add a student</h3>
              <div className="form__row">
                <label className="field">
                  Full name
                  <input className="input" value={form.name} onChange={set("name")} required maxLength={80} />
                </label>
                <label className="field">
                  Email
                  <input className="input" type="email" value={form.email} onChange={set("email")} required />
                </label>
              </div>
              <div className="form__row">
                <label className="field">
                  Department
                  <input className="input" value={form.department} onChange={set("department")} required list="departments" />
                  <datalist id="departments">
                    {departments.map((d) => (
                      <option key={d} value={d} />
                    ))}
                  </datalist>
                </label>
                <label className="field">
                  Year of study
                  <select className="select" value={form.yearOfStudy} onChange={set("yearOfStudy")}>
                    {[1, 2, 3, 4].map((y) => (
                      <option key={y} value={y}>
                        Year {y}
                      </option>
                    ))}
                  </select>
                </label>
                <label className="field">
                  CGPA
                  <input className="input" type="number" step="0.01" value={form.cgpa} onChange={set("cgpa")} required />
                  <span className="field__hint">0 to 10. The server rejects anything else.</span>
                </label>
              </div>
              <label className="field">
                Bio
                <textarea className="textarea" value={form.bio} onChange={set("bio")} maxLength={1000} />
              </label>
              <label className="field">
                Skills
                <input className="input" value={form.skills} onChange={set("skills")} placeholder="Java, React, SQL" />
                <span className="field__hint">Separate skills with commas.</span>
              </label>
              <Notice error={formError} />
              <div className="form__actions">
                <button className="btn" type="submit">
                  Add student
                </button>
                <button className="btn btn--ghost" type="button" onClick={() => setShowForm(false)}>
                  Close
                </button>
              </div>
            </form>
          )}
        </div>
      )}

      {notice && (
        <div style={{ marginBottom: 20 }}>
          <Notice>{notice}</Notice>
        </div>
      )}
      <Notice error={all.error || filtered.error || rowError} />

      <div className="table-wrap">
        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Department</th>
              <th>Year</th>
              <th>CGPA</th>
              <th>
                <span className="visually-hidden">Actions</span>
              </th>
            </tr>
          </thead>
          <tbody>
            {all.loading && !all.data && (
              <tr>
                <td colSpan={5} className="muted">
                  Loading from port 8081.
                </td>
              </tr>
            )}
            {rows.map((s) => {
              const isOpen = openId === s.id;
              return (
                <Fragment key={s.id}>
                  <tr className={isOpen ? "is-open" : ""}>
                    <td>
                      <strong>{s.name}</strong>
                      <div className="small muted">{s.email}</div>
                    </td>
                    <td>{s.department}</td>
                    <td>{s.yearOfStudy}</td>
                    <td>{Number(s.cgpa).toFixed(2)}</td>
                    <td style={{ textAlign: "right", whiteSpace: "nowrap" }}>
                      <button
                        className="btn btn--ghost btn--small"
                        onClick={() => setOpenId(isOpen ? null : s.id)}
                        aria-expanded={isOpen}
                      >
                        {isOpen ? "Hide portfolio" : "View portfolio"}
                      </button>{" "}
                      {isAdmin && (
                        <button className="btn btn--danger btn--small" onClick={() => removeStudent(s)}>
                          Delete
                        </button>
                      )}
                    </td>
                  </tr>
                  {isOpen && (
                    <tr>
                      <td colSpan={5}>
                        <PortfolioDetail id={s.id} />
                      </td>
                    </tr>
                  )}
                </Fragment>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
