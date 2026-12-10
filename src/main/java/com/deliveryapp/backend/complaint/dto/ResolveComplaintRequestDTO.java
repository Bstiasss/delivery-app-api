package com.deliveryapp.backend.complaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResolveComplaintRequestDTO {

    @NotBlank(message = "La respuesta no puede estar vacía")
    @Size(max = 1000, message = "La respuesta no puede superar los 1000 caracteres")
    private String adminResponse;
}