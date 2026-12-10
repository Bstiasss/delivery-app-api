
package com.deliveryapp.backend.user.controller;

import com.deliveryapp.backend.common.services.AuthFacadeService;
import com.deliveryapp.backend.common.services.JwtService;
import com.deliveryapp.backend.user.dto.*;
import com.deliveryapp.backend.user.enums.ERole;
import com.deliveryapp.backend.user.exception.EmailNotVerifiedException;
import com.deliveryapp.backend.user.exception.UserEmailAlreadyRegisteredException;
import com.deliveryapp.backend.user.exception.UserNotAuthorizedException;
import com.deliveryapp.backend.user.model.User;
import com.deliveryapp.backend.user.service.EmailVerificationService;
import com.deliveryapp.backend.user.service.IUserService;
import com.deliveryapp.backend.user.service.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.deliveryapp.backend.common.enums.EApprovalStatus;
import com.deliveryapp.backend.user.exception.UserApprovalException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final IUserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthFacadeService authFacadeService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;

    @PostMapping("/register")
    public ResponseEntity<MessageResponseDTO> register(
            @Valid @RequestBody RegisterRequestDTO dto) {

        log.info("Registering new user with role {}", dto.getRole());

        if (dto.getRole() != ERole.ROLE_RIDER
                && dto.getRole() != ERole.ROLE_CONSUMER
                && dto.getRole() != ERole.ROLE_MERCHANT) {

            throw new UserNotAuthorizedException(
                    "Debe ingresar un rol válido"
            );
        }

        if (userService.existsUserByEmail(dto.getEmail())) {
            throw new UserEmailAlreadyRegisteredException(
                    "El email " + dto.getEmail() + " ya está utilizado"
            );
        }

        UserRequestDTO userRequest = new UserRequestDTO();

        userRequest.setName(dto.getName());
        userRequest.setLastName(dto.getLastName());
        userRequest.setEmail(dto.getEmail());
        userRequest.setPassword(
                passwordEncoder.encode(dto.getPassword())
        );
        userRequest.setRole(dto.getRole());

        userService.saveRegisteredUser(userRequest);

        User user = userService.findUserByEmail(dto.getEmail())
                .orElseThrow();

        emailVerificationService.sendVerificationEmail(user);

        log.info("Registration pending email verification for {}", dto.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MessageResponseDTO(
                        "Registro exitoso. Revisá tu correo para verificar tu cuenta.",
                        dto.getEmail()
                ));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<MessageResponseDTO> verifyEmail(
            @Valid @RequestBody VerifyEmailRequestDTO dto) {

        emailVerificationService.verifyEmail(dto.getToken());

        return ResponseEntity.ok(
                new MessageResponseDTO(
                        "Tu correo electrónico fue verificado correctamente.",
                        null
                )
        );
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<MessageResponseDTO> resendVerification(
            @Valid @RequestBody ResendVerificationRequestDTO dto) {

        emailVerificationService.resendVerificationEmail(dto.getEmail());

        return ResponseEntity.ok(
                new MessageResponseDTO(
                        "Si la cuenta existe y necesita verificación, recibirás un nuevo correo.",
                        dto.getEmail()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO dto) {

        log.info("Logging in user");

        User user = userService.findUserByEmail(dto.getEmail())
                .orElse(null);

        if (user != null && !user.isEmailVerified()) {
            throw new EmailNotVerifiedException(
                    "Debés verificar tu correo electrónico antes de iniciar sesión."
            );
        }

        if (user != null
                && user.getRole() == ERole.ROLE_RIDER
                && user.getApprovalStatus() != null
                && user.getApprovalStatus() != EApprovalStatus.APPROVED) {

            if (user.getApprovalStatus() == EApprovalStatus.PENDING) {
                throw new UserApprovalException(
                        "Tu cuenta de repartidor está pendiente de aprobación por un administrador."
                );
            }

            throw new UserApprovalException(
                    "Tu solicitud para crear una cuenta de repartidor fue rechazada."
            );
        }

        UserDetails userDetails = authFacadeService.authenticate(
                dto.getEmail(),
                dto.getPassword()
        );

        String token = jwtService.generateToken(userDetails);

        TokenResponseDTO response = new TokenResponseDTO();
        response.setToken(token);

        log.info("User with email {} logged in", dto.getEmail());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponseDTO> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDTO dto) {

        passwordResetService.sendPasswordResetEmail(dto.getEmail());

        return ResponseEntity.ok(
                new MessageResponseDTO(
                        "Si existe una cuenta verificada con ese correo, recibirás un enlace para restablecer tu contraseña.",
                        dto.getEmail()
                )
        );
    }

    @PostMapping("/validate-reset-token")
    public ResponseEntity<MessageResponseDTO> validateResetToken(
            @Valid @RequestBody ValidateResetTokenRequestDTO dto) {

        passwordResetService.validateResetToken(dto.getToken());

        return ResponseEntity.ok(
                new MessageResponseDTO(
                        "El enlace de recuperación es válido.",
                        null
                )
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponseDTO> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDTO dto) {

        passwordResetService.resetPassword(
                dto.getToken(),
                dto.getNewPassword()
        );

        return ResponseEntity.ok(
                new MessageResponseDTO(
                        "Tu contraseña fue restablecida correctamente. Ya podés iniciar sesión.",
                        null
                )
        );
    }
}
