package com.deliveryapp.backend.payment.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.model.OrderItem;
import com.deliveryapp.backend.order.repository.OrderRepository;
import com.deliveryapp.backend.payment.dto.MercadoPagoStatusDTO;
import com.deliveryapp.backend.payment.dto.PreferenceResponseDTO;
import com.deliveryapp.backend.payment.exception.PaymentException;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.client.user.UserClient;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import com.mercadopago.resources.user.User;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MercadoPagoService {

    private static final String CURRENCY = "ARS";
    private static final String FRONTEND_URL = "http://localhost:4200";

    private final String accessToken;
    private final String notificationUrl;
    private final UserClient userClient;
    private final PreferenceClient preferenceClient;
    private final PaymentClient paymentClient;
    private final OrderRepository orderRepository;

    public MercadoPagoService(
            @Value("${mercadopago.access-token:}") String accessToken,
            @Value("${mercadopago.notification-url:}") String notificationUrl,
            OrderRepository orderRepository
    ) {
        this.accessToken = accessToken == null ? "" : accessToken.trim();
        this.notificationUrl = notificationUrl == null ? "" : notificationUrl.trim();
        this.orderRepository = orderRepository;

        if (!this.accessToken.isBlank()) {
            MercadoPagoConfig.setAccessToken(this.accessToken);
        }

        this.userClient = new UserClient();
        this.preferenceClient = new PreferenceClient();
        this.paymentClient = new PaymentClient();
    }

    public MercadoPagoStatusDTO checkConnection() {
        if (accessToken.isBlank()) {
            log.warn("Mercado Pago access token is not configured");
            return disconnected("MERCADOPAGO_ACCESS_TOKEN no esta configurado");
        }

        try {
            User user = userClient.get();

            return MercadoPagoStatusDTO.builder()
                    .connected(true)
                    .userId(user.getId())
                    .email(user.getEmail())
                    .build();
        } catch (MPApiException ex) {
            log.warn("Mercado Pago rejected the connection check: {} - {}",
                    ex.getStatusCode(), apiResponseContent(ex));
            return disconnected("Mercado Pago rechazo las credenciales (" + ex.getStatusCode() + ")");
        } catch (MPException ex) {
            log.error("Could not reach Mercado Pago", ex);
            return disconnected("No se pudo conectar con Mercado Pago");
        }
    }

    public PreferenceResponseDTO createPreference(Order order) {
        if (accessToken.isBlank()) {
            throw new PaymentException("MERCADOPAGO_ACCESS_TOKEN no esta configurado");
        }

        PreferenceRequest.PreferenceRequestBuilder requestBuilder = PreferenceRequest.builder()
                .items(toPreferenceItems(order))
                .externalReference(order.getId().toString())
                .backUrls(backUrlsFor(order));

        if (!notificationUrl.isBlank())
            requestBuilder.notificationUrl(notificationUrl);

        PreferenceRequest request = requestBuilder.build();

        try {
            Preference preference = preferenceClient.create(request);

            return PreferenceResponseDTO.builder()
                    .initPoint(preference.getInitPoint())
                    .sandboxInitPoint(preference.getSandboxInitPoint())
                    .build();
        } catch (MPApiException ex) {
            log.warn("Mercado Pago rejected the preference creation: {} - {}",
                    ex.getStatusCode(), apiResponseContent(ex));
            throw new PaymentException(
                    "Mercado Pago rechazo la creacion de la preferencia (" + ex.getStatusCode() + ")"
            );
        } catch (MPException ex) {
            log.error("Could not reach Mercado Pago", ex);
            throw new PaymentException("No se pudo conectar con Mercado Pago");
        }
    }

    public void applyPayment(Long paymentId) {
        try {
            Payment payment = paymentClient.get(paymentId);

            if (!payment.getStatus().equals("approved"))
            {
                log.info("Mercado Pago payment {} is {} - order not updated", paymentId, payment.getStatus());
                return;
            }

            if (payment.getExternalReference() == null)
            {
                log.warn("Mercado Pago payment {} has no external reference", paymentId);
                return;
            }

            Long orderId = Long.valueOf(payment.getExternalReference());

            orderRepository.findById(orderId).ifPresentOrElse(
                    order -> {
                        if (order.getStatus() == EOrderStatus.PENDING) {
                            order.setStatus(EOrderStatus.CONFIRMED);
                            orderRepository.save(order);
                            log.info("Order {} confirmed by Mercado Pago payment {}", orderId, paymentId);
                        } else {
                            log.info("Order {} is {} - it will not be confirmed again", orderId, order.getStatus());
                        }
                    },
                    () -> log.warn("Order {} not found for Mercado Pago payment {}", orderId, paymentId)
            );
        } catch (MPApiException ex) {
            log.warn("Mercado Pago rejected the payment lookup {}: {} - {}",
                    paymentId, ex.getStatusCode(), apiResponseContent(ex));
            throw new PaymentException("No se pudo consultar el pago en Mercado Pago");
        } catch (MPException ex) {
            log.error("Could not reach Mercado Pago to look up payment {}", paymentId, ex);
            throw new PaymentException("No se pudo conectar con Mercado Pago");
        }
    }

    private String apiResponseContent(MPApiException ex) {
        return ex.getApiResponse() == null ? ex.getMessage() : ex.getApiResponse().getContent();
    }

    private List<PreferenceItemRequest> toPreferenceItems(Order order) {
        return order.getItems()
                .stream()
                .map(this::toPreferenceItem)
                .toList();
    }

    private PreferenceItemRequest toPreferenceItem(OrderItem item) {
        return PreferenceItemRequest.builder()
                .title(item.getProduct().getName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .currencyId(CURRENCY)
                .build();
    }

    private PreferenceBackUrlsRequest backUrlsFor(Order order) {
        String url = FRONTEND_URL + "/orders/" + order.getId();

        return PreferenceBackUrlsRequest.builder()
                .success(url)
                .failure(url)
                .pending(url)
                .build();
    }

    private MercadoPagoStatusDTO disconnected(String message) {
        return MercadoPagoStatusDTO.builder()
                .connected(false)
                .message(message)
                .build();
    }
}
