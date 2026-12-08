package com.deliveryapp.backend.order.repository;

import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    List<Order> findByStoreId(Long storeId);

    List<Order> findByConsumerId(Long consumerId);

    List<Order> findByRiderId(Long riderId);

    boolean existsByConsumerIdAndStatusNotIn(
            Long consumerId,
            Collection<EOrderStatus> excludedStatuses
    );

    boolean existsByRiderIdAndStatusNotIn(
            Long riderId,
            Collection<EOrderStatus> excludedStatuses
    );

    boolean existsByStoreIdAndStatusNotIn(
            Long storeId,
            Collection<EOrderStatus> excludedStatuses
    );

    boolean existsByStore_Owner_IdAndStatusNotIn(
            Long ownerId,
            Collection<EOrderStatus> excludedStatuses
    );

    boolean existsByItems_Product_IdAndStatusNotIn(
            Long productId,
            Collection<EOrderStatus> excludedStatuses
    );

    @Query("""
        SELECT o FROM Order o
        WHERE o.rider IS NULL
          AND o.status = com.deliveryapp.backend.order.enums.EOrderStatus.CONFIRMED
          AND (
            :search IS NULL
            OR LOWER(o.store.name) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(o.store.address) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(o.customerAddress) LIKE LOWER(CONCAT('%', :search, '%'))
          )
    """)
    Page<Order> findUnassignedOrders(@Param("search") String search, Pageable pageable);
}
