package com.deliveryapp.backend.order.service;

import com.deliveryapp.backend.common.pagination.PaginationQuery;
import com.deliveryapp.backend.common.pagination.PaginationResult;
import com.deliveryapp.backend.common.services.AuthFacadeService;
import com.deliveryapp.backend.complaint.repository.ComplaintRepository;
import com.deliveryapp.backend.order.dto.CreateOrderRequestDTO;
import com.deliveryapp.backend.order.dto.OrderResponseDTO;
import com.deliveryapp.backend.order.dto.UpdateOrderLocationRequestDTO;
import com.deliveryapp.backend.order.dto.UpdateOrderStatusRequestDTO;
import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.enums.EPaymentType;
import com.deliveryapp.backend.order.exception.InvalidOrderStatusException;
import com.deliveryapp.backend.order.exception.OrderNotFoundException;
import com.deliveryapp.backend.order.filter.AdminOrderFilter;
import com.deliveryapp.backend.order.filter.OrderFilter;
import com.deliveryapp.backend.order.mapper.OrderMapper;
import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.model.OrderHistory;
import com.deliveryapp.backend.order.model.OrderHistoryItem;
import com.deliveryapp.backend.order.repository.OrderRepository;
import com.deliveryapp.backend.order.specification.OrderSpecification;
import com.deliveryapp.backend.product.enums.EProductStatus;
import com.deliveryapp.backend.product.exception.InvalidParameterSortByException;
import com.deliveryapp.backend.product.exception.ProductException;
import com.deliveryapp.backend.product.exception.ProductNotFoundException;
import com.deliveryapp.backend.product.model.Product;
import com.deliveryapp.backend.product.repository.ProductRepository;
import com.deliveryapp.backend.review.repository.ReviewRepository;
import com.deliveryapp.backend.store.model.Store;
import com.deliveryapp.backend.user.enums.ERole;
import com.deliveryapp.backend.user.exception.UserNotAuthorizedException;
import com.deliveryapp.backend.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.deliveryapp.backend.store.repository.StoreRepository;
import com.deliveryapp.backend.store.exception.StoreNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import com.deliveryapp.backend.order.dto.OrderItemRequestDTO;
import com.deliveryapp.backend.order.model.OrderItem;
import java.util.HashSet;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import com.deliveryapp.backend.order.specification.OrderHistorySpecification;

