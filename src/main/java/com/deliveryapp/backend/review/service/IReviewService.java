package com.deliveryapp.backend.review.service;

import com.deliveryapp.backend.common.pagination.PaginationQuery;
import com.deliveryapp.backend.common.pagination.PaginationResult;
import com.deliveryapp.backend.review.dto.CreateReviewRequestDTO;
import com.deliveryapp.backend.review.dto.ReviewResponseDTO;
import com.deliveryapp.backend.review.dto.StoreReviewSummaryDTO;
import com.deliveryapp.backend.review.filter.ReviewFilter;

public interface IReviewService {
    ReviewResponseDTO create(CreateReviewRequestDTO dto);
    PaginationResult<ReviewResponseDTO> findByStoreId(Long storeId, PaginationQuery paginationQuery);
    PaginationResult<ReviewResponseDTO> findMyReviews(PaginationQuery paginationQuery);
    StoreReviewSummaryDTO getStoreSummary(Long storeId);
    PaginationResult<ReviewResponseDTO> findByStoreId(Long storeId, PaginationQuery paginationQuery, ReviewFilter filter);
}