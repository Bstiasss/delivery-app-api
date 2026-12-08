package com.deliveryapp.backend.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordRequestDTO {

    @NotBlank(message = "El token es obligatorio")
    private String token;

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(
            min = 6,
            max = 20,
            message = "La contraseña debe tener entre 6 y 20 caracteres"
    )
    private String newPassword;
}