package ifpr.edu.br.mooc.certificados.controller;

import ifpr.edu.br.mooc.certificados.dto.CompletedCoursesResDto;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import org.springframework.http.ResponseEntity;

public interface CompletedCoursesController {

    ResponseEntity<PageResponse<CompletedCoursesResDto>> getCoursesWithCertificateStatus(
            String courseName,
            Long knowledgeAreaId,
            Long campusId,
            String status,
            Integer page,
            Integer size,
            String direction
    );
}
