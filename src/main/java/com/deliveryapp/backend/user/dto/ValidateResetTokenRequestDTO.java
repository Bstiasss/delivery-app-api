package com.deliveryapp.backend.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ValidateResetTokenRequestDTO {

    @NotBlank(message = "El token es obligatorio")
    private String token;
}