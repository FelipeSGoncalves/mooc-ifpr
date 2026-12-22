package ifpr.edu.br.mooc.dto.passwordReset;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PasswordResetRequest(
        @NotBlank(message = "{user.email.notblank}")
        @Email(message = "{user.email.invalid}")
        String email
) {}
