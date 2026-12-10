package com.deliveryapp.backend.complaint.model;

import com.deliveryapp.backend.complaint.enums.EComplaintReason;
import com.deliveryapp.backend.complaint.enums.EComplaintStatus;
import com.deliveryapp.backend.order.model.OrderHistory;
import com.deliveryapp.backend.user.model.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "complaints")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "consumer_id", nullable = false)
    private User consumer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EComplaintReason reason;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "contact_email", nullable = false, length = 100)
    private String contactEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EComplaintStatus status = EComplaintStatus.OPEN;

    @Column(name = "admin_response", length = 1000)
    private String adminResponse;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "store_name", nullable = false)
    private String storeName;

    @Column(name = "order_status", nullable = false, length = 30)
    private String orderStatus;

    @Column(name = "payment_type", nullable = false, length = 30)
    private String paymentType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "customer_address", nullable = false)
    private String customerAddress;

    @ElementCollection
    @CollectionTable(name = "complaint_items", joinColumns = @JoinColumn(name = "complaint_id"))
    @Builder.Default
    private List<ComplaintItem> items = new ArrayList<>();

    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ComplaintItem {
        private Long productId;
        private String productName;
        private Integer quantity;
    }

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "order_history_id",
            nullable = false,
            unique = true
    )
    private OrderHistory orderHistory;
}