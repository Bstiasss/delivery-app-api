package com.deliveryapp.backend.order.dto;

import com.deliveryapp.backend.complaint.enums.EComplaintStatus;
import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.enums.EPaymentType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponseDTO {

    private Long id;
    private Long riderId;
    private Long storeId;
    private Long consumerId;
    private List<Long> products;
    private List<OrderItemResponseDTO> items;
    private String customerAddress;
    private BigDecimal total;
    private BigDecimal customerLatitude;
    private BigDecimal customerLongitude;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private EOrderStatus status;
    private EPaymentType paymentType;
    private String storeName;
    private String consumerName;
    private String riderName;
    private String storeAddress;
    private LocalDateTime lastUpdate;

    private boolean reviewed;
    private boolean hasComplaint;
    private EComplaintStatus complaintStatus;
}
