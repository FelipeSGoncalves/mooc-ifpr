package ifpr.edu.br.mooc.certificados.dto;

import jakarta.validation.constraints.NotNull;

public record AutoApproveUpdateDto(
        @NotNull(message = "{autoApprove.enabled.notnull}")
        Boolean enabled
) {}