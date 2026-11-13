import { Navigate, Route, Routes } from "react-router-dom";
import Layout from "./components/Layout";
import RequireAuth, { RequireAdmin } from "./components/RequireAuth";
import LoginPage from "./pages/LoginPage";
import MessagesPage from "./pages/MessagesPage";
import PortfolioPage from "./pages/PortfolioPage";
import ProjectsPage from "./pages/ProjectsPage";
import StudentsPage from "./pages/StudentsPage";
import SystemPage from "./pages/SystemPage";

function NotFound() {
  return (
    <div className="page page-head">
      <h1>Page not found</h1>
      <p>That address doesn't match any page. Use the menu above to get back to the portfolio.</p>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
      {/* The login screen is the only page open to everyone */}
      <Route path="login" element={<LoginPage />} />
      <Route path="signin" element={<Navigate to="/login" replace />} />

      <Route
        element={
          <RequireAuth>
            <Layout />
          </RequireAuth>
        }
      >
        <Route index element={<PortfolioPage />} />
        <Route path="projects" element={<ProjectsPage />} />
        <Route path="students" element={<StudentsPage />} />
        <Route path="messages" element={<MessagesPage />} />
        <Route
          path="system"
          element={
            <RequireAdmin>
              <SystemPage />
            </RequireAdmin>
          }
        />
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  );
}
