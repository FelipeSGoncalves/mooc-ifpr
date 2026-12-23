package ifpr.edu.br.mooc.catalogo.service;

import ifpr.edu.br.mooc.catalogo.Course;
import ifpr.edu.br.mooc.catalogo.CourseLookup;
import ifpr.edu.br.mooc.catalogo.Lesson;
import ifpr.edu.br.mooc.catalogo.repository.CourseRepository;
import ifpr.edu.br.mooc.catalogo.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class CourseLookupImpl implements CourseLookup {

    private final CourseService courseService;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;

    @Override
    public Optional<Course> findCourse(Long courseId) {
        return courseRepository.findById(courseId);
    }

    @Override
    public Optional<Lesson> findLesson(Long lessonId) {
        return lessonRepository.findById(lessonId);
    }

    @Override
    public String findThumbnailUrl(Course course) {
        return course.getThumbnail() != null ? courseService.generateThumbnailUrl(course.getId()) : null;
    }
}
