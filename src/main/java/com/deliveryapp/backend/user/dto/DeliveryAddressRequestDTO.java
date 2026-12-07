package com.deliveryapp.backend.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class DeliveryAddressRequestDTO {
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean isDefault;
}
