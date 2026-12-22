import { apiRequest } from "./api";

interface PaginatedResponse<T> {
  conteudo: T[];
}

export interface ConfigItem {
  id: number;
  name: string;
  visible: boolean;
}

export interface AutoApproveConfig {
  enabled: boolean;
  enabledAt?: string;
  disabledAt?: string;
}

// --- ÁREAS DE CONHECIMENTO ---

export async function getKnowledgeAreas(): Promise<PaginatedResponse<ConfigItem>> {
  // Removemos o filtro "active=true" para o ADMIN ver todos (visíveis e ocultos)
  return apiRequest(`/knowledge-area?size=100`);
}

export async function createKnowledgeArea(name: string): Promise<ConfigItem> {
  return apiRequest(`/knowledge-area`, {
    method: 'POST',
    body: JSON.stringify({ name, visible: true }),
  });
}

export async function updateKnowledgeArea(id: number, name: string, visible: boolean): Promise<ConfigItem> {
  return apiRequest(`/knowledge-area/${id}`, {
    method: 'PUT',
    body: JSON.stringify({ name, visible }),
  });
}

// --- CAMPI ---

export async function getCampuses(): Promise<PaginatedResponse<ConfigItem>> {
  return apiRequest(`/campus?size=100`);
}

export async function createCampus(name: string): Promise<ConfigItem> {
  return apiRequest(`/campus`, {
    method: 'POST',
    body: JSON.stringify({ name, visible: true }),
  });
}

export async function updateCampus(id: number, name: string, visible: boolean): Promise<ConfigItem> {
  return apiRequest(`/campus/${id}`, {
    method: 'PUT',
    body: JSON.stringify({ name, visible }),
  });
}

// --- AUTO APROVAÇÃO ---

export async function getAutoApproveStatus(): Promise<AutoApproveConfig> {
  return apiRequest(`/admin/auto-approve`);
}

export async function updateAutoApproveStatus(enabled: boolean): Promise<AutoApproveConfig> {
  return apiRequest(`/admin/auto-approve`, {
    method: 'PATCH',
    body: JSON.stringify({ enabled }),
  });
}