import { useState } from "react";
import { login } from "@/services/authService";
import { ApiError } from "@/services/api";
import { useAuth } from "@/hooks/useAuth";

export function useLogin() {
  const [loading, setLoading] = useState(false);
  const { setUser } = useAuth();

  const authenticate = async (email: string, password: string) => {
    setLoading(true);
    try {
      const user = await login({ email, password });
      setUser(user);

      return {
        success: true,
        role: user.role,
        error: null,
      };
    } catch (err: unknown) {
      let apiMessage = "Erro inesperado ao tentar autenticar.";

      if (err instanceof ApiError) {
        apiMessage = err.message || "Erro desconhecido.";
      }

      return {
        success: false,
        role: null,
        error: apiMessage,
      };
    } finally {
      setLoading(false);
    }
  };

  return { authenticate, loading };
}
