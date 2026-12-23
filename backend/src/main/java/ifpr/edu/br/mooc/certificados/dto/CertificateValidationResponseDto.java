package ifpr.edu.br.mooc.certificados.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CertificateValidationResponseDto(
        Boolean isValid,
        String message,
        
        // Dados do certificado (apenas se válido)
        String studentName,
        String studentCpf,
        String courseName,
        String workload,
        String campusName,
        LocalDateTime completionDate
) {
    // Construtor para certificado válido
    public static CertificateValidationResponseDto valid(
            String studentName,
            String studentCpf,
            String courseName,
            String workload,
            String campusName,
            LocalDateTime completionDate
    ) {
        return new CertificateValidationResponseDto(
                true,
                "Certificado válido e autêntico",
                studentName,
                maskCpf(studentCpf),
                courseName,
                workload,
                campusName,
                completionDate
        );
    }

    // A verificação é pública: mostra só o suficiente para conferir com o documento
    private static String maskCpf(String cpf) {
        String digits = cpf == null ? "" : cpf.replaceAll("\\D", "");
        if (digits.length() != 11) {
            return "***.***.***-**";
        }
        return "***.%s.%s-**".formatted(digits.substring(3, 6), digits.substring(6, 9));
    }

    // Construtor para certificado inválido
    public static CertificateValidationResponseDto invalid(String message) {
        return new CertificateValidationResponseDto(
                false,
                message,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }
}