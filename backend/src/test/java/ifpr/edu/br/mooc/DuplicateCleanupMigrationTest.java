package ifpr.edu.br.mooc;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Aplica a V8 em um banco que já tem registros repetidos, como o de um servidor em uso.
 */
class DuplicateCleanupMigrationTest extends IntegrationTest {

    @Test
    void v8UneInscricoesRepetidasSemPerderCertificado() {
        jdbc.execute("CREATE DATABASE migracao");
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                POSTGRES.getJdbcUrl().replace("/" + POSTGRES.getDatabaseName(), "/migracao"),
                POSTGRES.getUsername(), POSTGRES.getPassword());
        JdbcTemplate db = new JdbcTemplate(dataSource);

        Flyway.configure().dataSource(dataSource).target("7").load().migrate();
        db.execute("""
                INSERT INTO usuario (id, nome_completo, cpf, data_nascimento, email, senha, tipo_usuario)
                VALUES (1, 'Aluna', '1', '2000-01-01', 'a@a', 'x', 'STUDENT'),
                       (2, 'Aluno', '2', '2000-01-01', 'b@b', 'x', 'STUDENT');
                INSERT INTO inscricao (id, usuario_id, curso_id, concluido)
                VALUES (1, 1, 1, FALSE), (2, 1, 1, TRUE), (3, 1, 1, TRUE), (4, 2, 1, FALSE);
                INSERT INTO progresso_aula (id, inscricao_id, aula_id, concluido)
                VALUES (1, 1, 1, FALSE), (2, 3, 1, TRUE), (3, 1, 2, TRUE), (4, 4, 1, FALSE);
                INSERT INTO solicitacao_certificado (id, inscricao_id, status)
                VALUES ('pendente', 2, 'analise'), ('aprovada', 3, 'aprovado');
                INSERT INTO certificado (id, inscricao_id, nome_aluno, cpf_aluno, nome_curso, carga_horaria,
                                         nome_campus, data_conclusao, hash_documento, assinatura_digital)
                VALUES ('codigo', 3, 'Aluna', '1', 'Curso', '40', 'Campus', NOW(), 'h', 'a');
                """);

        Flyway.configure().dataSource(dataSource).load().migrate();

        assertEquals(List.of(3L, 4L), db.queryForList("SELECT id FROM inscricao ORDER BY id", Long.class));
        assertEquals(List.of(2L, 3L, 4L), db.queryForList("SELECT id FROM progresso_aula ORDER BY id", Long.class));
        assertEquals(List.of(2L, 3L), db.queryForList(
                "SELECT id FROM progresso_aula WHERE assistida_em IS NOT NULL ORDER BY id", Long.class));
        assertEquals(List.of("aprovada"), db.queryForList("SELECT id FROM solicitacao_certificado", String.class));
        assertEquals(3L, db.queryForObject("SELECT inscricao_id FROM certificado WHERE id = 'codigo'", Long.class));
    }
}
