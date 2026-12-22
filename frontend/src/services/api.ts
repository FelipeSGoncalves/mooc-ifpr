export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8000/mooc";

const PROTECTED_PREFIXES = ["/adm", "/aluno"];

export function isProtectedPage(): boolean {
  return typeof window !== "undefined" &&
    PROTECTED_PREFIXES.some((prefix) => window.location.pathname.startsWith(prefix));
}

export class ApiError extends Error {
  status: number;
  details: unknown;

  constructor(message: string, status: number, details: unknown = null) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.details = details;
  }
}

/**
 * Mensagem para mostrar ao usuário: a do campo recusado, a geral do backend ou a alternativa.
 */
export function errorMessage(error: unknown, fallback: string): string {
  if (!(error instanceof ApiError)) return fallback;
  const fields = (error.details as { errors?: Record<string, string> } | null)?.errors;
  return Object.values(fields ?? {})[0] || error.message || fallback;
}

async function parseResponseBody(response: Response) {
  const contentType = response.headers.get("content-type");
  if (contentType?.includes("application/json")) {
    return response.json();
  }
  const text = await response.text();
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

export async function apiRequest<TResponse>(
  path: string,
  init: RequestInit = {}
): Promise<TResponse> {
  // Convert Headers to plain object with proper typing
  const headers: Record<string, string> = {
    ...Object.fromEntries(
      init.headers instanceof Headers
        ? init.headers.entries()
        : init.headers && typeof init.headers === 'object'
        ? Object.entries(init.headers)
        : []
    )
  };

  // Only set Content-Type if body is not FormData
  if (!(init.body instanceof FormData)) {
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    cache: "no-store",
    // Envia o cookie httpOnly da sessão
    credentials: "include",
    ...init,
    headers,
  });
  // Se for FormData, o navegador vai definir o Content-Type automaticamente com o boundary correto.


  // --- FIM DA CORREÇÃO ---

  const data = await parseResponseBody(response);

  if (!response.ok) {
    const message =
      (typeof data === "object" && data !== null && "message" in data
        ? String((data as Record<string, unknown>).message)
        : undefined) ||
      (typeof data === "string" && data.trim().length > 0 ? data : undefined) ||
      "Erro ao realizar requisição.";

    // A sessão venceu com a página aberta
    if (response.status === 401 && isProtectedPage()) {
      window.location.href = "/auth/login";
    }

    throw new ApiError(message, response.status, data);
  }

  return data as TResponse;
}