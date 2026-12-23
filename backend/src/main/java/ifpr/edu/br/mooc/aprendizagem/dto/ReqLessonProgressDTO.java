package ifpr.edu.br.mooc.aprendizagem.dto;

import jakarta.validation.constraints.NotNull;

public record ReqLessonProgressDTO(
        @NotNull(message = "{lessonProgress.completed.notnull}")
        boolean concluido
) {}