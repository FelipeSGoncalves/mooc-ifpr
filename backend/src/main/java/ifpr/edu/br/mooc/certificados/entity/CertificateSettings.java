package ifpr.edu.br.mooc.certificados.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Configuração única da emissão de certificados. A linha é criada pela migration V8.
 */
@Entity
@Table(name = "configuracao_certificado")
@Getter
@Setter
@NoArgsConstructor
public class CertificateSettings {

    public static final int SINGLE_ID = 1;

    @Id
    private Integer id;

    @Column(name = "aprovacao_automatica", nullable = false)
    private boolean autoApprove;

    @Column(name = "ativada_em")
    private LocalDateTime enabledAt;

    @Column(name = "desativada_em")
    private LocalDateTime disabledAt;
}
