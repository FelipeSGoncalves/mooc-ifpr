package ifpr.edu.br.mooc.certificados.repository;

import ifpr.edu.br.mooc.certificados.entity.CertificateRequest;
import ifpr.edu.br.mooc.certificados.entity.CertificateRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface CertificateRequestRepository extends JpaRepository<CertificateRequest, String>, JpaSpecificationExecutor<CertificateRequest> {

    boolean existsByEnrollmentId(Long enrollmentId);

    Optional<CertificateRequest> findByEnrollmentId(Long enrollmentId);

    long countByStatus(CertificateRequestStatus status);

    List<CertificateRequest> findByStatus(CertificateRequestStatus status);
}