package com.deliveryapp.backend.user.dto;

import com.deliveryapp.backend.user.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class DeliveryAddressResponseDTO {
    private Long id;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean isDefault;
}
