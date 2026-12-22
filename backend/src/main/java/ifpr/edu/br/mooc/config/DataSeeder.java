package ifpr.edu.br.mooc.config;

import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import ifpr.edu.br.mooc.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private static final String TEST_STUDENT_EMAIL = "estudante@grallia.local";
    // E-mail usado até a troca da marca. Instalações antigas ainda podem ter este aluno
    private static final String OLD_TEST_STUDENT_EMAIL = "estudante@mooc.ifpr.edu.br";
    private static final String TEST_STUDENT_PASSWORD = "senha";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.initial-email:admin@grallia.local}")
    private String adminInitialEmail;

    @Value("${admin.initial-password:senha}")
    private String adminInitialPassword;

    @Value("${seed.test-student:false}")
    private boolean seedTestStudent;

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
    }

    private void seedUsers() {
        seedAdminUser();
        seedStudentUser();
    }

    private void seedAdminUser() {
        // Qualquer admin conta: o inicial pode ter trocado de e-mail
        if (userRepository.existsByUserRole(UserRole.ADMIN)) {
            log.info("Admin user already exists, skipping seed");
            return;
        }

        // Criar usuário admin
        User adminUser = User.builder()
                .fullName("Administrador do Sistema")
                .cpf("00000000000")
                .birthDate(LocalDate.of(1990, 1, 1))
                .email(adminInitialEmail)
                .password(passwordEncoder.encode(adminInitialPassword))
                .active(true)
                .userRole(UserRole.ADMIN)
                .build();

        userRepository.save(adminUser);

        log.info("Admin user created: {}", adminInitialEmail);
    }

    private void seedStudentUser() {
        List<User> existing = Stream.of(TEST_STUDENT_EMAIL, OLD_TEST_STUDENT_EMAIL)
                .map(userRepository::findByEmail)
                .flatMap(Optional::stream)
                .toList();

        if (!seedTestStudent) {
            existing.stream()
                    .filter(User::getActive)
                    .filter(student -> passwordEncoder.matches(TEST_STUDENT_PASSWORD, student.getPassword()))
                    .forEach(this::deactivateTestStudent);
            return;
        }

        if (!existing.isEmpty()) {
            log.info("Test student already exists, skipping seed");
            return;
        }

        User studentUser = User.builder()
                .fullName("Aluno Teste")
                .cpf("11111111111")
                .birthDate(LocalDate.of(2000, 6, 15))
                .email(TEST_STUDENT_EMAIL)
                .password(passwordEncoder.encode(TEST_STUDENT_PASSWORD))
                .active(true)
                .userRole(UserRole.STUDENT)
                .build();

        userRepository.save(studentUser);

        log.info("Test student created: {}", TEST_STUDENT_EMAIL);
    }

    /**
     * Versões antigas criavam este aluno em toda instalação, com uma senha que está no código público.
     */
    private void deactivateTestStudent(User student) {
        student.setActive(false);
        userRepository.save(student);
        log.warn("Test student {} still had the default password and was deactivated", student.getEmail());
    }
}
