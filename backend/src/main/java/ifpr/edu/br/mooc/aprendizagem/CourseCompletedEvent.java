package ifpr.edu.br.mooc.aprendizagem;

/**
 * O aluno concluiu o curso. Publicado uma única vez por inscrição, dentro da transação que grava a conclusão.
 */
public record CourseCompletedEvent(Long enrollmentId) {
}
