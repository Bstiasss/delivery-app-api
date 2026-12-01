package com.deliveryapp.backend.review.repository;

import com.deliveryapp.backend.review.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long>, JpaSpecificationExecutor<Review> {

    boolean existsByOrderId(Long orderId);

    Optional<Review> findByOrderId(Long orderId);

    Page<Review> findByStoreId(Long storeId, Pageable pageable);

    Page<Review> findByConsumerId(Long consumerId, Pageable pageable);

    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.storeId = :storeId")
    Double getAverageRatingByStoreId(@Param("storeId") Long storeId);

    long countByStoreId(Long storeId);

    @Query("SELECT r.orderId FROM Review r WHERE r.orderId IN :orderIds")
    List<Long> findReviewedOrderIds(@Param("orderIds") List<Long> orderIds);
}