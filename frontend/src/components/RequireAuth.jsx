import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

// Every page except /login needs a signed-in user.
export default function RequireAuth({ children }) {
  const { user } = useAuth();
  const location = useLocation();
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  return children;
}

// Pages only the admin account may open. Everyone else is sent back to the portfolio.
export function RequireAdmin({ children }) {
  const { isAdmin } = useAuth();
  if (!isAdmin) return <Navigate to="/" replace />;
  return children;
}
