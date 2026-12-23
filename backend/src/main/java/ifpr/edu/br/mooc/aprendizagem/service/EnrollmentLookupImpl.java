package ifpr.edu.br.mooc.aprendizagem.service;

import ifpr.edu.br.mooc.aprendizagem.Enrollment;
import ifpr.edu.br.mooc.aprendizagem.EnrollmentLookup;
import ifpr.edu.br.mooc.aprendizagem.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class EnrollmentLookupImpl implements EnrollmentLookup {

    private final EnrollmentRepository enrollmentRepository;

    @Override
    public Optional<Enrollment> findById(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId);
    }

    @Override
    public Page<Enrollment> findAll(Specification<Enrollment> spec, Pageable pageable) {
        return enrollmentRepository.findAll(spec, pageable);
    }
}
