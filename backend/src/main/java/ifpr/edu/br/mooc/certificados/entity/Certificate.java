package ifpr.edu.br.mooc.certificados.entity;

import ifpr.edu.br.mooc.aprendizagem.Enrollment;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "certificado")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = "enrollment")
public class Certificate {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "inscricao_id", nullable = false)
    private Long enrollmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscricao_id", insertable = false, updatable = false)
    private Enrollment enrollment;

    @Column(name = "nome_aluno", nullable = false)
    private String studentName;

    @Column(name = "cpf_aluno", nullable = false, length = 11)
    private String studentCpf;

    @Column(name = "nome_curso", nullable = false)
    private String courseName;

    @Column(name = "carga_horaria", nullable = false, columnDefinition = "TEXT")
    private String workload;

    @Column(name = "nome_campus")
    private String campusName;

    @Column(name = "data_conclusao", nullable = false)
    private LocalDateTime completionDate;

    @Column(name = "hash_documento", nullable = false, length = 500)
    private String documentHash;

    @Column(name = "assinatura_digital", nullable = false, length = 500)
    private String digitalSignature;

    @Column(name = "criado_em", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
    }
}