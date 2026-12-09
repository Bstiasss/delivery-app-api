package com.deliveryapp.backend.store.dto;

import com.deliveryapp.backend.common.enums.EApprovalStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class StoreCreationRequestResponseDTO {

    private Long id;

    private String name;
    private String address;

    private BigDecimal latitude;
    private BigDecimal longitude;

    private Long ownerId;
    private String ownerName;
    private String ownerLastName;
    private String ownerEmail;

    private EApprovalStatus status;

    private LocalDateTime createdAt;
}