import { useEffect, useRef, useState } from "react";
import { Navigate, useLocation, useNavigate } from "react-router-dom";
import { api } from "../api/client";
import { useAuth } from "../auth/AuthContext";
import LoginMap from "../components/LoginMap";
import Logo from "../components/Logo";

const DEMO_ACCOUNTS = [
  { label: "Anirudh", email: "anirudh@example.com", password: "Portfolio@2026" },
  { label: "Admin", email: "admin@portline.dev", password: "Admin@2026" },
];

// Same flow as the SkillHub Register() component: one form with two modes.
// Sign in  -> POST /api/users/login   (user-service, port 8082)
// Register -> POST /api/users
export default function LoginPage() {
  const { user, signIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const goTo = location.state?.from || "/";

  const [mode, setMode] = useState("login");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [capsLock, setCapsLock] = useState(false);
  const [phase, setPhase] = useState("idle");
  const [message, setMessage] = useState(null);
  const [shake, setShake] = useState(0);
  const timer = useRef(null);
  const emailInput = useRef(null);

  useEffect(() => () => clearTimeout(timer.current), []);
  useEffect(() => {
    emailInput.current?.focus();
  }, [mode]);

  if (user && phase !== "success") return <Navigate to={goTo} replace />;

  const isLogin = mode === "login";

  function switchMode(next) {
    setMode(next);
    setMessage(null);
    setPassword("");
    setPhase("idle");
  }

  function fillDemo(account) {
    setMode("login");
    setEmail(account.email);
    setPassword(account.password);
    setMessage(null);
    setPhase("typing");
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage(null);
    setPhase("sending");
    try {
      const result = await api("user", isLogin ? "/api/users/login" : "/api/users", {
        method: "POST",
        body: isLogin ? { email, password } : { name, email, password },
      });
      if (isLogin) {
        setPhase("success");
        setMessage({ tone: "ok", text: `Welcome back, ${result.name}. Opening the portfolio.` });
        timer.current = setTimeout(() => {
          signIn(result);
          navigate(goTo, { replace: true });
        }, 900);
      } else {
        setPhase("idle");
        setMode("login");
        setName("");
        setPassword("");
        setMessage({ tone: "ok", text: `Account created for ${result.name}. Sign in with your new password.` });
      }
    } catch (error) {
      setPhase("error");
      setShake((n) => n + 1);
      setMessage({ tone: "error", text: error.message });
    }
  }

  const busy = phase === "sending" || phase === "success";

  return (
    <div className="login">
      <aside className="login__panel">
        <div className="login__brand">
          <Logo size={40} />
          <span>Portline</span>
        </div>

        <div className="login__pitch">
          <h1>A student portfolio that runs on four servers.</h1>
          <p>
            Profiles, projects, accounts and messages each live in their own Spring Boot service. Sign in and your
            request travels the yellow line to port 8082.
          </p>
        </div>

        <LoginMap phase={phase} />

        <p className="login__foot">Built by G. Anirudh, B.Tech Computer Science, SRM IST.</p>
      </aside>

      <main className="login__main">
        <div className="login__mobile-brand">
          <Logo size={32} />
          <span>Portline</span>
        </div>

        <div key={shake} className={`login__card ${phase === "error" ? "login__card--shake" : ""}`}>
          <h2>{isLogin ? "Sign in to Portline" : "Create your Portline account"}</h2>
          <p className="muted login__lead">
            {isLogin ? "The portfolio opens once you're signed in." : "Pick a password of 8 characters or more."}
          </p>

          <div className="tabs login__tabs" role="tablist">
            <button type="button" role="tab" aria-selected={isLogin} onClick={() => switchMode("login")}>
              Sign in
            </button>
            <button type="button" role="tab" aria-selected={!isLogin} onClick={() => switchMode("register")}>
              Create account
            </button>
          </div>

          <form className="form" onSubmit={handleSubmit}>
            {!isLogin && (
              <label className="field">
                Full name
                <input
                  className="input"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  onFocus={() => setPhase("typing")}
                  autoComplete="name"
                  required
                  maxLength={80}
                />
              </label>
            )}
            <label className="field">
              Email
              <input
                ref={emailInput}
                className="input"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                onFocus={() => phase !== "sending" && setPhase("typing")}
                autoComplete="email"
                placeholder="you@example.com"
                required
              />
            </label>
            <label className="field">
              Password
              <span className="password">
                <input
                  className="input"
                  type={showPassword ? "text" : "password"}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  onFocus={() => phase !== "sending" && setPhase("typing")}
                  onKeyUp={(e) => setCapsLock(e.getModifierState && e.getModifierState("CapsLock"))}
                  autoComplete={isLogin ? "current-password" : "new-password"}
                  minLength={isLogin ? undefined : 8}
                  required
                />
                <button
                  type="button"
                  className="password__toggle"
                  onClick={() => setShowPassword(!showPassword)}
                  aria-pressed={showPassword}
                >
                  {showPassword ? "Hide" : "Show"}
                </button>
              </span>
              {capsLock && <span className="field__hint login__caps">Caps Lock is on.</span>}
            </label>

            {message && (
              <p className={`notice notice--${message.tone}`} role={message.tone === "error" ? "alert" : "status"}>
                {message.text}
              </p>
            )}

            <button className="btn login__submit" type="submit" disabled={busy}>
              {phase === "sending"
                ? isLogin
                  ? "Checking with port 8082"
                  : "Creating account"
                : phase === "success"
                  ? "Signed in"
                  : isLogin
                    ? "Sign in"
                    : "Create account"}
            </button>
          </form>

          {isLogin && (
            <div className="login__demo">
              {DEMO_ACCOUNTS.map((account) => (
                <div key={account.email} className="login__demo-row">
                  <p className="small muted">
                    {account.label}: <code>{account.email}</code>, password <code>{account.password}</code>
                  </p>
                  <button type="button" className="btn btn--ghost btn--small" onClick={() => fillDemo(account)}>
                    Fill in {account.label}
                  </button>
                </div>
              ))}
            </div>
          )}

          <p className="small muted login__note">
            Passwords are checked against a BCrypt hash in MySQL. Five wrong tries in a row lock the account for
            five minutes.
          </p>
        </div>
      </main>
    </div>
  );
}
