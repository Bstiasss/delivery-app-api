package com.deliveryapp.backend.review.service;

import com.deliveryapp.backend.common.pagination.PaginationQuery;
import com.deliveryapp.backend.common.pagination.PaginationResult;
import com.deliveryapp.backend.common.services.AuthFacadeService;
import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.exception.InvalidOrderStatusException;
import com.deliveryapp.backend.order.exception.OrderNotFoundException;
import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.repository.OrderRepository;
import com.deliveryapp.backend.product.exception.InvalidParameterSortByException;
import com.deliveryapp.backend.review.dto.CreateReviewRequestDTO;
import com.deliveryapp.backend.review.dto.ReviewResponseDTO;
import com.deliveryapp.backend.review.dto.StoreReviewSummaryDTO;
import com.deliveryapp.backend.review.exception.ReviewAlreadyExistsException;
import com.deliveryapp.backend.review.filter.ReviewFilter;
import com.deliveryapp.backend.review.mapper.ReviewMapper;
import com.deliveryapp.backend.review.model.Review;
import com.deliveryapp.backend.review.repository.ReviewRepository;
import com.deliveryapp.backend.review.specification.ReviewSpecification;
import com.deliveryapp.backend.user.enums.ERole;
import com.deliveryapp.backend.user.exception.UserNotAuthorizedException;
import com.deliveryapp.backend.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.deliveryapp.backend.order.model.OrderHistory;
import com.deliveryapp.backend.order.service.OrderHistoryService;

@Service
@RequiredArgsConstructor
public class ReviewService implements IReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final AuthFacadeService authFacadeService;
    private final OrderHistoryService orderHistoryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewResponseDTO create(CreateReviewRequestDTO dto) {

        User currentUser = authFacadeService.getCurrentUser();

        if (!authFacadeService.isRole(ERole.ROLE_CONSUMER)) {
            throw new UserNotAuthorizedException(
                    "Solo los consumidores pueden crear reseñas"
            );
        }

        Long orderId = dto.getOrderId();

        Order order = orderRepository.findById(orderId).orElse(null);

        if (order != null) {

            if (order.getConsumer() == null ||
                    !order.getConsumer().getId().equals(currentUser.getId())) {
                throw new UserNotAuthorizedException(
                        "No podés reseñar un pedido que no te pertenece"
                );
            }

            if (order.getStatus() != EOrderStatus.COMPLETED) {
                throw new InvalidOrderStatusException(
                        "Solo se pueden reseñar pedidos completados"
                );
            }

            if (reviewRepository.existsByOrderId(orderId)) {
                throw new ReviewAlreadyExistsException(orderId);
            }

            Review saved = reviewRepository.save(
                    ReviewMapper.toEntity(dto, order)
            );

            return ReviewMapper.toResponse(saved);
        }

        OrderHistory history = orderHistoryService
                .findByOriginalOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (!history.getConsumerId().equals(currentUser.getId())) {
            throw new UserNotAuthorizedException(
                    "No podés reseñar un pedido que no te pertenece"
            );
        }

        if (history.getStatus() != EOrderStatus.COMPLETED) {
            throw new InvalidOrderStatusException(
                    "Solo se pueden reseñar pedidos completados"
            );
        }

        if (reviewRepository.existsByOrderId(orderId)) {
            throw new ReviewAlreadyExistsException(orderId);
        }

        Review saved = reviewRepository.save(
                ReviewMapper.toEntity(dto, history)
        );

        return ReviewMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResult<ReviewResponseDTO> findByStoreId(Long storeId, PaginationQuery paginationQuery) {
        PageRequest pageRequest = buildPageRequest(paginationQuery);
        Page<Review> page = reviewRepository.findByStoreId(storeId, pageRequest);

        return new PaginationResult<>(
                page.getContent().stream().map(ReviewMapper::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResult<ReviewResponseDTO> findMyReviews(PaginationQuery paginationQuery) {
        Long consumerId = authFacadeService.getCurrentUser().getId();
        PageRequest pageRequest = buildPageRequest(paginationQuery);
        Page<Review> page = reviewRepository.findByConsumerId(consumerId, pageRequest);

        return new PaginationResult<>(
                page.getContent().stream().map(ReviewMapper::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public StoreReviewSummaryDTO getStoreSummary(Long storeId) {
        Double avg = reviewRepository.getAverageRatingByStoreId(storeId);
        long total = reviewRepository.countByStoreId(storeId);
        double roundedAvg = Math.round(avg * 10.0) / 10.0;

        return StoreReviewSummaryDTO.builder()
                .storeId(storeId)
                .averageRating(roundedAvg)
                .totalReviews(total)
                .build();
    }

    private PageRequest buildPageRequest(PaginationQuery paginationQuery) {
        String direction = paginationQuery.getDirection() != null ? paginationQuery.getDirection() : "desc";
        String sortBy = paginationQuery.getSortBy() != null ? paginationQuery.getSortBy() : "createdAt";

        if (!(direction.equalsIgnoreCase("asc") || direction.equalsIgnoreCase("desc"))) {
            throw new InvalidParameterSortByException("Parametro direction solo acepta valores: asc , desc");
        }

        if (!(sortBy.equalsIgnoreCase("id")
                || sortBy.equalsIgnoreCase("rating")
                || sortBy.equalsIgnoreCase("createdAt"))) {
            throw new InvalidParameterSortByException("Parametro sortBy solo acepta valores: id , rating, createdAt");
        }

        return PageRequest.of(
                paginationQuery.getPage(),
                paginationQuery.getSize(),
                Sort.by(Sort.Direction.fromString(direction), sortBy)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResult<ReviewResponseDTO> findByStoreId(
            Long storeId,
            PaginationQuery paginationQuery,
            ReviewFilter filter
    ) {
        PageRequest pageRequest = buildPageRequest(paginationQuery);

        Specification<Review> spec = Specification.allOf(
                ReviewSpecification.byStoreId(storeId),
                ReviewSpecification.byRating(filter != null ? filter.getRating() : null),
                ReviewSpecification.byDateFrom(filter != null ? filter.getDateFrom() : null),
                ReviewSpecification.byDateTo(filter != null ? filter.getDateTo() : null)
        );

        Page<Review> page = reviewRepository.findAll(spec, pageRequest);

        return new PaginationResult<>(
                page.getContent().stream().map(ReviewMapper::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }
}