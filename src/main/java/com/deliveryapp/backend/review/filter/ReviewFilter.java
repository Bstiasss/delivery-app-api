package com.deliveryapp.backend.review.filter;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ReviewFilter {
    private Integer rating;
    private LocalDate dateFrom;
    private LocalDate dateTo;
}