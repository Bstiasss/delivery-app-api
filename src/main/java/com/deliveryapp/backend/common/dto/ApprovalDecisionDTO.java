package com.deliveryapp.backend.common.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalDecisionDTO {

    @NotNull(message = "Debe indicar si la solicitud fue aprobada")
    private Boolean approved;
}