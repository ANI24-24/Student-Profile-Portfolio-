import { Link } from "react-router-dom";
import { useApi } from "../api/useApi";
import LineMap from "../components/LineMap";
import Notice from "../components/Notice";
import ServedBy from "../components/ServedBy";
import { useAuth } from "../auth/AuthContext";
import { OWNER_STUDENT_ID } from "../config";

const STOPS = ["Bio written", "3 or more skills", "A project added", "A project completed"];

function Completeness({ summary }) {
  const done = [
    Boolean(summary.bio && summary.bio.trim()),
    summary.skills.length >= 3,
    summary.totalProjects > 0,
    summary.completedProjects > 0,
  ];
  // fill the line up to the last stop reached without a gap
  let reached = 0;
  while (reached < done.length && done[reached]) reached += 1;
  const width = reached <= 1 ? "0%" : `${(reached - 1) * 25}%`;
  return (
    <div>
      <p>
        <strong>{summary.profileCompleteness}% complete.</strong>{" "}
        <span className="muted">Each stop is worth 25%.</span>
      </p>
      <ol className="progress-line" style={{ "--done-width": width }}>
        {STOPS.map((label, i) => (
          <li key={label} className={done[i] ? "done" : ""}>
            {label}
          </li>
        ))}
      </ol>
    </div>
  );
}

function OwnerPortfolio() {
  const { data: summary, error, loading } = useApi("student", `/api/students/${OWNER_STUDENT_ID}/portfolio`);

  return (
    <>
      <section className="hero">
        <div className="page">
          <div className="hero__head">
            <img className="portrait" src="/profile.jpg" alt="G. Anirudh" width="132" height="132" />
            <div>
              <h1 className="hero__name">G. Anirudh</h1>
              <p className="hero__meta">
                B.Tech Computer Science at SRM Institute of Science and Technology, 2024 to 2028. I build web apps
                and machine learning projects.
              </p>
            </div>
          </div>

          <div className="map">
            <div className="map__intro">
              <h2>Four servers behind this page</h2>
              <p>
                Each line is a separate Spring Boot service with its own port and database. Select a station to see
                what it serves. A line turns grey and dashed when its server stops.
              </p>
            </div>
            <LineMap />
          </div>
        </div>
      </section>

      <section className="section">
        <div className="page">
          <div className="section__head">
            <h2>About me</h2>
            <ServedBy services={["student", "project"]} />
          </div>

          {loading && !summary && <p className="muted">Loading the profile from port 8081.</p>}
          <Notice error={error} />

          {summary && (
            <div className="two-col">
              <div style={{ display: "grid", gap: 28 }}>
                <p className="bio">{summary.bio}</p>
                <div>
                  <h3 style={{ marginBottom: 12 }}>Skills</h3>
                  <ul className="skills">
                    {summary.skills.map((skill) => (
                      <li key={skill}>{skill}</li>
                    ))}
                  </ul>
                </div>
              </div>
              <div style={{ display: "grid", gap: 28, alignContent: "start" }}>
                <dl className="facts">
                  <dt>Department</dt>
                  <dd>{summary.department}</dd>
                  <dt>Year</dt>
                  <dd>Year {summary.yearOfStudy} of 4</dd>
                  <dt>CGPA</dt>
                  <dd>{summary.cgpa.toFixed(2)} out of 10</dd>
                  <dt>Standing</dt>
                  <dd>{summary.academicStanding}</dd>
                  <dt>Projects</dt>
                  <dd>
                    {summary.projectServiceAvailable
                      ? `${summary.totalProjects} total, ${summary.completedProjects} completed`
                      : "Project Service offline"}
                  </dd>
                </dl>
                <Completeness summary={summary} />
              </div>
            </div>
          )}
        </div>
      </section>

      <section className="section">
        <div className="page">
          <div className="section__head">
            <h2>Featured projects</h2>
            <Link to="/projects">See all projects</Link>
          </div>
          {summary && !summary.projectServiceAvailable && (
            <Notice error={{ message: "project-service on port 8083 isn't answering, so featured projects can't load. The profile above still works because it lives in a different service." }} />
          )}
          {summary && summary.projectServiceAvailable && summary.featuredProjects.length === 0 && (
            <p className="empty">No featured projects yet. Mark a completed project as featured on the Projects page.</p>
          )}
          {summary && summary.featuredProjects.length > 0 && (
            <div className="featured">
              {summary.featuredProjects.map((p) => (
                <article key={p.id}>
                  <h3>{p.title}</h3>
                  <p>{p.description}</p>
                  <p className="stack">{p.techStack}</p>
                </article>
              ))}
            </div>
          )}
        </div>
      </section>

      <section className="section">
        <div className="page">
          <div className="section__head">
            <h2>Education</h2>
          </div>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Course</th>
                  <th>Institution</th>
                  <th>Years</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>B.Tech Computer Science</td>
                  <td>SRM Institute of Science and Technology</td>
                  <td>2024 to 2028</td>
                </tr>
                <tr>
                  <td>Higher Secondary</td>
                  <td>School</td>
                  <td>2024</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </section>

      <section className="section">
        <div className="page contact-strip">
          <div>
            <h2>Get in touch</h2>
            <p className="muted" style={{ marginTop: 8 }}>
              Email <a href="mailto:ag6051@srmist.edu.in">ag6051@srmist.edu.in</a> or find my code at{" "}
              <a href="https://github.com/ANI24-24" target="_blank" rel="noreferrer">
                github.com/ANI24-24
              </a>
              .
            </p>
          </div>
          <Link className="btn" to="/messages">
            Send a message
          </Link>
        </div>
      </section>
    </>
  );
}

