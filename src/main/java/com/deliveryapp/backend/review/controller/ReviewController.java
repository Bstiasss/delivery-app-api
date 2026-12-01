package com.deliveryapp.backend.review.controller;

import com.deliveryapp.backend.common.pagination.PaginationQuery;
import com.deliveryapp.backend.common.pagination.PaginationResult;
import com.deliveryapp.backend.review.dto.CreateReviewRequestDTO;
import com.deliveryapp.backend.review.dto.ReviewResponseDTO;
import com.deliveryapp.backend.review.dto.StoreReviewSummaryDTO;
import com.deliveryapp.backend.review.filter.ReviewFilter;
import com.deliveryapp.backend.review.service.IReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final IReviewService reviewService;

    @PostMapping
    public ResponseEntity<ReviewResponseDTO> create(@Valid @RequestBody CreateReviewRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(dto));
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<PaginationResult<ReviewResponseDTO>> getByStore(
            @PathVariable Long storeId,
            @ModelAttribute PaginationQuery paginationQuery,
            @ModelAttribute ReviewFilter filter
    ) {
        return ResponseEntity.ok(reviewService.findByStoreId(storeId, paginationQuery, filter));
    }

    @GetMapping("/store/{storeId}/summary")
    public ResponseEntity<StoreReviewSummaryDTO> getStoreSummary(@PathVariable Long storeId) {
        return ResponseEntity.ok(reviewService.getStoreSummary(storeId));
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<PaginationResult<ReviewResponseDTO>> getMyReviews(
            @ModelAttribute PaginationQuery paginationQuery
    ) {
        return ResponseEntity.ok(reviewService.findMyReviews(paginationQuery));
    }
}