import java.util.Comparator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class OrderService implements IOrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AuthFacadeService authFacadeService;
    private final StoreRepository storeRepository;
    private final OrderHistoryService orderHistoryService;
    private final ComplaintRepository complaintRepository;

    private final ReviewRepository reviewRepository;
  //  private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public PaginationResult<OrderResponseDTO> findByStoreId(Long storeId, PaginationQuery paginationQuery, OrderFilter orderFilter) {

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() ->
                        new StoreNotFoundException(storeId)
                );

        if (!store.getOwner().equals(authFacadeService.getCurrentUser())) {
            throw new StoreNotFoundException(storeId);
        }

        if (!(paginationQuery.getDirection().equalsIgnoreCase("asc")
                || paginationQuery.getDirection().equalsIgnoreCase("desc"))) {

            throw new InvalidParameterSortByException(
                    "Parametro direction solo acepta valores: asc , desc"
            );
        }

        if (!(paginationQuery.getSortBy().equalsIgnoreCase("id")
                || paginationQuery.getSortBy().equalsIgnoreCase("total")
                || paginationQuery.getSortBy().equalsIgnoreCase("status")
                || paginationQuery.getSortBy().equalsIgnoreCase("paymentType")
                || paginationQuery.getSortBy().equalsIgnoreCase("lastUpdate"))) {

            throw new InvalidParameterSortByException(
                    "Parametro sortBy solo acepta valores: id , total, status, paymentType, lastUpdate"
            );
        }

        PageRequest pageRequest = PageRequest.of(
                paginationQuery.getPage(),
                paginationQuery.getSize(),
                Sort.by(
                        Sort.Direction.fromString(
                                paginationQuery.getDirection()
                        ),
                        paginationQuery.getSortBy()
                )
        );

        Specification<Order> specification = Specification.allOf(
                OrderSpecification.byStoreId(storeId)
                        .and(
                                OrderSpecification.byStatus(
                                                orderFilter.getStatus() == null
                                                        ? null
                                                        : EOrderStatus.valueOf(orderFilter.getStatus())
                                        )
                                        .and(
                                                OrderSpecification.byPaymentType(
                                                                orderFilter.getPaymentType() == null
                                                                        ? null
                                                                        : EPaymentType.valueOf(orderFilter.getPaymentType()))
                                                        .and(
                                                                OrderSpecification.byConsumerId(orderFilter.getConsumerId())
                                                                        .and(
                                                                                OrderSpecification.byTotal(
                                                                                        orderFilter.getTotalMin(),
                                                                                        orderFilter.getTotalMax()
                                                                                )
                                                                        )
                                                        )
                                        )
                        )
        );

        Page<Order> page = orderRepository.findAll(specification, pageRequest);

        return new PaginationResult<>(
                page.getContent()
                        .stream()
                        .map(OrderMapper::toResponse)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    @Override
    public PaginationResult<OrderResponseDTO> findAll(
            PaginationQuery paginationQuery,
            AdminOrderFilter orderFilter
    ) {
        if (!(paginationQuery.getDirection().equalsIgnoreCase("asc")
                || paginationQuery.getDirection().equalsIgnoreCase("desc"))) {
            throw new InvalidParameterSortByException(
                    "Parametro direction solo acepta valores: asc , desc"
            );
        }

        if (!(paginationQuery.getSortBy().equalsIgnoreCase("id")
                || paginationQuery.getSortBy().equalsIgnoreCase("total")
                || paginationQuery.getSortBy().equalsIgnoreCase("status")
                || paginationQuery.getSortBy().equalsIgnoreCase("paymentType")
                || paginationQuery.getSortBy().equalsIgnoreCase("lastUpdate")
                || paginationQuery.getSortBy().equalsIgnoreCase("customerAddress"))) {
            throw new InvalidParameterSortByException(
                    "Parametro sortBy solo acepta valores: id, total, status, paymentType, lastUpdate, customerAddress"
            );
        }

        User currentUser = authFacadeService.getCurrentUser();
        ERole role = currentUser.getRole();

        // 1. Restricción de alcance según el rol autenticado
        if (role == ERole.ROLE_CONSUMER) {
            orderFilter.setConsumerId(currentUser.getId());
        } else if (role == ERole.ROLE_RIDER) {
            orderFilter.setRiderId(currentUser.getId());
        } else if (role == ERole.ROLE_MERCHANT) {
            if (orderFilter.getStoreId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Debe indicar el storeId del comercio a consultar"
                );
            }
            Store store = storeRepository.findById(orderFilter.getStoreId())
                    .orElseThrow(() -> new StoreNotFoundException(orderFilter.getStoreId()));

            if (!store.getOwner().equals(currentUser)) {
                throw new StoreNotFoundException(orderFilter.getStoreId());
            }
        } else if (role != ERole.ROLE_ADMINISTRATOR) {
            throw new UserNotAuthorizedException("No tenés permisos para consultar pedidos");
        }

        // 2. Especificaciones para pedidos activos e historial
        Specification<Order> activeSpec = Specification.allOf(
                OrderSpecification.byId(orderFilter.getId())
                        .and(OrderSpecification.byRiderId(orderFilter.getRiderId()))
                        .and(OrderSpecification.byConsumerId(orderFilter.getConsumerId()))
                        .and(OrderSpecification.byStoreId(orderFilter.getStoreId()))
                        .and(OrderSpecification.byCustomerAddress(orderFilter.getCustomerAddress()))
                        .and(OrderSpecification.byStatus(orderFilter.getStatus()))
                        .and(OrderSpecification.byPaymentType(orderFilter.getPaymentType()))
                        .and(OrderSpecification.byTotal(orderFilter.getTotalMin(), orderFilter.getTotalMax()))
                        .and(OrderSpecification.byLastUpdate(orderFilter.getLastUpdateFrom(), orderFilter.getLastUpdateTo()))
        );

        Specification<OrderHistory> historySpec = Specification.allOf(
                OrderHistorySpecification.byOriginalOrderId(orderFilter.getId())
                        .and(OrderHistorySpecification.byRiderId(orderFilter.getRiderId()))
                        .and(OrderHistorySpecification.byConsumerId(orderFilter.getConsumerId()))
                        .and(OrderHistorySpecification.byStoreId(orderFilter.getStoreId()))
                        .and(OrderHistorySpecification.byCustomerAddress(orderFilter.getCustomerAddress()))
                        .and(OrderHistorySpecification.byStatus(orderFilter.getStatus()))
                        .and(OrderHistorySpecification.byPaymentType(orderFilter.getPaymentType()))
                        .and(OrderHistorySpecification.byTotal(orderFilter.getTotalMin(), orderFilter.getTotalMax()))
                        .and(OrderHistorySpecification.byLastUpdate(orderFilter.getLastUpdateFrom(), orderFilter.getLastUpdateTo()))
        );

        // 3. Combinar activos + historial evitando duplicados por ID
        java.util.Map<Long, OrderResponseDTO> mergedById = new java.util.LinkedHashMap<>();

        orderRepository.findAll(activeSpec).stream()
                .map(OrderMapper::toResponse)
                .forEach(dto -> mergedById.put(dto.getId(), dto));

        orderHistoryService.findAll(historySpec).stream()
                .map(OrderMapper::toHistoryResponse)
                .forEach(dto -> mergedById.putIfAbsent(dto.getId(), dto));

        List<OrderResponseDTO> combined = new ArrayList<>(mergedById.values());

        // 4. Ordenar según sortBy y direction
        combined.sort(buildOrderComparator(paginationQuery.getSortBy(), paginationQuery.getDirection()));

        // 5. Paginar en memoria
        int page = Math.max(0, paginationQuery.getPage());
        int size = Math.max(1, paginationQuery.getSize());
        long totalElements = combined.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        int fromIndex = page * size;
        List<OrderResponseDTO> pageContent = fromIndex >= combined.size()
                ? List.of()
                : combined.subList(fromIndex, Math.min(fromIndex + size, combined.size()));

        // 6. Marcar si cada pedido de la página ya tiene reseña
        List<Long> pageOrderIds = pageContent.stream().map(OrderResponseDTO::getId).toList();
        Set<Long> reviewedIds = pageOrderIds.isEmpty()
                ? Set.of()
                : new HashSet<>(reviewRepository.findReviewedOrderIds(pageOrderIds));

        pageContent.forEach(dto -> {
            dto.setReviewed(reviewedIds.contains(dto.getId()));
            enrichWithComplaint(dto);
        });

        return new PaginationResult<>(
                pageContent,
                page,
                size,
                totalPages,
                totalElements
        );
    }

    private Comparator<OrderResponseDTO> buildOrderComparator(String sortBy, String direction) {
        Comparator<OrderResponseDTO> comparator = switch (sortBy.toLowerCase()) {
            case "total" -> Comparator.comparing(
                    OrderResponseDTO::getTotal,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
            case "status" -> Comparator.comparing(
                    o -> o.getStatus() != null ? o.getStatus().name() : null,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
            case "paymenttype" -> Comparator.comparing(
                    o -> o.getPaymentType() != null ? o.getPaymentType().name() : null,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
            case "lastupdate" -> Comparator.comparing(
                    OrderResponseDTO::getLastUpdate,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
            case "customeraddress" -> Comparator.comparing(
                    OrderResponseDTO::getCustomerAddress,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
            );
            default -> Comparator.comparing(
                    OrderResponseDTO::getId,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
        };

        return direction.equalsIgnoreCase("desc") ? comparator.reversed() : comparator;
    }

    @Override
    @Transactional
    public OrderResponseDTO save(CreateOrderRequestDTO dto) {

        List<OrderItem> items = prepararItems(dto);

        Store store = items.getFirst().getProduct().getStore();

        BigDecimal total = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = OrderMapper.toEntity(
                dto,
                authFacadeService.getCurrentUser(),
                store,
                total,
                items,
                EOrderStatus.PENDING,
                null
        );

        Order newOrder = orderRepository.save(order);

        updateProductsStock(items);

        return OrderMapper.toResponse(newOrder);
    }


    @Override
    @Transactional(readOnly = true)
    public Optional<OrderResponseDTO> findById(Long id) {

        User currentUser = authFacadeService.getCurrentUser();

        Optional<Order> activeOrder = orderRepository.findById(id);

        if (activeOrder.isPresent()) {

            Order order = activeOrder.get();

            boolean isRider = currentUser.equals(order.getRider());
            boolean isConsumer = currentUser.equals(order.getConsumer());
            boolean isStoreOwner = currentUser.equals(order.getStore().getOwner());
            boolean isAdmin = currentUser.getRole().equals(ERole.ROLE_ADMINISTRATOR);

            if (!isRider && !isConsumer && !isStoreOwner && !isAdmin) {
                throw new OrderNotFoundException(id);
            }

            OrderResponseDTO dto = OrderMapper.toResponse(order);
            dto.setReviewed(reviewRepository.existsByOrderId(order.getId()));

            return Optional.of(dto);
        }

        OrderHistory history = orderHistoryService.findByOriginalOrderId(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        boolean isConsumer = currentUser.getId().equals(history.getConsumerId());

        boolean isRider = history.getRiderId() != null &&
                currentUser.getId().equals(history.getRiderId());

        boolean isMerchant = currentUser.getId().equals(history.getMerchantId());

        boolean isAdmin = currentUser.getRole().equals(ERole.ROLE_ADMINISTRATOR);

        if (!isConsumer && !isRider && !isMerchant && !isAdmin) {
            throw new OrderNotFoundException(id);
        }

        OrderResponseDTO dto = OrderMapper.toHistoryResponse(history);
        dto.setReviewed(reviewRepository.existsByOrderId(history.getOriginalOrderId()));

        return Optional.of(enrichWithComplaint(dto));
    }

    /* NO TIENE SENTIDO HACER UN UPDATE DE LA ORDEN SI NO VAMOS A PERMITIR HACER
    MODIFICACIONES DE NINGUNA VARIABLE (PORQUE PARA CAMBIAR EL ESTADO, LA UBICACIÓN Y EL
    REPARTIDOR, YA TENEMOS TRES MÉTODOS APARTE)
    @Override
    @Transactional
    public OrderResponseDTO update(Long id, CreateOrderRequestDTO dto) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        User currentUser = authFacadeService.getCurrentUser();

        if (!order.getConsumer().equals(currentUser)) {
            throw new RuntimeException("No tenés permiso para modificar este pedido");
        }

        if (!order.getItems().equals()) {
            throw new RuntimeException("No tenés permiso para modificar este pedido");
        }

        if (order.getStatus() != EOrderStatus.PENDING) {
            throw new RuntimeException("Solo se pueden modificar pedidos pendientes");
        }


        List<OrderItem> newItems = prepararItems(dto);

        Store store = newItems.getFirst().getProduct().getStore();

        if (!store.getId().equals(order.getStore().getId())) {
            throw new RuntimeException("No se puede cambiar el comercio de un pedido");
        }

        BigDecimal total = newItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.getItems().clear();

        newItems.forEach(order::addItem);

        order.setCustomerAddress(
                dto.getCustomerAddress() == null || dto.getCustomerAddress().isBlank()
                        ? "Dirección no especificada"
                        : dto.getCustomerAddress().trim()
        );

        order.setTotal(total);
        order.setPaymentType(dto.getPaymentType());

        Order updatedOrder = orderRepository.save(order);

        return OrderMapper.toResponse(updatedOrder);
    }
*/

    @Override
    @Transactional
    public OrderResponseDTO updateMerchantOrderStatus(
            Long id,
            UpdateOrderStatusRequestDTO dto
    ) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        User currentUser = authFacadeService.getCurrentUser();

        if (!order.getStore().getOwner().equals(currentUser)) {
            throw new StoreNotFoundException(currentUser.getId());
        }

        EOrderStatus currentStatus = order.getStatus();
        EOrderStatus newStatus = dto.getStatus();

        if ((currentStatus == EOrderStatus.PENDING &&
                (newStatus == EOrderStatus.CONFIRMED ||
                        newStatus == EOrderStatus.CANCELLED))
                ||
                (currentStatus == EOrderStatus.CONFIRMED_ASSIGNED &&
                        newStatus == EOrderStatus.DISPATCHED)) {

            if (newStatus == EOrderStatus.CANCELLED) {

                for (OrderItem item : order.getItems()) {

                    Product product = item.getProduct();

                    product.setStock(product.getStock() + item.getQuantity());

                    if (product.getStock() > 0 &&
                            product.getStatus() == EProductStatus.UNAVAILABLE) {
                        product.setStatus(EProductStatus.AVAILABLE);
                    }

                    productRepository.save(product);
                }
            }

            order.setStatus(newStatus);
            order.setLastUpdate(LocalDateTime.now());

            if (newStatus == EOrderStatus.CANCELLED) {
                return archiveAndDelete(order);
            }

            Order updatedOrder = orderRepository.save(order);

            return OrderMapper.toResponse(updatedOrder);

        } else {

            throw new InvalidOrderStatusException("Operación inválida");
        }
    }

    @Override
    @Transactional
    public OrderResponseDTO updateRiderOrderStatus(
            Long id,
            UpdateOrderStatusRequestDTO dto
    ) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        User currentUser = authFacadeService.getCurrentUser();

        if (!currentUser.getRole().equals(ERole.ROLE_RIDER)) {
            throw new UserNotAuthorizedException("Operación prohibida");
        }

        EOrderStatus currentStatus = order.getStatus();
        EOrderStatus newStatus = dto.getStatus();

        if ((currentStatus == EOrderStatus.CONFIRMED &&
                newStatus == EOrderStatus.CONFIRMED_ASSIGNED)
                ||
                (currentStatus == EOrderStatus.DISPATCHED &&
                        newStatus == EOrderStatus.COMPLETED)) {

            order.setStatus(newStatus);
            order.setLastUpdate(LocalDateTime.now());
            order.setRider(currentUser);

            if (newStatus == EOrderStatus.COMPLETED) {
                return archiveAndDelete(order);
            }

            Order updatedOrder = orderRepository.save(order);

            return OrderMapper.toResponse(updatedOrder);

        } else {

            throw new InvalidOrderStatusException("Operación inválida");
        }
    }

    @Override
    public OrderResponseDTO updateOrderLocation(
            Long id,
            UpdateOrderLocationRequestDTO dto
    ) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException(id)
                );

        order.setLatitude(dto.getLatitude());

        order.setLongitude(dto.getLongitude());

        Order updatedOrder = orderRepository.save(order);

        return OrderMapper.toResponse(updatedOrder);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (order.getStatus() != EOrderStatus.COMPLETED &&
                order.getStatus() != EOrderStatus.CANCELLED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar un pedido que todavía no finalizó"
            );
        }

        archiveAndDelete(order);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResult<OrderResponseDTO> findUnassignedOrders(
            PaginationQuery paginationQuery,
            String search
    ) {
        if (!(paginationQuery.getDirection().equalsIgnoreCase("asc")
                || paginationQuery.getDirection().equalsIgnoreCase("desc"))) {
            throw new InvalidParameterSortByException(
                    "Parametro direction solo acepta valores: asc , desc"
            );
        }

        if (!(paginationQuery.getSortBy().equalsIgnoreCase("id")
                || paginationQuery.getSortBy().equalsIgnoreCase("total")
                || paginationQuery.getSortBy().equalsIgnoreCase("lastUpdate")
                || paginationQuery.getSortBy().equalsIgnoreCase("customerAddress"))) {
            throw new InvalidParameterSortByException(
                    "Parametro sortBy solo acepta valores: id, total, lastUpdate, customerAddress"
            );
        }

        PageRequest pageRequest = PageRequest.of(
                paginationQuery.getPage(),
                paginationQuery.getSize(),
                Sort.by(
                        Sort.Direction.fromString(paginationQuery.getDirection()),
                        paginationQuery.getSortBy()
                )
        );

        String filtro = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        Page<Order> page = orderRepository.findUnassignedOrders(filtro, pageRequest);

        return new PaginationResult<>(
                page.getContent()
                        .stream()
                        .map(OrderMapper::toResponse)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> findMyOrders() {

        User currentUser = authFacadeService.getCurrentUser();

        List<OrderResponseDTO> result = new ArrayList<>();

        if (currentUser.getRole().equals(ERole.ROLE_CONSUMER)) {

            Long consumerId = currentUser.getId();

            orderRepository.findByConsumerId(consumerId)
                    .stream()
                    .map(OrderMapper::toResponse)
                    .forEach(result::add);

            orderHistoryService.findByConsumerId(consumerId)
                    .stream()
                    .map(OrderMapper::toHistoryResponse)
                    .forEach(result::add);

        } else if (currentUser.getRole().equals(ERole.ROLE_RIDER)) {

            Long riderId = currentUser.getId();

            orderRepository.findByRiderId(riderId)
                    .stream()
                    .map(OrderMapper::toResponse)
                    .forEach(result::add);

            orderHistoryService.findByRiderId(riderId)
                    .stream()
                    .map(OrderMapper::toHistoryResponse)
                    .forEach(result::add);

        } else {

            throw new UserNotAuthorizedException(
                    "No tenés permisos para consultar estos pedidos"
            );
        }

        List<Long> orderIds = result.stream()
                .map(OrderResponseDTO::getId)
                .toList();

        Set<Long> reviewedIds = orderIds.isEmpty()
                ? Set.of()
                : new HashSet<>(reviewRepository.findReviewedOrderIds(orderIds));

        result.forEach(order -> {
            order.setReviewed(reviewedIds.contains(order.getId()));
            enrichWithComplaint(order);
        });

        result.sort(
                Comparator.comparing(
                        OrderResponseDTO::getLastUpdate,
                        Comparator.nullsLast(Comparator.reverseOrder())
                )
        );

        return result;
    }

    private List<OrderItem> prepararItems(CreateOrderRequestDTO dto) {

        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new RuntimeException("Debe haber al menos un producto");
        }

        List<OrderItem> items = new ArrayList<>();
        Set<Long> productIds = new HashSet<>();
        List<String> erroresStock = new ArrayList<>();

        Store store = null;

        for (OrderItemRequestDTO itemDTO : dto.getItems()) {

            if (itemDTO.getQuantity() == null || itemDTO.getQuantity() < 1) {
                throw new RuntimeException("La cantidad debe ser como mínimo 1");
            }

            if (!productIds.add(itemDTO.getProductId())) {
                throw new RuntimeException("No se puede repetir un producto. Debe indicar su cantidad en una sola línea");
            }

            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException(itemDTO.getProductId()));

            if (store == null) {
                store = product.getStore();
            } else if (!store.getId().equals(product.getStore().getId())) {
                throw new RuntimeException(
                        "Todos los productos del pedido deben pertenecer al mismo comercio"
                );
            }

            int stockDisponible = product.getStock() != null ? product.getStock() : 0;

            if (product.getStatus() == EProductStatus.UNAVAILABLE || stockDisponible == 0) {
                erroresStock.add(product.getName() + " (sin stock)");
            } else if (itemDTO.getQuantity() > stockDisponible) {
                erroresStock.add(product.getName() + " (disponible: " + stockDisponible + ")");
            }

            items.add(OrderItem.builder()
                    .product(product)
                    .quantity(itemDTO.getQuantity())
                    .unitPrice(product.getPrice())
                    .build());
        }

        if (!erroresStock.isEmpty()) {
            throw new ProductException(
                    "No se pudo confirmar la compra. Revisá el stock de: " + String.join(", ", erroresStock)
            );
        }

        return items;
    }

    private void updateProductsStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            Product product = item.getProduct();
            int newStock = product.getStock() - item.getQuantity();
            product.setStock(newStock);

            if (newStock == 0) {
                product.setStatus(EProductStatus.UNAVAILABLE);
            }

            productRepository.save(product);
        }
    }

    private OrderResponseDTO archiveAndDelete(Order order) {

        OrderResponseDTO response = OrderMapper.toResponse(order);

        orderHistoryService.archiveOrder(order);

        orderRepository.delete(order);

        return response;
    }

    private OrderResponseDTO enrichWithComplaint(OrderResponseDTO dto) {
        complaintRepository.findByOrderId(dto.getId()).ifPresent(complaint -> {
            dto.setHasComplaint(true);
            dto.setComplaintStatus(complaint.getStatus());
        });
        return dto;
    }
}
