package ifpr.edu.br.mooc.dto.passwordReset;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PasswordResetConfirmRequest(
        @NotBlank(message = "{passwordReset.token.notblank}")
        String token,

        @NotBlank(message = "{user.password.notblank}")
        @Size(max = 72, message = "{user.password.size}")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "{user.password.pattern}"
        )
        String password
) {}
