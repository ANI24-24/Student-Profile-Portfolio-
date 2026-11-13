import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { api } from "../api/client";

// Keeps the signed-in user (returned by user-service) and, if one exists,
// the matching student profile (looked up by email in student-service).

const AuthContext = createContext(null);
const STORAGE_KEY = "portfolio.session";

function readSession() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function writeSession(user) {
  try {
    if (user) window.localStorage.setItem(STORAGE_KEY, JSON.stringify(user));
    else window.localStorage.removeItem(STORAGE_KEY);
  } catch {
    // storage blocked: the session just won't survive a reload
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readSession);
  const [student, setStudent] = useState(null);

  const findStudent = useCallback(async (email) => {
    try {
      const matches = await api("student", `/api/students?email=${encodeURIComponent(email)}`);
      setStudent(matches[0] || null);
    } catch {
      setStudent(null);
    }
  }, []);

  useEffect(() => {
    if (user) findStudent(user.email);
    else setStudent(null);
  }, [user, findStudent]);

  const signIn = useCallback((signedInUser) => {
    writeSession(signedInUser);
    setUser(signedInUser);
  }, []);

  const signOut = useCallback(() => {
    writeSession(null);
    setUser(null);
  }, []);

  // role comes from user-service. Sessions saved before roles existed have none, so they count as USER.
  const isAdmin = user?.role === "ADMIN";

  const value = useMemo(
    () => ({ user, student, isAdmin, signIn, signOut }),
    [user, student, isAdmin, signIn, signOut]
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
