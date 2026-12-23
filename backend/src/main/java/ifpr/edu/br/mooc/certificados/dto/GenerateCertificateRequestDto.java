package ifpr.edu.br.mooc.certificados.dto;

import jakarta.validation.constraints.NotNull;

public record GenerateCertificateRequestDto(
        @NotNull(message = "{certificate.enrollmentId.notnull}")
        Long enrollmentId
) {}