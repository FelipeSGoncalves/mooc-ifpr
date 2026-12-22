import { apiRequest } from "./api";
import type { PaginatedResponse } from "./courseService";

// Adicionando a nova função getMyCourses
/**
 * Busca os cursos em que o aluno está matriculado.
 * @param searchTerm - Filtra por nome do curso.
 * @param completed - Filtra por status de conclusão (true para concluídos, false para em andamento).
 * @param direction - Ordena por data de inscrição.
 */
export interface StudentCourseSummary {
  enrollmentId: number;
  cursoId: number;
  nome: string;
  nomeProfessor: string;
  miniatura: string | null;
  cargaHoraria: number;
  concluido: boolean;
  campus: { id: number; nome: string } | null;
  areaConhecimento: { id: number; nome: string };
}

export interface CompletedCourse {
  enrollmentId: number;
  cursoId: number;
  nome: string;
  minuatura: string | null; // Backend envia como 'minuatura'
  cargaHoraria: number;
  statusCertificado: string;
  statusCertificadoDescricao: string;
  soliciftacaoCertificadoId: string; // Backend envia como 'soliciftacao...'
  campus: { id: number; nome: string } | null;
  areaConhecimento: { id: number; nome: string };
}


export async function getCoursesWithCertificateStatus(
  status?: 'aprovado' | 'reprovado' | 'analise',
  direction: "asc" | "desc" = "desc"
) {
  const params = new URLSearchParams();
  if (status) params.append("status", status);
  params.append("direction", direction);
  params.append("size", "100");

  return apiRequest<PaginatedResponse<CompletedCourse>>(`/enrollments/courses-with-certificate-status?${params.toString()}`);
}

export async function getMyCourses(
  searchTerm?: string,
  completed?: boolean | null,
  direction: "asc" | "desc" = "desc"
) {
  const params = new URLSearchParams();
  if (searchTerm) params.append("nome", searchTerm);
  if (completed !== null && completed !== undefined) {
    params.append("concluido", String(completed));
  }
  params.append("direction", direction);
  params.append("size", "100");

  // A interface da resposta paginada é a mesma do courseService
  return apiRequest<PaginatedResponse<StudentCourseSummary>>(`/enrollments/my-courses?${params.toString()}`);
}


/**
 * Enrolls the logged-in student in a course.
 * @param courseId The ID of the course to enroll in.
 */
export async function enrollInCourse(courseId: number | string) {
  // Agora tipamos o retorno para aproveitar o ID da matrícula que o back devolve
  return apiRequest<{ id: number; concluido: boolean; criadoEm: string }>(
    "/enrollments", 
    {
      method: "POST",
      body: JSON.stringify({ cursoId: courseId }),
    }
  );
}

/**
 * Cancels a student's enrollment in a course.
 * @param enrollmentId The ID of the enrollment.
 */
export async function cancelEnrollment(enrollmentId: number | string) {
  return apiRequest<void>(`/enrollments/${enrollmentId}`, {
    method: "DELETE",
  });
}