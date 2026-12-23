package ifpr.edu.br.mooc.certificados.controller;

import ifpr.edu.br.mooc.certificados.dto.CertificateValidationResponseDto;
import ifpr.edu.br.mooc.certificados.dto.GenerateCertificateRequestDto;
import ifpr.edu.br.mooc.certificados.dto.ValidateCertificateByCodeRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface CertificateController {

    ResponseEntity<byte[]> generateOrDownloadCertificate(GenerateCertificateRequestDto dto);

    ResponseEntity<CertificateValidationResponseDto> validateByCode(ValidateCertificateByCodeRequestDto dto);

    ResponseEntity<CertificateValidationResponseDto> validateByCode(String dto);

    ResponseEntity<CertificateValidationResponseDto> validateByPdf(MultipartFile file);

}