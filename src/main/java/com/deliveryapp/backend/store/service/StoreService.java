package com.deliveryapp.backend.store.service;

import com.deliveryapp.backend.common.pagination.PaginationQuery;
import com.deliveryapp.backend.common.pagination.PaginationResult;
import com.deliveryapp.backend.common.services.AuthFacadeService;
import com.deliveryapp.backend.product.exception.InvalidParameterSortByException;
import com.deliveryapp.backend.store.dto.StoreRequestDTO;
import com.deliveryapp.backend.store.dto.StoreResponseDTO;
import com.deliveryapp.backend.store.exception.StoreNotFoundException;
import com.deliveryapp.backend.store.exception.StoreSearchMissingLocationException;
import com.deliveryapp.backend.store.filter.StoreFilter;
import com.deliveryapp.backend.store.mapper.StoreMapper;
import com.deliveryapp.backend.store.model.Store;
import com.deliveryapp.backend.store.repository.StoreRepository;
import com.deliveryapp.backend.store.specification.StoreSpecification;
import com.deliveryapp.backend.user.enums.ERole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.deliveryapp.backend.common.email.AdminDeletionEmailNotifier;
import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.repository.OrderRepository;
import com.deliveryapp.backend.user.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.deliveryapp.backend.common.enums.EApprovalStatus;
import com.deliveryapp.backend.common.email.ApprovalEmailNotifier;
import com.deliveryapp.backend.store.model.StoreCreationRequest;
import com.deliveryapp.backend.store.repository.StoreCreationRequestRepository;
import com.deliveryapp.backend.store.dto.StoreCreationRequestResponseDTO;
import com.deliveryapp.backend.user.exception.UserNotAuthorizedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class StoreService implements IStoreService{
    private final StoreRepository storeRepository;
    private final AuthFacadeService authFacadeService;
    private final OrderRepository orderRepository;
    private final AdminDeletionEmailNotifier deletionEmailNotifier;
    private final StoreCreationRequestRepository storeCreationRequestRepository;
    private final ApprovalEmailNotifier approvalEmailNotifier;

    @Override
    @Transactional(readOnly = true)
    public PaginationResult<StoreResponseDTO> findAll(PaginationQuery paginationQuery, StoreFilter storeFilter) {

        if (!(paginationQuery.getDirection().equalsIgnoreCase("asc")
                || paginationQuery.getDirection().equalsIgnoreCase("desc"))) {

            throw new InvalidParameterSortByException(
                    "Parametro direction solo acepta valores: asc , desc"
            );
        }

        if (!(paginationQuery.getSortBy().equalsIgnoreCase("id")
                || paginationQuery.getSortBy().equalsIgnoreCase("name")
                || paginationQuery.getSortBy().equalsIgnoreCase("address"))) {

            throw new InvalidParameterSortByException(
                    "Parametro sortBy solo acepta valores: id , name, address"
            );
        }

        if (authFacadeService.isRole(ERole.ROLE_CONSUMER) &&
                (storeFilter.getLatitude() == null || storeFilter.getLongitude() == null || storeFilter.getDistance() == null)) {

            throw new StoreSearchMissingLocationException(
                    "Falta parametro Latitude, Longitude y Distance"
            );
        }

        PageRequest pageRequest = PageRequest.of(
                paginationQuery.getPage(),
                paginationQuery.getSize(),
                Sort.by(Sort.Direction.fromString(paginationQuery.getDirection()), paginationQuery.getSortBy()
                )
        );

        Specification<Store> specification = Specification.allOf(
                StoreSpecification.byId(storeFilter.getId()),
                StoreSpecification.byName(storeFilter.getName()),
                StoreSpecification.byAddress(storeFilter.getAddress()),
                StoreSpecification.byOwnerId(storeFilter.getOwnerId()),
                StoreSpecification.byDistanceLatitude(
                        storeFilter.getLatitude(),
                        storeFilter.getLongitude(),
                        storeFilter.getDistance()
                ),
                StoreSpecification.byDistanceLongitude(
                        storeFilter.getLatitude(),
                        storeFilter.getLongitude(),
                        storeFilter.getDistance()
                )
        );

        Page<Store> page = storeRepository.findAll(specification, pageRequest);

        return new PaginationResult<>(
                page.getContent()
                        .stream()
                        .map(StoreMapper::toResponse)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public List<StoreResponseDTO> findAll() {
        return storeRepository.findAll().stream()
                .map(StoreMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public StoreCreationRequestResponseDTO save(StoreRequestDTO storeRequestDTO) {

        User owner = authFacadeService.getCurrentUser();

        if (owner.getRole() != ERole.ROLE_MERCHANT) {
            throw new UserNotAuthorizedException(
                    "Solo los comerciantes pueden solicitar la creación de comercios"
            );
        }

        StoreCreationRequest request = StoreCreationRequest.builder()
                .name(storeRequestDTO.getName())
                .address(storeRequestDTO.getAddress())
                .latitude(storeRequestDTO.getLatitude())
                .longitude(storeRequestDTO.getLongitude())
                .owner(owner)
                .status(EApprovalStatus.PENDING)
                .build();

        StoreCreationRequest saved =
                storeCreationRequestRepository.save(request);

        return toCreationRequestResponse(saved);
    }

    @Override
    public Optional<StoreResponseDTO> findById(Long id) {
        return storeRepository.findById(id).map(StoreMapper::toResponse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreResponseDTO update(Long id, StoreRequestDTO storeRequestDTO) {

        Store existingStore = storeRepository.findById(id)
                .orElseThrow(
                        () -> new StoreNotFoundException(id)
                );

        if(!existingStore.getOwner().equals(authFacadeService.getCurrentUser())){
            throw new StoreNotFoundException(id);
        }

        existingStore.setName(storeRequestDTO.getName());
        existingStore.setAddress(storeRequestDTO.getAddress());
        existingStore.setLatitude(storeRequestDTO.getLatitude());
        existingStore.setLongitude(storeRequestDTO.getLongitude());

        Store storeSaved = storeRepository.save(existingStore);

        return StoreMapper.toResponse(storeSaved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {

        Store existingStore = storeRepository.findById(id)
                .orElseThrow(() -> new StoreNotFoundException(id));

        boolean deletedByAdministrator =
                authFacadeService.isRole(ERole.ROLE_ADMINISTRATOR);

        if (!existingStore.getOwner().equals(authFacadeService.getCurrentUser())
                && !deletedByAdministrator) {

            throw new StoreNotFoundException(id);
        }

        List<EOrderStatus> terminalStatuses = List.of(
                EOrderStatus.COMPLETED,
                EOrderStatus.CANCELLED
        );

        boolean hasActiveOrders =
                orderRepository.existsByStoreIdAndStatusNotIn(
                        id,
                        terminalStatuses
                );

        if (hasActiveOrders) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar este comercio porque tiene pedidos que todavía no finalizaron"
            );
        }

        if (deletedByAdministrator) {

            User owner = existingStore.getOwner();

            deletionEmailNotifier.notifyAfterCommit(
                    owner.getEmail(),
                    owner.getName(),
                    "Comercio",
                    existingStore.getName()
            );
        }

        storeRepository.delete(existingStore);
    }

    @Transactional(readOnly = true)
    public List<StoreCreationRequestResponseDTO> findPendingCreationRequests() {

        return storeCreationRequestRepository
                .findAllByStatusOrderByCreatedAtAsc(EApprovalStatus.PENDING)
                .stream()
                .map(this::toCreationRequestResponse)
                .toList();
    }

    @Transactional
    public StoreCreationRequestResponseDTO decideCreationRequest(
            Long id,
            boolean approved
    ) {

        StoreCreationRequest request = storeCreationRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la solicitud de creación del comercio"
                ));

        if (request.getStatus() != EApprovalStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta solicitud ya fue resuelta"
            );
        }

        if (approved) {

            Store store = Store.builder()
                    .name(request.getName())
                    .address(request.getAddress())
                    .latitude(request.getLatitude())
                    .longitude(request.getLongitude())
                    .owner(request.getOwner())
                    .build();

            storeRepository.save(store);
        }

        request.setStatus(
                approved
                        ? EApprovalStatus.APPROVED
                        : EApprovalStatus.REJECTED
        );

        StoreCreationRequest saved =
                storeCreationRequestRepository.save(request);

        approvalEmailNotifier.notifyAfterCommit(
                request.getOwner().getEmail(),
                request.getOwner().getName(),
                "creación de un comercio",
                request.getName(),
                approved
        );

        return toCreationRequestResponse(saved);
    }

    private StoreCreationRequestResponseDTO toCreationRequestResponse(
            StoreCreationRequest request
    ) {

        User owner = request.getOwner();

        return StoreCreationRequestResponseDTO.builder()
                .id(request.getId())
                .name(request.getName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .ownerId(owner.getId())
                .ownerName(owner.getName())
                .ownerLastName(owner.getLastName())
                .ownerEmail(owner.getEmail())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .build();
    }
}
