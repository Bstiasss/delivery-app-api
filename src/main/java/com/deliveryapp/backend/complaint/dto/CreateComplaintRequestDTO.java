package com.deliveryapp.backend.complaint.dto;

import com.deliveryapp.backend.complaint.enums.EComplaintReason;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateComplaintRequestDTO {

    @NotNull(message = "El motivo es obligatorio")
    private EComplaintReason reason;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    private String description;

    @NotBlank(message = "El correo de contacto es obligatorio")
    @Email(message = "Ingresá un correo electrónico válido")
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
    private String contactEmail;
}