package com.deliveryapp.backend.order.repository;

import com.deliveryapp.backend.order.model.OrderHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, Long>, JpaSpecificationExecutor<OrderHistory> {

    Optional<OrderHistory> findByOriginalOrderId(Long originalOrderId);

    List<OrderHistory> findByConsumerId(Long consumerId);

    List<OrderHistory> findByRiderId(Long riderId);

    List<OrderHistory> findByStoreId(Long storeId);
}