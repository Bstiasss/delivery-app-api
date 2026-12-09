package com.deliveryapp.backend.order.service;

import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.model.OrderHistory;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

public interface IOrderHistoryService {

    OrderHistory archiveOrder(Order order);

    Optional<OrderHistory> findByOriginalOrderId(Long originalOrderId);

    List<OrderHistory> findByConsumerId(Long consumerId);

    List<OrderHistory> findByRiderId(Long riderId);

    List<OrderHistory> findByStoreId(Long storeId);

    List<OrderHistory> findAll(Specification<OrderHistory> specification);
}
