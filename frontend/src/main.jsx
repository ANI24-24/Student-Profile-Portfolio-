import ReactDOM from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import "@fontsource/overpass/400.css";
import "@fontsource/overpass/600.css";
import "@fontsource/overpass/700.css";
import "@fontsource/overpass/800.css";
import "@fontsource/overpass-mono/400.css";
import App from "./App";
import { AuthProvider } from "./auth/AuthContext";
import "./styles.css";

// Apply the saved light/dark theme before the first paint (the login page needs it too)
try {
  const saved = window.localStorage.getItem("portfolio.theme");
  document.documentElement.dataset.theme =
    saved || (window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light");
} catch {
  // storage blocked: keep the default light theme
}

// No <React.StrictMode> on purpose: in development it runs every effect twice,
// which would show each API call twice in the Requests panel.
ReactDOM.createRoot(document.getElementById("root")).render(
  <BrowserRouter>
    <AuthProvider>
      <App />
    </AuthProvider>
  </BrowserRouter>
);
