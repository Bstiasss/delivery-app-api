package com.deliveryapp.backend.user.service;

import com.deliveryapp.backend.common.services.AuthFacadeService;
import com.deliveryapp.backend.user.dto.DeliveryAddressRequestDTO;
import com.deliveryapp.backend.user.dto.DeliveryAddressResponseDTO;
import com.deliveryapp.backend.user.enums.ERole;
import com.deliveryapp.backend.user.exception.DeliveryAddressNotFoundException;
import com.deliveryapp.backend.user.exception.UserNotAuthorizedException;
import com.deliveryapp.backend.user.mapper.DeliveryAddressMapper;
import com.deliveryapp.backend.user.model.DeliveryAddress;
import com.deliveryapp.backend.user.model.User;
import com.deliveryapp.backend.user.repository.DeliveryAddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class DeliveryAddressService implements IDeliveryAddressService {
    private final DeliveryAddressRepository deliveryAddressRepository;
    private final AuthFacadeService authFacadeService;
    private final DeliveryAddressMapper deliveryAddressMapper;

    @Override
    public List<DeliveryAddressResponseDTO> findAllMyDeliveryAddresses() {
        User currentUser = authFacadeService.getCurrentUser();
        if (!currentUser.getRole().equals(ERole.ROLE_CONSUMER)) {
            throw new UserNotAuthorizedException("Operación prohibida");
        }

        return deliveryAddressRepository.findByUserIdOrderByIsDefaultDesc(currentUser.getId()).stream()
                .map(address -> deliveryAddressMapper.toResponse(address))
                .toList();
    }


    @Override
    public DeliveryAddressResponseDTO save(DeliveryAddressRequestDTO deliveryAddressRequestDTO){

        DeliveryAddress newDeliveryAddress = deliveryAddressMapper.toEntity(deliveryAddressRequestDTO);
        newDeliveryAddress.setUser(authFacadeService.getCurrentUser());

        return deliveryAddressMapper.toResponse(deliveryAddressRepository.save(newDeliveryAddress));

    }

    @Override
    public DeliveryAddressResponseDTO setAsDefaultDeliveryAddress(Long id) {
        User user = authFacadeService.getCurrentUser();

        DeliveryAddress deliveryAddress = deliveryAddressRepository.findById(id).
                orElseThrow(
                        () -> new DeliveryAddressNotFoundException(id)
                );

        if(!deliveryAddress.getUser().equals(user)) {
            throw new DeliveryAddressNotFoundException(id);
        }

        List<DeliveryAddress> deliveryAddresses = user.getDeliveryAddresses();
        for (DeliveryAddress deliveryAddressItem : deliveryAddresses) {
            deliveryAddressItem.setIsDefault(false);
            deliveryAddressRepository.save(deliveryAddressItem);
        }


        deliveryAddress.setIsDefault(true);
        deliveryAddressRepository.save(deliveryAddress);

        DeliveryAddress updatedDeliveryAddress = deliveryAddressRepository.findById(id).
                orElseThrow(
                        () -> new DeliveryAddressNotFoundException(id)
                );

        return deliveryAddressMapper.toResponse(updatedDeliveryAddress);
    }

    @Override
    public void deleteById(Long id) {
        User user = authFacadeService.getCurrentUser();

        DeliveryAddress deliveryAddress = deliveryAddressRepository.findById(id).
                orElseThrow(
                        () -> new DeliveryAddressNotFoundException(id)
                );

        if(!deliveryAddress.getUser().equals(user)) {
            throw new DeliveryAddressNotFoundException(id);
        }
        deliveryAddressRepository.delete(deliveryAddress);
    }
}
