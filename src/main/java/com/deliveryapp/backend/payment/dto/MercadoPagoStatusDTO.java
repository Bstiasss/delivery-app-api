package com.deliveryapp.backend.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MercadoPagoStatusDTO {

    private boolean connected;
    private Long userId;
    private String email;
    private String message;
}
