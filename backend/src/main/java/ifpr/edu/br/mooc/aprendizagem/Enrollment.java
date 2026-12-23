package ifpr.edu.br.mooc.aprendizagem;

import ifpr.edu.br.mooc.catalogo.Course;
import ifpr.edu.br.mooc.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "inscricao")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"user", "course"})
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "curso_id", nullable = false)
    private Long courseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", insertable = false, updatable = false)
    private Course course;

    @Column(name = "concluido", nullable = false)
    @Builder.Default
    private Boolean completed = false;

    @Column(name = "data_conclusao")
    private LocalDateTime completedAt;

    @Column(name = "data_inscricao", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;
}