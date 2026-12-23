package ifpr.edu.br.mooc.aprendizagem.service;

import ifpr.edu.br.mooc.aprendizagem.Enrollment;
import ifpr.edu.br.mooc.aprendizagem.entity.LessonProgress;
import ifpr.edu.br.mooc.aprendizagem.repository.EnrollmentRepository;
import ifpr.edu.br.mooc.aprendizagem.repository.EnrollmentRepository.CourseCount;
import ifpr.edu.br.mooc.aprendizagem.repository.LessonProgressRepository;
import ifpr.edu.br.mooc.catalogo.CourseEnrollments;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class CourseEnrollmentsImpl implements CourseEnrollments {

    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;

    @Override
    public Map<Long, Long> findEnrollmentIdsByCourse(Long userId) {
        return enrollmentRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(Enrollment::getCourseId, Enrollment::getId));
    }

    @Override
    public boolean isEnrolled(Long userId, Long courseId) {
        return enrollmentRepository.existsByUserIdAndCourseId(userId, courseId);
    }

    @Override
    public Map<Long, Long> countByCourse() {
        return enrollmentRepository.countByCourse().stream()
                .collect(Collectors.toMap(CourseCount::getCourseId, CourseCount::getTotal));
    }

    @Override
    public Optional<Progress> findProgress(Long userId, Long courseId) {
        return enrollmentRepository.findByUserIdAndCourseId(userId, courseId).map(this::toProgress);
    }

    private Progress toProgress(Enrollment enrollment) {
        List<LessonProgress> lessons = lessonProgressRepository.findByEnrollmentId(enrollment.getId());
        return new Progress(
                enrollment.getId(),
                enrollment.getCompleted(),
                enrollment.getCreatedAt(),
                enrollment.getCompletedAt(),
                lessonIds(lessons, LessonProgress::getCompleted),
                lessonIds(lessons, lesson -> lesson.getWatchedAt() != null)
        );
    }

    private Set<Long> lessonIds(List<LessonProgress> lessons, Predicate<LessonProgress> filter) {
        return lessons.stream().filter(filter).map(LessonProgress::getLessonId).collect(Collectors.toSet());
    }
}
