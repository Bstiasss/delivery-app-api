package com.deliveryapp.backend.user.service;

import com.deliveryapp.backend.user.dto.DeliveryAddressRequestDTO;
import com.deliveryapp.backend.user.dto.DeliveryAddressResponseDTO;

import java.util.List;
import java.util.Optional;

public interface IDeliveryAddressService {
    List<DeliveryAddressResponseDTO> findAllMyDeliveryAddresses();
    DeliveryAddressResponseDTO save(DeliveryAddressRequestDTO deliveryAddressRequestDTO);
    DeliveryAddressResponseDTO setAsDefaultDeliveryAddress(Long id);
    void deleteById(Long id);
}
