package ifpr.edu.br.mooc.aprendizagem.repository;

import jakarta.persistence.LockModeType;
import ifpr.edu.br.mooc.aprendizagem.Enrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long>, JpaSpecificationExecutor<Enrollment> {

    /**
     * Verifica se já existe uma matrícula para o usuário e curso especificados
     * @param userId ID do usuário
     * @param courseId ID do curso
     * @return true se existe, false caso contrário
     */
    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    /**
     * Trava a inscrição até o fim da transação, para que envios de progresso simultâneos sejam tratados um de cada vez
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Enrollment e WHERE e.id = :id")
    Optional<Enrollment> findByIdForUpdate(@Param("id") Long id);

    List<Enrollment> findByUserId(Long userId);

    @Query("SELECT e.courseId AS courseId, COUNT(e) AS total FROM Enrollment e GROUP BY e.courseId")
    List<CourseCount> countByCourse();

    interface CourseCount {
        Long getCourseId();
        Long getTotal();
    }

    @EntityGraph(attributePaths = {"course", "course.campus", "course.knowledgeArea"})
    Page<Enrollment> findAll(Specification<Enrollment> spec, Pageable pageable);

    @Query("SELECT e FROM Enrollment e WHERE e.userId = :userId AND e.courseId = :courseId")
    Optional<Enrollment> findByUserIdAndCourseId(
            @Param("userId") Long userId,
            @Param("courseId") Long courseId
    );

    @Query("""
        SELECT CASE WHEN COUNT(l) = COUNT(lp) AND COUNT(l) > 0 
                    THEN true 
                    ELSE false 
               END
        FROM Lesson l
        LEFT JOIN LessonProgress lp 
            ON lp.lessonId = l.id 
            AND lp.enrollmentId = :enrollmentId 
            AND lp.completed = true
        WHERE l.courseId = (
            SELECT e.courseId FROM Enrollment e WHERE e.id = :enrollmentId
        )
        """)
    Boolean isEnrollmentCompleted(@Param("enrollmentId") Long enrollmentId);
}
