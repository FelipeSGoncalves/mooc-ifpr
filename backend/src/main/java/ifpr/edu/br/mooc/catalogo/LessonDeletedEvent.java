package ifpr.edu.br.mooc.catalogo;

/**
 * A aula vai ser excluída. Publicado dentro da transação, antes da exclusão, para que os dados ligados a ela saiam antes.
 */
public record LessonDeletedEvent(Long lessonId) {
}
