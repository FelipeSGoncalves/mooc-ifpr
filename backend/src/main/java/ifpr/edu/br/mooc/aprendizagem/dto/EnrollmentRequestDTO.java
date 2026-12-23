package ifpr.edu.br.mooc.aprendizagem.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequestDTO(
        @NotNull(message = "{enrollment.courseId.notnull}")
        Long cursoId
) {}