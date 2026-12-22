"use client";

import { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { getSession, SessionUser } from '@/services/authService';

interface AuthContextType {
  user: SessionUser | null;
  loading: boolean;
  setUser: (user: SessionUser | null) => void;
}

const AuthContext = createContext<AuthContextType>({ user: null, loading: true, setUser: () => {} });

const PROTECTED_PREFIXES = ['/adm', '/aluno'];

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<SessionUser | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getSession()
      .then((sessionUser) => {
        // Sessão recusada pelo backend (ex.: usuário desativado): ele já apagou o cookie
        if (!sessionUser && PROTECTED_PREFIXES.some((prefix) => window.location.pathname.startsWith(prefix))) {
          window.location.href = '/auth/login';
          return;
        }
        // Se um login terminou antes desta resposta, mantém o usuário que ele definiu
        setUser((current) => current ?? sessionUser);
      })
      .catch((error) => console.error("Falha ao carregar a sessão:", error))
      .finally(() => setLoading(false));
  }, []);

  return (
    <AuthContext.Provider value={{ user, loading, setUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
