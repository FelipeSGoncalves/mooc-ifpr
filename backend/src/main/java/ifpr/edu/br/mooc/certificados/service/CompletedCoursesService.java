package ifpr.edu.br.mooc.certificados.service;

import ifpr.edu.br.mooc.certificados.dto.CompletedCoursesResDto;
import ifpr.edu.br.mooc.certificados.entity.CertificateRequest;
import ifpr.edu.br.mooc.certificados.mapper.CompletedCoursesMapper;
import ifpr.edu.br.mooc.certificados.repository.CertificateRequestRepository;
import ifpr.edu.br.mooc.certificados.repository.CompletedCoursesSpecification;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.entity.Enrollment;
import ifpr.edu.br.mooc.repository.EnrollmentRepository;
import ifpr.edu.br.mooc.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompletedCoursesService {

    private final CourseService courseService;
    private final EnrollmentRepository enrollmentRepository;
    private final CertificateRequestRepository certificateRequestRepository;
    private final CompletedCoursesMapper mapper;

    @Transactional(readOnly = true)
    public PageResponse<CompletedCoursesResDto> getCoursesWithCertificateStatus(
            CompletedCoursesSpecification spec,
            Pageable pageable
    ) {
        Page<Enrollment> enrollments = enrollmentRepository.findAll(spec, pageable);

        Page<CompletedCoursesResDto> completedCoursesPage = enrollments.map(enrollment -> {
            // Busca a solicitação de certificado
            CertificateRequest certificateRequest = certificateRequestRepository
                    .findByEnrollmentId(enrollment.getId())
                    .orElse(null);

            // Extrai informações do certificado
            String certificateStatus = certificateRequest != null
                    ? certificateRequest.getStatus().getCode()
                    : null;
            String certificateStatusDescription = certificateRequest != null
                    ? certificateRequest.getStatus().getDescription()
                    : null;
            String certificateRequestId = certificateRequest != null
                    ? certificateRequest.getId()
                    : null;

            // Gera URL da thumbnail
            String thumbnailUrl = enrollment.getCourse().getThumbnail() != null
                    ? courseService.generateThumbnailUrl(enrollment.getCourse().getId())
                    : null;

            return mapper.toCompletedCoursesResDto(
                    enrollment,
                    certificateStatus,
                    certificateStatusDescription,
                    certificateRequestId,
                    thumbnailUrl
            );
        });

        return new PageResponse<>(completedCoursesPage);
    }
}
