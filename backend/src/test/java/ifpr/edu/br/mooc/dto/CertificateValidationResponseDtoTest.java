package ifpr.edu.br.mooc.dto;

import ifpr.edu.br.mooc.dto.certificate.CertificateValidationResponseDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CertificateValidationResponseDtoTest {

    @Test
    void mascaraOCpfNaVerificacaoPublica() {
        assertEquals("***.456.789-**", validate("12345678901"));
        assertEquals("***.***.***-**", validate("123"));
    }

    private String validate(String cpf) {
        return CertificateValidationResponseDto.valid("Aluno", cpf, "Curso", "40", "Campus", null).studentCpf();
    }
}
