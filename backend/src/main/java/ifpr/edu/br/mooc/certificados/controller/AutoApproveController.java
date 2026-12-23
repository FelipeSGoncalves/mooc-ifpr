package ifpr.edu.br.mooc.certificados.controller;

import ifpr.edu.br.mooc.certificados.dto.AutoApproveResponseDto;
import ifpr.edu.br.mooc.certificados.dto.AutoApproveUpdateDto;
import org.springframework.http.ResponseEntity;

public interface AutoApproveController {

    ResponseEntity<AutoApproveResponseDto> getAutoApproveStatus();

    ResponseEntity<AutoApproveResponseDto> updateAutoApproveStatus(AutoApproveUpdateDto dto);
}