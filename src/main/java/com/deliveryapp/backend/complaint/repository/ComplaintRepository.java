package com.deliveryapp.backend.complaint.repository;

import com.deliveryapp.backend.complaint.enums.EComplaintStatus;
import com.deliveryapp.backend.complaint.model.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    boolean existsByOrderId(Long orderId);

    Optional<Complaint> findByOrderId(Long orderId);

    @EntityGraph(attributePaths = {"consumer", "items"})
    Page<Complaint> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"consumer", "items"})
    Page<Complaint> findByStatus(EComplaintStatus status, Pageable pageable);
}