package com.deliveryapp.backend.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoreReviewSummaryDTO {
    private Long storeId;
    private Double averageRating;
    private Long totalReviews;
}