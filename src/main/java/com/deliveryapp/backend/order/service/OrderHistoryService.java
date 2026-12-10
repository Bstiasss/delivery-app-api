package com.deliveryapp.backend.order.service;

import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.model.OrderHistory;
import com.deliveryapp.backend.order.model.OrderHistoryItem;
import com.deliveryapp.backend.order.model.OrderItem;
import com.deliveryapp.backend.order.repository.OrderHistoryRepository;
import com.deliveryapp.backend.store.model.Store;
import com.deliveryapp.backend.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class OrderHistoryService implements IOrderHistoryService {

    private final OrderHistoryRepository orderHistoryRepository;

    @Override
    @Transactional
    public OrderHistory archiveOrder(Order order) {

        Optional<OrderHistory> existingHistory =
                orderHistoryRepository.findByOriginalOrderId(order.getId());

        if (existingHistory.isPresent()) {
            return existingHistory.get();
        }

        Store store = order.getStore();
        User merchant = store.getOwner();
        User consumer = order.getConsumer();
        User rider = order.getRider();

        List<OrderHistoryItem> historyItems = order.getItems()
                .stream()
                .map(item -> new OrderHistoryItem(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getUnitPrice(),
                        item.getQuantity()
                ))
                .toList();

        OrderHistory history = OrderHistory.builder()
                .originalOrderId(order.getId())

                .riderId(rider != null ? rider.getId() : null)
                .riderName(rider != null ? rider.getName() : null)
                .riderLastName(rider != null ? rider.getLastName() : null)
                .riderEmail(rider != null ? rider.getEmail() : null)

                .consumerId(consumer.getId())
                .consumerName(consumer.getName())
                .consumerLastName(consumer.getLastName())
                .consumerEmail(consumer.getEmail())

                .customerAddress(order.getCustomerAddress())
                .customerLatitude(order.getCustomerLatitude())
                .customerLongitude(order.getCustomerLongitude())

                .merchantId(merchant.getId())
                .merchantName(merchant.getName())
                .merchantLastName(merchant.getLastName())
                .merchantEmail(merchant.getEmail())

                .storeId(store.getId())
                .storeName(store.getName())
                .storeAddress(store.getAddress())
                .storeLatitude(store.getLatitude())
                .storeLongitude(store.getLongitude())

                .items(historyItems)
                .total(order.getTotal())
                .paymentType(order.getPaymentType())
                .status(order.getStatus())
                .lastUpdate(
                        order.getLastUpdate() != null
                                ? order.getLastUpdate()
                                : LocalDateTime.now()
                )
                .build();

        return orderHistoryRepository.save(history);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderHistory> findByOriginalOrderId(Long originalOrderId) {
        return orderHistoryRepository.findByOriginalOrderId(originalOrderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderHistory> findByConsumerId(Long consumerId) {
        return orderHistoryRepository.findByConsumerId(consumerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderHistory> findByRiderId(Long riderId) {
        return orderHistoryRepository.findByRiderId(riderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderHistory> findByStoreId(Long storeId) {
        return orderHistoryRepository.findByStoreId(storeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderHistory> findAll(org.springframework.data.jpa.domain.Specification<OrderHistory> specification) {
        return orderHistoryRepository.findAll(specification);
    }
}