package ifpr.edu.br.mooc.certificados.service;

import ifpr.edu.br.mooc.aprendizagem.CourseCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class CourseCompletedListener {

    private final CertificateRequestService certificateRequestService;

    /**
     * Roda na mesma transação da conclusão: se a solicitação falhar, a conclusão também é desfeita.
     */
    @EventListener
    void openCertificateRequest(CourseCompletedEvent event) {
        certificateRequestService.createCertificateRequest(event.enrollmentId());
    }
}
