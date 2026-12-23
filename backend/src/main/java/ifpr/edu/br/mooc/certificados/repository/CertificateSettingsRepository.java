package ifpr.edu.br.mooc.certificados.repository;

import ifpr.edu.br.mooc.certificados.entity.CertificateSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateSettingsRepository extends JpaRepository<CertificateSettings, Integer> {
}
