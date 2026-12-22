package ifpr.edu.br.mooc.config;

import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import ifpr.edu.br.mooc.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DataSeederTest {

    private static final String TEST_STUDENT = "estudante@grallia.local";
    private static final String OLD_TEST_STUDENT = "estudante@mooc.ifpr.edu.br";

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private final DataSeeder seeder = new DataSeeder(userRepository, passwordEncoder);

    @Test
    void naoCriaSegundoAdminNemAlunoDeTestePorPadrao() throws Exception {
        when(userRepository.existsByUserRole(UserRole.ADMIN)).thenReturn(true);

        seeder.run();

        verify(userRepository, never()).save(any());
    }

    @Test
    void criaAdminQuandoNaoExisteNenhum() throws Exception {
        ReflectionTestUtils.setField(seeder, "adminInitialEmail", "admin@escola.com");
        ReflectionTestUtils.setField(seeder, "adminInitialPassword", "Inicial1");

        seeder.run();

        verify(userRepository).save(argThat(user -> user.getUserRole() == UserRole.ADMIN
                && user.getEmail().equals("admin@escola.com")));
    }

    @Test
    void desativaAlunoDeTesteQueAindaTemASenhaPadrao() throws Exception {
        when(userRepository.existsByUserRole(UserRole.ADMIN)).thenReturn(true);
        User student = User.builder().email(TEST_STUDENT).password(passwordEncoder.encode("senha")).active(true).build();
        when(userRepository.findByEmail(TEST_STUDENT)).thenReturn(Optional.of(student));

        seeder.run();

        assertFalse(student.getActive());
        verify(userRepository).save(student);
    }

    @Test
    void desativaAlunoDeTesteCriadoComOEmailAntigo() throws Exception {
        when(userRepository.existsByUserRole(UserRole.ADMIN)).thenReturn(true);
        User student = User.builder().email(OLD_TEST_STUDENT).password(passwordEncoder.encode("senha")).active(true).build();
        when(userRepository.findByEmail(OLD_TEST_STUDENT)).thenReturn(Optional.of(student));

        seeder.run();

        assertFalse(student.getActive());
        verify(userRepository).save(student);
    }

    @Test
    void naoCriaSegundoAlunoDeTesteSeOAntigoExiste() throws Exception {
        ReflectionTestUtils.setField(seeder, "seedTestStudent", true);
        when(userRepository.existsByUserRole(UserRole.ADMIN)).thenReturn(true);
        when(userRepository.findByEmail(OLD_TEST_STUDENT)).thenReturn(Optional.of(new User()));

        seeder.run();

        verify(userRepository, never()).save(any());
    }

    @Test
    void naoMexeNoAlunoDeTesteComSenhaTrocada() throws Exception {
        when(userRepository.existsByUserRole(UserRole.ADMIN)).thenReturn(true);
        User student = User.builder().email(TEST_STUDENT).password(passwordEncoder.encode("Outra123")).active(true).build();
        when(userRepository.findByEmail(TEST_STUDENT)).thenReturn(Optional.of(student));

        seeder.run();

        verify(userRepository, never()).save(any());
    }
}
