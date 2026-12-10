package com.deliveryapp.backend.review.model;

import com.deliveryapp.backend.order.model.OrderHistory;
import com.deliveryapp.backend.order.model.OrderHistoryItem;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "store_id", nullable = false)
    private Long storeId;

    @Column(name = "store_name", nullable = false, length = 25)
    private String storeName;

    @Column(name = "consumer_id", nullable = false)
    private Long consumerId;

    @Column(name = "consumer_name", nullable = false, length = 55)
    private String consumerName;

    @Column(nullable = false)
    private Integer rating;

    @Column(length = 500)
    private String comment;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<OrderHistoryItem> items;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "order_history_id",
            nullable = false,
            unique = true
    )
    private OrderHistory orderHistory;
}