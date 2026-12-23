package ifpr.edu.br.mooc.catalogo.dto;

import jakarta.validation.constraints.NotNull;

public record CoursePatchVisibleDto(
        @NotNull(message = "{course.visible.notnull}")
        Boolean visivel
) {}