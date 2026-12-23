package ifpr.edu.br.mooc.aprendizagem;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;

/**
 * Consulta às inscrições para os outros módulos. Só a aprendizagem altera uma inscrição.
 */
public interface EnrollmentLookup {

    Optional<Enrollment> findById(Long enrollmentId);

    Page<Enrollment> findAll(Specification<Enrollment> spec, Pageable pageable);
}
