package ifpr.edu.br.mooc.catalogo;

import java.util.Optional;

/**
 * Consulta aos cursos e aulas para os outros módulos. Só o catálogo altera um curso.
 */
public interface CourseLookup {

    Optional<Course> findCourse(Long courseId);

    Optional<Lesson> findLesson(Long lessonId);

    /**
     * Endereço da foto do curso, ou nulo se ele não tiver foto.
     */
    String findThumbnailUrl(Course course);
}
