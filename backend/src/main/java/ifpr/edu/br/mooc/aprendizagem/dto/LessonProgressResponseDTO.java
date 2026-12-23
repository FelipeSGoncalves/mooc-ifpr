package ifpr.edu.br.mooc.aprendizagem.dto;

import ifpr.edu.br.mooc.aprendizagem.entity.LessonProgress;

import java.time.LocalDateTime;

public record LessonProgressResponseDTO(
        Long id,
        Long inscricaoId,
        Long aulaId,
        Boolean concluido,
        Boolean assistida,
        Integer segundosAssistidos,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
    public static LessonProgressResponseDTO fromEntity(LessonProgress lessonProgress) {
        return new LessonProgressResponseDTO(
                lessonProgress.getId(),
                lessonProgress.getEnrollment().getId(),
                lessonProgress.getLesson().getId(),
                lessonProgress.getCompleted(),
                lessonProgress.getWatchedAt() != null,
                lessonProgress.getWatchedSeconds(),
                lessonProgress.getCreatedAt(),
                lessonProgress.getUpdatedAt()
        );
    }
}