package com.deliveryapp.backend.complaint.dto;

import com.deliveryapp.backend.complaint.enums.EComplaintReason;
import com.deliveryapp.backend.complaint.enums.EComplaintStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ComplaintResponseDTO {
    private Long id;
    private EComplaintStatus status;
    private EComplaintReason reason;
    private String reasonLabel;
    private String description;
    private String contactEmail;
    private String adminResponse;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    // Consumidor
    private Long consumerId;
    private String consumerName;
    private String consumerAccountEmail;

    // Orden asociada
    private Long orderId;
    private String storeName;
    private String orderStatus;
    private String paymentType;
    private BigDecimal total;
    private String customerAddress;
    private List<ComplaintOrderItemDTO> items;

    @Data
    @Builder
    public static class ComplaintOrderItemDTO {
        private Long productId;
        private String productName;
        private Integer quantity;
    }
}