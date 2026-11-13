import { useEffect, useState } from "react";
import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import Logo from "./Logo";
import RequestLog from "./RequestLog";

const NAV = [
  { to: "/", label: "Portfolio", tab: "var(--ink)", end: true },
  { to: "/projects", label: "Projects", tab: "var(--line-project)" },
  { to: "/students", label: "Students", tab: "var(--line-student)" },
  { to: "/messages", label: "Messages", tab: "var(--line-message)" },
  { to: "/system", label: "System", tab: "var(--ink)", adminOnly: true },
];

function readTheme() {
  try {
    const saved = window.localStorage.getItem("portfolio.theme");
    if (saved) return saved;
  } catch {
    // ignore
  }
  return window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
}

export default function Layout() {
  const { user, isAdmin, signOut } = useAuth();
  const navigate = useNavigate();
  const [theme, setTheme] = useState(readTheme);

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    try {
      window.localStorage.setItem("portfolio.theme", theme);
    } catch {
      // ignore
    }
  }, [theme]);

  return (
    <>
      <header className="topbar">
        <div className="page topbar__inner">
          <Link to="/" className="wordmark" aria-label="Portline, home">
            <Logo />
            Portline
          </Link>
          <nav className="nav" aria-label="Main">
            {NAV.filter((item) => !item.adminOnly || isAdmin).map((item) => (
              <NavLink key={item.to} to={item.to} end={item.end} style={{ "--tab": item.tab }}>
                {item.label}
              </NavLink>
            ))}
          </nav>
          <div className="topbar__actions">
            <button
              className="btn btn--ghost btn--small"
              onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
              aria-label={theme === "dark" ? "Switch to light theme" : "Switch to dark theme"}
            >
              {theme === "dark" ? "Light" : "Dark"}
            </button>
            {user ? (
              <>
                <span className="who">
                  Signed in as <strong>{user.name}</strong>
                  {isAdmin && <span className="role-tag">Admin</span>}
                </span>
                <button
                  className="btn btn--small"
                  onClick={() => {
                    signOut();
                    navigate("/login");
                  }}
                >
                  Sign out
                </button>
              </>
            ) : (
              <Link className="btn btn--small" to="/login" style={{ "--accent": "var(--line-user)" }}>
                Sign in
              </Link>
            )}
          </div>
        </div>
      </header>

      <main>
        <Outlet />
      </main>

      <footer className="footer">
        <div className="page">
          <p>
            G. Anirudh, B.Tech Computer Science, SRM Institute of Science and Technology. React on port 5173,
            four Spring Boot services on ports 8081 to 8084.
          </p>
        </div>
      </footer>

      <RequestLog />
    </>
  );
}
