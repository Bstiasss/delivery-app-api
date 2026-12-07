package com.deliveryapp.backend.user.mapper;

import com.deliveryapp.backend.user.dto.DeliveryAddressRequestDTO;
import com.deliveryapp.backend.user.dto.DeliveryAddressResponseDTO;
import com.deliveryapp.backend.user.model.DeliveryAddress;
import org.springframework.stereotype.Component;

@Component
public class DeliveryAddressMapper {

    public DeliveryAddressResponseDTO toResponse(DeliveryAddress deliveryAddress) {
        return DeliveryAddressResponseDTO.builder()
                .id(deliveryAddress.getId())
                .address(deliveryAddress.getAddress())
                .latitude(deliveryAddress.getLatitude())
                .longitude(deliveryAddress.getLongitude())
                .isDefault(deliveryAddress.getIsDefault())
                .build();
    }

    public DeliveryAddress toEntity(DeliveryAddressRequestDTO deliveryAddressRequestDTO) {
        return DeliveryAddress.builder()
                .address(deliveryAddressRequestDTO.getAddress())
                .latitude(deliveryAddressRequestDTO.getLatitude())
                .longitude(deliveryAddressRequestDTO.getLongitude())
                .isDefault(deliveryAddressRequestDTO.getIsDefault())
                .build();

    }

}
