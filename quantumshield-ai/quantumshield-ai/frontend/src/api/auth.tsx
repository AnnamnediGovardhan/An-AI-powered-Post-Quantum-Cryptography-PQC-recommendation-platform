import { createContext, useContext, useState, ReactNode } from "react";
import { api, setToken } from "./client";
import type { AuthResponse } from "../types";

interface AuthState {
  user: { username: string; roles: string[] } | null;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
}
const AuthCtx = createContext<AuthState>({ user: null, login: async () => {}, logout: () => {} });

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthState["user"]>(null);

  async function login(username: string, password: string) {
    const res = await api.post<AuthResponse>("/auth/login", { username, password });
    setToken(res.accessToken);
    setUser({ username: res.username, roles: res.roles });
  }
  function logout() {
    setToken(null);
    setUser(null);
  }
  return <AuthCtx.Provider value={{ user, login, logout }}>{children}</AuthCtx.Provider>;
}
export const useAuth = () => useContext(AuthCtx);
