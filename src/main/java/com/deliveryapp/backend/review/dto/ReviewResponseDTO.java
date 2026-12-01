package com.deliveryapp.backend.review.dto;

import com.deliveryapp.backend.order.model.OrderHistoryItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponseDTO {
    private Long id;
    private Long orderId;
    private Long storeId;
    private String storeName;
    private Long consumerId;
    private String consumerName;
    private Integer rating;
    private String comment;
    private List<OrderHistoryItem> items;
    private LocalDateTime createdAt;
}