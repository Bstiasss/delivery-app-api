package com.deliveryapp.backend.order.specification;

import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.enums.EPaymentType;
import com.deliveryapp.backend.order.model.OrderHistory;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderHistorySpecification {

    public static Specification<OrderHistory> byOriginalOrderId(Long id) {
        return (root, query, cb) -> id == null
                ? null
                : cb.equal(root.get("originalOrderId"), id);
    }

    public static Specification<OrderHistory> byRiderId(Long riderId) {
        return (root, query, cb) -> riderId == null
                ? null
                : cb.equal(root.get("riderId"), riderId);
    }

    public static Specification<OrderHistory> byConsumerId(Long consumerId) {
        return (root, query, cb) -> consumerId == null
                ? null
                : cb.equal(root.get("consumerId"), consumerId);
    }

    public static Specification<OrderHistory> byStoreId(Long storeId) {
        return (root, query, cb) -> storeId == null
                ? null
                : cb.equal(root.get("storeId"), storeId);
    }

    public static Specification<OrderHistory> byCustomerAddress(String customerAddress) {
        return (root, query, cb) -> (customerAddress == null || customerAddress.isBlank())
                ? null
                : cb.like(
                cb.lower(root.get("customerAddress")),
                "%" + customerAddress.toLowerCase() + "%"
        );
    }

    public static Specification<OrderHistory> byStatus(EOrderStatus status) {
        return (root, query, cb) -> status == null
                ? null
                : cb.equal(root.get("status"), status);
    }

    public static Specification<OrderHistory> byPaymentType(EPaymentType paymentType) {
        return (root, query, cb) -> paymentType == null
                ? null
                : cb.equal(root.get("paymentType"), paymentType);
    }

    public static Specification<OrderHistory> byTotal(BigDecimal totalMin, BigDecimal totalMax) {
        return (root, query, cb) -> {
            if (totalMin == null && totalMax == null) return null;
            if (totalMin == null) return cb.lessThanOrEqualTo(root.get("total"), totalMax);
            if (totalMax == null) return cb.greaterThanOrEqualTo(root.get("total"), totalMin);
            return cb.between(root.get("total"), totalMin, totalMax);
        };
    }

    public static Specification<OrderHistory> byLastUpdate(LocalDateTime from, LocalDateTime to) {
        return (root, query, cb) -> {
            if (from == null && to == null) return null;
            if (from == null) return cb.lessThanOrEqualTo(root.get("lastUpdate"), to);
            if (to == null) return cb.greaterThanOrEqualTo(root.get("lastUpdate"), from);
            return cb.between(root.get("lastUpdate"), from, to);
        };
    }
}