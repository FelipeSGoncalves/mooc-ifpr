package ifpr.edu.br.mooc.catalogo.service;

import ifpr.edu.br.mooc.catalogo.Course;
import ifpr.edu.br.mooc.catalogo.CourseEnrollments;
import ifpr.edu.br.mooc.catalogo.Lesson;
import ifpr.edu.br.mooc.catalogo.dto.*;
import ifpr.edu.br.mooc.catalogo.mapper.CourseMapper;
import ifpr.edu.br.mooc.catalogo.mapper.LessonMapper;
import ifpr.edu.br.mooc.catalogo.repository.*;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.exceptions.base.NotFoundException;
import ifpr.edu.br.mooc.exceptions.base.UnauthorizedException;
import ifpr.edu.br.mooc.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CurrentUserService currentUserService;
    private final CourseRepository courseRepository;
    private final KnowledgeAreaRepository knowledgeAreaRepository;
    private final CampusRepository campusRepository;
    private final CourseEnrollments courseEnrollments;
    private final LocalFileStorageService fileStorageService;
    private final CourseMapper mapper;
    private final LessonMapper lessonMapper;

    @Value("${server.base-url:http://localhost:8080}")
    private String baseUrl;

    @Transactional
    public CourseDetailResDto createCourse(CourseCreateReqDto dto) {
        if (!knowledgeAreaRepository.existsByIdAndVisibleTrue(dto.areaConhecimentoId()))
            throw new NotFoundException("Área de conhecimento não encontrada.");

        if (dto.campusId() != null && !campusRepository.existsByIdAndVisibleTrue(dto.campusId()))
            throw new NotFoundException("Campus não encontrado.");

        Course course = mapper.toCourse(dto);
        course.setVisible(false);
        course.setThumbnail(null);

        var savedCourse = courseRepository.save(course);

        return mapper.toCourseDetailResDto(savedCourse, null);
    }

    @Transactional
    public CourseThumbnailResDto uploadThumbnail(Long courseId, MultipartFile thumbnail) {
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new NotFoundException("Curso não encontrado."));

        // Deleta thumbnail antiga se existir
        if (course.getThumbnail() != null) {
            fileStorageService.deleteCourseThumbnail(course.getThumbnail());
        }

        // Salva nova thumbnail
        String thumbnailPath = fileStorageService.saveCourseThumbnail(thumbnail, courseId);
        course.setThumbnail(thumbnailPath);
        courseRepository.save(course);

        String thumbnailUrl = generateThumbnailUrl(courseId);

        return new CourseThumbnailResDto(courseId, thumbnailUrl);
    }

    @Transactional
    public CourseDetailResDto updateCourse(Long id, CourseUpdateReqDto dto) {
        Course course = courseRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Curso não encontrado."));

        if (!Objects.equals(course.getKnowledgeAreaId(), dto.areaConhecimentoId()) && !knowledgeAreaRepository.existsByIdAndVisibleTrue(dto.areaConhecimentoId()))
            throw new NotFoundException("Área de conhecimento não encontrada");

        if (dto.campusId() != null && !Objects.equals(course.getCampusId(), dto.campusId()) && !campusRepository.existsByIdAndVisibleTrue(dto.campusId()))
            throw new NotFoundException("Campus não encontrado");

        mapper.updateCourse(course, dto);

        var savedCourse = courseRepository.save(course);
        String thumbnailUrl = savedCourse.getThumbnail() != null ? generateThumbnailUrl(id) : null;

        return mapper.toCourseDetailResDto(savedCourse, thumbnailUrl);
    }

    @Transactional
    public CourseDetailResDto updateCourseActiveStatus(Long id, boolean active) {
        Course course = courseRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Curso não encontrado."));

        course.setVisible(active);

        var savedCourse = courseRepository.save(course);
        String thumbnailUrl = savedCourse.getThumbnail() != null ? generateThumbnailUrl(id) : null;

        return mapper.toCourseDetailResDto(savedCourse, thumbnailUrl);
    }

    @Transactional(readOnly = true)
    public CourseWithLessonsResDto getByIdWithLessons(Long id) {
        Course course = courseRepository.findByIdWithLessons(id).orElseThrow(
                () -> new NotFoundException("Curso não encontrado."));

        // Validar acesso ao curso invisível
        validateCourseAccess(course);

        // Buscar informações de inscrição (se o usuário estiver logado)
        Optional<CourseEnrollments.Progress> progress = getProgress(id);
        Set<Long> completedLessonIds = progress.map(CourseEnrollments.Progress::completedLessonIds).orElse(Set.of());
        Set<Long> watchedLessonIds = progress.map(CourseEnrollments.Progress::watchedLessonIds).orElse(Set.of());

        List<CourseWithLessonsResDto.LessonListResDto> lessonDtos = course.getLessons().stream()
                .sorted(Comparator.comparing(Lesson::getLessonOrder))
                .map(lesson -> new CourseWithLessonsResDto.LessonListResDto(
                        lesson.getId(),
                        lesson.getTitle(),
                        lesson.getLessonOrder(),
                        lesson.getDurationSeconds(),
                        completedLessonIds.contains(lesson.getId()),
                        watchedLessonIds.contains(lesson.getId())
                ))
                .toList();

        CourseWithLessonsResDto.InscricaoInfoDto enrollmentInfo = progress
                .map(info -> toEnrollmentInfo(info, lessonDtos.size()))
                .orElse(null);

        // Gera URL da thumbnail se existir
        String thumbnailUrl = course.getThumbnail() != null ? generateThumbnailUrl(id) : null;

        return mapper.toCourseWithLessonsResDto(course, lessonDtos, enrollmentInfo, thumbnailUrl);
    }

    @Transactional(readOnly = true)
    public PageResponse<CourseListResDto> getCourses(
            String name,
            Boolean visible,
            Long knowledgeAreaId,
            Long campusId,
            Boolean enrolled,
            boolean isAdmin,
            Long userId,
            Pageable pageable
    ) {
        Map<Long, Long> enrollmentsByCourseId = userId != null
                ? courseEnrollments.findEnrollmentIdsByCourse(userId)
                : Map.of();
        var spec = new CourseSpecification(name, visible, knowledgeAreaId, campusId, enrolled, isAdmin,
                userId != null ? enrollmentsByCourseId.keySet() : null);
        Page<Course> coursesPage;

        // Verificar se a ordenação é por popularidade
        boolean sortByPopularity = pageable.getSort().stream()
                .anyMatch(order -> "popularity".equals(order.getProperty()));

        if (sortByPopularity) {
            // Sem login, o filtro de inscrição não encontra nada nesta ordenação
            coursesPage = enrolled != null && userId == null
                    ? Page.empty(pageable)
                    : findByPopularity(spec, pageable);
        } else {
            coursesPage = courseRepository.findAll(spec, pageable);
        }

        List<CourseListResDto> content = coursesPage.getContent().stream()
                .map(course -> {
                    String thumbnailUrl = course.getThumbnail() != null ? generateThumbnailUrl(course.getId()) : null;
                    return mapper.toCourseListResDto(course, enrollmentsByCourseId, thumbnailUrl);
                })
                .toList();

        return new PageResponse<>(
                content,
                coursesPage.getNumber(),
                coursesPage.getSize(),
                coursesPage.getTotalElements(),
                coursesPage.getTotalPages(),
                coursesPage.isFirst(),
                coursesPage.isLast()
        );
    }

    /**
     * O número de inscritos vem da aprendizagem, então a ordenação é feita aqui, e não no banco.
     */
    private Page<Course> findByPopularity(CourseSpecification spec, Pageable pageable) {
        Map<Long, Long> enrollmentCounts = courseEnrollments.countByCourse();
        Comparator<Course> byPopularity = Comparator.comparing(course -> enrollmentCounts.getOrDefault(course.getId(), 0L));
        if (pageable.getSort().getOrderFor("popularity").isDescending()) {
            byPopularity = byPopularity.reversed();
        }

        List<Course> courses = courseRepository.findAll(spec).stream()
                .sorted(byPopularity.thenComparing(Course::getId))
                .toList();
        List<Course> page = courses.stream().skip(pageable.getOffset()).limit(pageable.getPageSize()).toList();
        return new PageImpl<>(page, pageable, courses.size());
    }

    public Resource getThumbnail(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new NotFoundException("Curso não encontrado."));

        if (course.getThumbnail() == null || course.getThumbnail().isBlank()) {
            throw new NotFoundException("Curso não possui thumbnail.");
        }

        return fileStorageService.loadCourseThumbnail(course.getThumbnail());
    }

    /**
     * Valida se o usuário tem permissão para acessar um curso invisível
     */
    private void validateCourseAccess(Course course) {
        // Se o curso está visível, qualquer um pode acessar
        if (course.getVisible()) {
            return;
        }

        // Curso invisível - verificar permissões
        try {
            Long userId = currentUserService.getCurrentUserId();

            // Verificar se é admin
            if (currentUserService.isCurrentUserAdmin()) {
                log.info("Admin user accessing invisible course: {}", course.getId());
                return;
            }

            // Verificar se o aluno está inscrito no curso
            if (!courseEnrollments.isEnrolled(userId, course.getId())) {
                // Usuário logado mas não inscrito em curso invisível
                throw new NotFoundException("Curso não encontrado.");
            }

            log.info("Enrolled student accessing invisible course: {}", course.getId());

        } catch (UnauthorizedException e) {
            // Usuário não logado tentando acessar curso invisível
            throw new NotFoundException("Curso não encontrado.");
        }
    }

    private Optional<CourseEnrollments.Progress> getProgress(Long courseId) {
        try {
            return courseEnrollments.findProgress(currentUserService.getCurrentUserId(), courseId);
        } catch (Exception e) {
            // Usuário não logado ou erro ao buscar
            return Optional.empty();
        }
    }

    private CourseWithLessonsResDto.InscricaoInfoDto toEnrollmentInfo(
            CourseEnrollments.Progress progress,
            int totalLessons
    ) {
        return new CourseWithLessonsResDto.InscricaoInfoDto(
                progress.enrollmentId(),
                true,
                progress.completed(),
                progress.enrolledAt(),
                progress.completedAt(),
                totalLessons,
                progress.completedLessonIds().size()
        );
    }

    /**
     * Gera URL da thumbnail com parâmetro de versão para invalidar cache do navegador
     * O parâmetro v é baseado no timestamp de última atualização do curso
     */
    public String generateThumbnailUrl(Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null || course.getUpdatedAt() == null) {
            return String.format("%s/mooc/courses/%d/thumbnail", baseUrl, courseId);
        }

        // Usa o timestamp de atualização para invalidar cache
        // Sempre que o curso for atualizado (incluindo upload de nova thumbnail), a URL muda
        long version = course.getUpdatedAt().toEpochSecond(java.time.ZoneOffset.UTC);
        return String.format("%s/mooc/courses/%d/thumbnail?v=%d", baseUrl, courseId, version);
    }
}