package com.deliveryapp.backend.complaint.mapper;

import com.deliveryapp.backend.complaint.dto.ComplaintResponseDTO;
import com.deliveryapp.backend.complaint.model.Complaint;
import com.deliveryapp.backend.user.model.User;

import java.util.List;

public class ComplaintMapper {

    public static ComplaintResponseDTO toResponse(Complaint complaint) {
        User consumer = complaint.getConsumer();

        List<ComplaintResponseDTO.ComplaintOrderItemDTO> items = complaint.getItems().stream()
                .map(item -> ComplaintResponseDTO.ComplaintOrderItemDTO.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .build())
                .toList();

        return ComplaintResponseDTO.builder()
                .id(complaint.getId())
                .status(complaint.getStatus())
                .reason(complaint.getReason())
                .reasonLabel(complaint.getReason().getLabel())
                .description(complaint.getDescription())
                .contactEmail(complaint.getContactEmail())
                .adminResponse(complaint.getAdminResponse())
                .createdAt(complaint.getCreatedAt())
                .resolvedAt(complaint.getResolvedAt())
                .consumerId(consumer.getId())
                .consumerName(consumer.getName() + " " + consumer.getLastName())
                .consumerAccountEmail(consumer.getEmail())
                .orderId(complaint.getOrderId())
                .storeName(complaint.getStoreName())
                .orderStatus(complaint.getOrderStatus())
                .paymentType(complaint.getPaymentType())
                .total(complaint.getTotal())
                .customerAddress(complaint.getCustomerAddress())
                .items(items)
                .build();
    }
}