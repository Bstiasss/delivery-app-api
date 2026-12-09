package com.deliveryapp.backend.user.repository;

import com.deliveryapp.backend.user.model.DeliveryAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryAddressRepository extends JpaRepository<DeliveryAddress, Long> {

    List<DeliveryAddress> findByUserIdOrderByIsDefaultDesc(Long userId);

    long countByUserId(Long userId);

}