// What the admin sees on the home page: what the website is and how it's built,
// rather than one student's profile.
const PAGES = [
  {
    to: "/",
    name: "Portfolio",
    does: "Visitors see G. Anirudh's profile, skills, featured projects and education. The admin sees this overview.",
    services: "student-service, project-service",
  },
  {
    to: "/projects",
    name: "Projects",
    does: "Lists every project with its status and tech stack. Projects can be added, edited and featured.",
    services: "project-service",
  },
  {
    to: "/students",
    name: "Students",
    does: "Student profiles filtered by department. Each profile opens a portfolio built from two services.",
    services: "student-service, project-service",
  },
  {
    to: "/messages",
    name: "Messages",
    does: "The contact form. Messages are stored and can be marked as read.",
    services: "message-service",
  },
  {
    to: "/system",
    name: "System",
    does: "Live health of each server, its database row counts and recent login attempts. Admin only.",
    services: "all four",
  },
];

function SiteOverview() {
  return (
    <>
      <section className="hero">
        <div className="page">
          <div>
            <h1 className="hero__name">Portline</h1>
            <p className="hero__meta">
              A student portfolio website split into four Spring Boot microservices behind one React front end.
              You're signed in as the admin, so this page describes the site itself instead of a student profile.
            </p>
          </div>

          <div className="map">
            <div className="map__intro">
              <h2>Four servers behind this page</h2>
              <p>
                Each line is a separate Spring Boot service with its own port and database. Select a station to see
                what it serves. A line turns grey and dashed when its server stops.
              </p>
            </div>
            <LineMap />
          </div>
        </div>
      </section>

      <section className="section">
        <div className="page">
          <div className="section__head">
            <h2>What each page does</h2>
          </div>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Page</th>
                  <th>What it does</th>
                  <th>Served by</th>
                </tr>
              </thead>
              <tbody>
                {PAGES.map((page) => (
                  <tr key={page.to}>
                    <td>
                      <Link to={page.to}>
                        <strong>{page.name}</strong>
                      </Link>
                    </td>
                    <td>{page.does}</td>
                    <td className="small">{page.services}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>

      <section className="section">
        <div className="page two-col">
          <div style={{ display: "grid", gap: 12, alignContent: "start" }}>
            <h2>What only the admin can do</h2>
            <ul className="admin-list">
              <li>Open the System page to check each server's health and database.</li>
              <li>
                Delete students on the Students page. student-service then asks project-service to delete that
                student's projects.
              </li>
            </ul>
          </div>
          <div style={{ display: "grid", gap: 12, alignContent: "start" }}>
            <h2>How it's built</h2>
            <dl className="facts">
              <dt>Front end</dt>
              <dd>React with Vite, port 5173</dd>
              <dt>Services</dt>
              <dd>Spring Boot on ports 8081 to 8084</dd>
              <dt>Accounts</dt>
              <dd>BCrypt password hashes in MySQL, lockout after 5 wrong tries</dd>
              <dt>Service calls</dt>
              <dd>Each request carries an X-API-KEY header; services use an internal key</dd>
            </dl>
          </div>
        </div>
      </section>
    </>
  );
}

export default function PortfolioPage() {
  const { isAdmin } = useAuth();
  return isAdmin ? <SiteOverview /> : <OwnerPortfolio />;
}
