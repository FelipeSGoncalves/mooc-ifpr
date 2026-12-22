package ifpr.edu.br.mooc.repository;

import ifpr.edu.br.mooc.entity.PasswordReset;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface PasswordResetRepository extends JpaRepository<PasswordReset, Long> {

    /**
     * Grava o pedido do usuário. Se já houver um, o link anterior deixa de valer.
     */
    @Modifying
    @Transactional
    @Query(nativeQuery = true, value = """
            INSERT INTO recuperacao_senha (usuario_id, token_hash, expira_em)
            VALUES (:userId, :tokenHash, :expiresAt)
            ON CONFLICT (usuario_id) DO UPDATE
            SET token_hash = EXCLUDED.token_hash, expira_em = EXCLUDED.expira_em
            """)
    void replace(Long userId, String tokenHash, Instant expiresAt);

    /**
     * Trava a linha para que o mesmo link não seja usado duas vezes ao mesmo tempo.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordReset> findByTokenHash(String tokenHash);
}
