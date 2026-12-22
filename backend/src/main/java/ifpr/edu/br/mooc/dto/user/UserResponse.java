package ifpr.edu.br.mooc.dto.user;

import ifpr.edu.br.mooc.entity.enums.UserRole;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String cpf,
        LocalDate birthDate,
        String email,
        Boolean active,
        UserRole role,
        LocalDateTime createdAt
) {}