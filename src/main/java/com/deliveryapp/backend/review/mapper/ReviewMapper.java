package com.deliveryapp.backend.review.mapper;

import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.model.OrderHistoryItem;
import com.deliveryapp.backend.review.dto.CreateReviewRequestDTO;
import com.deliveryapp.backend.review.dto.ReviewResponseDTO;
import com.deliveryapp.backend.review.model.Review;
import com.deliveryapp.backend.order.model.OrderHistory;

import java.util.List;

public class ReviewMapper {

    public static Review toEntity(CreateReviewRequestDTO dto, Order order) {
        List<OrderHistoryItem> snapshotItems = order.getItems().stream()
                .map(item -> new OrderHistoryItem(
                        item.getId(),
                        item.getProduct().getName(),
                        item.getUnitPrice(),
                        item.getQuantity()
                ))
                .toList();

        String consumerFullName = order.getConsumer().getName() + " " + order.getConsumer().getLastName();

        return Review.builder()
                .orderId(order.getId())
                .storeId(order.getStore().getId())
                .storeName(order.getStore().getName())
                .consumerId(order.getConsumer().getId())
                .consumerName(consumerFullName.trim())
                .rating(dto.getRating())
                .comment(dto.getComment() != null ? dto.getComment().trim() : null)
                .items(snapshotItems)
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

    public static Review toEntity(
            CreateReviewRequestDTO dto,
            OrderHistory history
    ) {

        String consumerFullName =
                history.getConsumerName() + " " +
                        history.getConsumerLastName();

        return Review.builder()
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
}
