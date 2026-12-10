package com.deliveryapp.backend.store.repository;

import com.deliveryapp.backend.common.enums.EApprovalStatus;
import com.deliveryapp.backend.store.model.StoreCreationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreCreationRequestRepository
        extends JpaRepository<StoreCreationRequest, Long> {

    List<StoreCreationRequest> findAllByStatusOrderByCreatedAtAsc(
            EApprovalStatus status
    );

    Optional<StoreCreationRequest> findByIdAndStatus(
            Long id,
            EApprovalStatus status
    );
}