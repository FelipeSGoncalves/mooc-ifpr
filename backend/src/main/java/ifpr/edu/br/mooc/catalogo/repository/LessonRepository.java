package ifpr.edu.br.mooc.catalogo.repository;

import ifpr.edu.br.mooc.catalogo.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @Query("SELECT MAX(l.lessonOrder) FROM Lesson l WHERE l.courseId = :courseId")
    Optional<Integer> findMaxLessonOrderByCourseId(@Param("courseId") Long courseId);

    List<Lesson> findByCourseIdOrderByLessonOrderAsc(Long courseId);

    @Modifying
    @Query("UPDATE Lesson l SET l.lessonOrder = l.lessonOrder - 1 WHERE l.courseId = :courseId AND l.lessonOrder > :deletedOrder")
    void decrementLessonOrdersAfter(@Param("courseId") Long courseId, @Param("deletedOrder") Integer deletedOrder);

}