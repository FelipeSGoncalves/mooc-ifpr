package ifpr.edu.br.mooc.dto.lessonProgress;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * @param segundosAssistidos total assistido nesta visita à aula, e não só desde o último envio
 * @param duracaoSegundos    duração lida pelo player, usada só se a aula não tiver a duração cadastrada
 */
public record ReqWatchTimeDTO(
        @NotNull @PositiveOrZero
        Integer segundosAssistidos,

        @Positive
        Integer duracaoSegundos
) {}
