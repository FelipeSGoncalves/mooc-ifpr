import { apiRequest } from "./api";

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  fullName: string;
  cpf: string;
  birthDate: string;
  email: string;
  password: string;
}

export interface SessionUser {
  id: number;
  fullName: string;
  role: "ADMIN" | "STUDENT";
}

/**
 * Faz o login. O token fica em um cookie httpOnly gravado pelo backend.
 */
export async function login(payload: LoginPayload): Promise<SessionUser> {
  const data = await apiRequest<{ user: SessionUser }>("/auth/login", {
    method: "POST",
    body: JSON.stringify(payload),
  });

  return data.user;
}

/**
 * Busca o usuário da sessão atual, ou null se não houver sessão válida.
 */
export async function getSession(): Promise<SessionUser | null> {
  const data = await apiRequest<SessionUser | "">("/auth/session");
  return data || null;
}

export async function registerUser(payload: RegisterPayload) {
  return apiRequest<unknown>("/users/register", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export async function logout() {
  // Só o backend consegue apagar o cookie httpOnly
  await apiRequest<void>("/auth/logout", { method: "POST" });
  window.location.href = "/auth/login";
}
