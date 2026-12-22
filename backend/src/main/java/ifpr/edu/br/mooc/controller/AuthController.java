package ifpr.edu.br.mooc.controller;

import ifpr.edu.br.mooc.dto.passwordReset.PasswordResetConfirmRequest;
import ifpr.edu.br.mooc.dto.passwordReset.PasswordResetRequest;
import ifpr.edu.br.mooc.dto.user.LoginRequest;
import ifpr.edu.br.mooc.dto.user.LoginResponse;
import ifpr.edu.br.mooc.dto.user.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

public interface AuthController {

    ResponseEntity<LoginResponse> login(LoginRequest request, HttpServletRequest httpRequest);

    ResponseEntity<Void> logout();

    ResponseEntity<Void> requestPasswordReset(PasswordResetRequest request, HttpServletRequest httpRequest);

    ResponseEntity<Void> confirmPasswordReset(PasswordResetConfirmRequest request);

    ResponseEntity<UserResponse> session(HttpServletRequest httpRequest);

}
