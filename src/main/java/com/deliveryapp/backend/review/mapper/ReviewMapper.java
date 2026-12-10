package com.deliveryapp.backend.review.mapper;

import com.deliveryapp.backend.order.model.OrderHistory;
import com.deliveryapp.backend.review.dto.CreateReviewRequestDTO;
import com.deliveryapp.backend.review.dto.ReviewResponseDTO;
import com.deliveryapp.backend.review.model.Review;

public class ReviewMapper {

    public static Review toEntity(
            CreateReviewRequestDTO dto,
            OrderHistory history
    ) {

        String consumerFullName =
                history.getConsumerName() + " " +
                        history.getConsumerLastName();

        return Review.builder()
                .orderHistory(history)
                .orderId(history.getOriginalOrderId())
                .storeId(history.getStoreId())
                .storeName(history.getStoreName())
                .consumerId(history.getConsumerId())
                .consumerName(consumerFullName.trim())
                .rating(dto.getRating())
                .comment(dto.getComment() != null
                        ? dto.getComment().trim()
                        : null)
                .items(history.getItems())
                .build();
    }

    public static ReviewResponseDTO toResponse(Review review) {

        return ReviewResponseDTO.builder()
                .id(review.getId())
                .orderId(review.getOrderId())
                .storeId(review.getStoreId())
                .storeName(review.getStoreName())
                .consumerId(review.getConsumerId())
                .consumerName(review.getConsumerName())
                .rating(review.getRating())
                .comment(review.getComment())
                .items(review.getItems())
                .createdAt(review.getCreatedAt())
                .build();
    }
}