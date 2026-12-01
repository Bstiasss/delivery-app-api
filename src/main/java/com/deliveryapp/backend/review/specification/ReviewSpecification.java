// ReviewSpecification.java
package com.deliveryapp.backend.review.specification;

import com.deliveryapp.backend.review.model.Review;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReviewSpecification {

    public static Specification<Review> byStoreId(Long storeId) {
        return (root, query, cb) -> cb.equal(root.get("storeId"), storeId);
    }

    public static Specification<Review> byRating(Integer rating) {
        return (root, query, cb) ->
                rating == null ? null : cb.equal(root.get("rating"), rating);
    }

    public static Specification<Review> byDateFrom(LocalDate dateFrom) {
        return (root, query, cb) ->
                dateFrom == null ? null : cb.greaterThanOrEqualTo(root.get("createdAt"), dateFrom.atStartOfDay());
    }

    public static Specification<Review> byDateTo(LocalDate dateTo) {
        return (root, query, cb) ->
                dateTo == null ? null : cb.lessThanOrEqualTo(root.get("createdAt"), dateTo.atTime(LocalTime.MAX));
    }
}