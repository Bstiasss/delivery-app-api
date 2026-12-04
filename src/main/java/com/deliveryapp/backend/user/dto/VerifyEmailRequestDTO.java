package com.deliveryapp.backend.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyEmailRequestDTO {

    @NotBlank(message = "El token es obligatorio")
    private String token;
}