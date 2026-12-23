package ifpr.edu.br.mooc.aprendizagem.service;

import ifpr.edu.br.mooc.aprendizagem.CourseCompletedEvent;
import ifpr.edu.br.mooc.aprendizagem.Enrollment;
import ifpr.edu.br.mooc.aprendizagem.dto.LessonProgressResponseDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.ReqLessonProgressDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.ReqWatchTimeDTO;
import ifpr.edu.br.mooc.aprendizagem.entity.LessonProgress;
import ifpr.edu.br.mooc.aprendizagem.exception.LessonNotBelongsToCourseException;
import ifpr.edu.br.mooc.aprendizagem.repository.EnrollmentRepository;
import ifpr.edu.br.mooc.aprendizagem.repository.LessonProgressRepository;
import ifpr.edu.br.mooc.entity.Lesson;
import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.exceptions.base.ForbiddenException;
import ifpr.edu.br.mooc.exceptions.base.NotFoundException;
import ifpr.edu.br.mooc.repository.LessonRepository;
import ifpr.edu.br.mooc.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LessonProgressService {

    private static final double REQUIRED_RATIO = 0.8;
    private static final int MAX_PLAYBACK_RATE = 2;
    private static final Duration MAX_REPORT_INTERVAL = Duration.ofMinutes(5);

    private final CurrentUserService currentUserService;
    private final LessonProgressRepository lessonProgressRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository lessonRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Marca ou desmarca a aula como concluída. Só marca se o aluno já assistiu ao mínimo do vídeo.
     */
    @Transactional
    public LessonProgressResponseDTO lessonProgress(
            Long enrollmentId,
            Long lessonId,
            ReqLessonProgressDTO dto
    ) {
        LessonProgress progress = loadProgress(enrollmentId, lessonId);

        if (dto.concluido() && progress.getWatchedAt() == null) {
            throw new BadRequestException("Assista a pelo menos 80% do vídeo para concluir a aula.");
        }

        return save(progress, dto.concluido());
    }

    /**
     * Registra o tempo assistido e conclui a aula quando o aluno atinge o mínimo pela primeira vez.
     */
    @Transactional
    public LessonProgressResponseDTO registerWatchTime(Long enrollmentId, Long lessonId, ReqWatchTimeDTO dto) {
        LessonProgress progress = loadProgress(enrollmentId, lessonId);
        LocalDateTime now = LocalDateTime.now();

        int reported = dto.segundosAssistidos() - progress.getWatchedSeconds();
        int credited = Math.max(0, Math.min(reported, maxCredit(progress.getLastReportAt(), now)));
        progress.setWatchedSeconds(progress.getWatchedSeconds() + credited);
        progress.setLastReportAt(now);

        Integer duration = Optional.ofNullable(progress.getLesson().getDurationSeconds()).orElse(dto.duracaoSegundos());
        boolean reachedMinimum = progress.getWatchedAt() == null
                && duration != null
                && progress.getWatchedSeconds() >= duration * REQUIRED_RATIO;

        if (reachedMinimum) {
            progress.setWatchedAt(now);
        }
        return save(progress, progress.getCompleted() || reachedMinimum);
    }

    /**
     * O aluno não pode ter assistido mais do que o tempo que passou desde o último envio, na velocidade máxima do player.
     */
    private int maxCredit(LocalDateTime lastReportAt, LocalDateTime now) {
        if (lastReportAt == null) {
            return 0;
        }
        Duration elapsed = Duration.between(lastReportAt, now);
        Duration considered = elapsed.compareTo(MAX_REPORT_INTERVAL) > 0 ? MAX_REPORT_INTERVAL : elapsed;
        return (int) (Math.max(0, considered.toMillis()) * MAX_PLAYBACK_RATE / 1000);
    }

    private LessonProgress loadProgress(Long enrollmentId, Long lessonId) {
        Enrollment enrollment = enrollmentRepository.findByIdForUpdate(enrollmentId)
                .orElseThrow(() -> new NotFoundException("Inscrição não encontrada"));

        if (!Objects.equals(enrollment.getUserId(), currentUserService.getCurrentUserId())) {
            throw new ForbiddenException("Você não tem permissão para acessar esta inscrição.");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new NotFoundException("Aula não encontrada"));

        if (!Objects.equals(lesson.getCourseId(), enrollment.getCourseId())) {
            throw new LessonNotBelongsToCourseException(lessonId, lesson.getCourseId());
        }

        return lessonProgressRepository.findByEnrollmentIdAndLessonId(enrollmentId, lessonId)
                .orElseGet(() -> {
                    LessonProgress progress = new LessonProgress();
                    progress.setEnrollmentId(enrollment.getId());
                    progress.setEnrollment(enrollment);
                    progress.setLessonId(lesson.getId());
                    progress.setLesson(lesson);
                    return progress;
                });
    }

    private LessonProgressResponseDTO save(LessonProgress progress, boolean completed) {
        boolean completedNow = completed && !progress.getCompleted();
        progress.setCompleted(completed);
        LessonProgress saved = lessonProgressRepository.save(progress);

        if (completedNow) {
            completeEnrollmentIfFinished(progress.getEnrollment());
        }
        return LessonProgressResponseDTO.fromEntity(saved);
    }

    /**
     * A conclusão é gravada uma vez só: aulas adicionadas ou desmarcadas depois não a desfazem (RN15 e RN17).
     */
    private void completeEnrollmentIfFinished(Enrollment enrollment) {
        if (enrollment.getCompleted() || !enrollmentRepository.isEnrollmentCompleted(enrollment.getId())) {
            return;
        }

        enrollment.setCompleted(true);
        enrollment.setCompletedAt(LocalDateTime.now());
        enrollmentRepository.save(enrollment);
        eventPublisher.publishEvent(new CourseCompletedEvent(enrollment.getId()));
        log.info("Enrollment {} completed", enrollment.getId());
    }
}
