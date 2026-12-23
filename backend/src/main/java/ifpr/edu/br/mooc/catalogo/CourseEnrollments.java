package ifpr.edu.br.mooc.catalogo;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * O que o catálogo precisa saber das inscrições. Quem responde é a aprendizagem, para o catálogo não depender dela.
 */
public interface CourseEnrollments {

    /**
     * Inscrições do aluno: o id do curso leva ao id da inscrição.
     */
    Map<Long, Long> findEnrollmentIdsByCourse(Long userId);

    /**
     * Número de inscritos por curso. Cursos sem inscritos não aparecem.
     */
    Map<Long, Long> countByCourse();

    Optional<Progress> findProgress(Long userId, Long courseId);

    boolean isEnrolled(Long userId, Long courseId);

    record Progress(
            Long enrollmentId,
            boolean completed,
            LocalDateTime enrolledAt,
            LocalDateTime completedAt,
            Set<Long> completedLessonIds,
            Set<Long> watchedLessonIds
    ) {}
}
