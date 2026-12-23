package ifpr.edu.br.mooc.certificados.controller.impl;

import ifpr.edu.br.mooc.certificados.controller.CompletedCoursesController;
import ifpr.edu.br.mooc.certificados.dto.CompletedCoursesResDto;
import ifpr.edu.br.mooc.certificados.entity.CertificateRequestStatus;
import ifpr.edu.br.mooc.certificados.repository.CompletedCoursesSpecification;
import ifpr.edu.br.mooc.certificados.service.CompletedCoursesService;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class CompletedCoursesControllerImpl implements CompletedCoursesController {

    private final CompletedCoursesService completedCoursesService;
    private final CurrentUserService currentUserService;

    @Override
    @GetMapping("/courses-with-certificate-status")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<PageResponse<CompletedCoursesResDto>> getCoursesWithCertificateStatus(
            @RequestParam(value = "nome", required = false) String courseName,
            @RequestParam(value = "knowledgeAreaId", required = false) Long knowledgeAreaId,
            @RequestParam(value = "campusId", required = false) Long campusId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "8") Integer size,
            @RequestParam(value = "direction", defaultValue = "desc") String direction
    ) {
        var sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        var pageable = PageRequest.of(page, size, Sort.by(sortDirection, "completedAt"));

        Long userId = currentUserService.getCurrentUserId();

        CertificateRequestStatus certificateStatus = null;
        if (status != null && !status.isEmpty()) {
            try {
                certificateStatus = CertificateRequestStatus.fromCode(status);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Status de certificado inválido: " + status);
            }
        }

        var spec = new CompletedCoursesSpecification(
                userId,
                courseName,
                knowledgeAreaId,
                campusId,
                certificateStatus
        );

        var response = completedCoursesService.getCoursesWithCertificateStatus(spec, pageable);
        return ResponseEntity.ok(response);
    }
}
