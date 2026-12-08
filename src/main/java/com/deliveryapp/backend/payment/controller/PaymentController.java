package com.deliveryapp.backend.payment.controller;

import com.deliveryapp.backend.common.services.AuthFacadeService;
import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.enums.EPaymentType;
import com.deliveryapp.backend.order.exception.OrderNotFoundException;
import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.repository.OrderRepository;
import com.deliveryapp.backend.payment.dto.MercadoPagoStatusDTO;
import com.deliveryapp.backend.payment.dto.PreferenceResponseDTO;
import com.deliveryapp.backend.payment.exception.PaymentException;
import com.deliveryapp.backend.payment.service.MercadoPagoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final MercadoPagoService mercadoPagoService;
    private final OrderRepository orderRepository;
    private final AuthFacadeService authFacadeService;

    @GetMapping("/status")
    public ResponseEntity<MercadoPagoStatusDTO> getMercadoPagoStatus() {
        log.info("Checking Mercado Pago connection");

        MercadoPagoStatusDTO status = mercadoPagoService.checkConnection();

        log.info("Mercado Pago connected: {}", status.isConnected());

        return ResponseEntity.ok(status);
    }

    @PostMapping("/checkout/{orderId}")
    public ResponseEntity<PreferenceResponseDTO> createCheckout(@PathVariable Long orderId) {
        log.info("Creating Mercado Pago checkout for order {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (!order.getConsumer().equals(authFacadeService.getCurrentUser())) {
            throw new OrderNotFoundException(orderId);
        }

        if (order.getPaymentType() != EPaymentType.PAGODIGITAL) {
            throw new PaymentException("El pedido no esta configurado como pago digital");
        }

        if (order.getStatus() != EOrderStatus.PENDING) {
            throw new PaymentException("Solo se puede pagar un pedido pendiente");
        }

        PreferenceResponseDTO preference = mercadoPagoService.createPreference(order);

        log.info("Created Mercado Pago checkout for order {}", orderId);

        return ResponseEntity.ok(preference);
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@RequestBody Map<String, Object> body) {
        log.info("Received Mercado Pago notification: {}", body);

        if (!"payment".equals(body.get("type")))
            return ResponseEntity.ok().build();

        Object data = body.get("data");

        if (!(data instanceof Map<?, ?> dataMap) || dataMap.get("id") == null)
            return ResponseEntity.ok().build();

        Long paymentId = Long.valueOf(dataMap.get("id").toString());

        try {
            mercadoPagoService.applyPayment(paymentId);
        } catch (Exception ex) {
            log.error("Could not process Mercado Pago payment {}", paymentId, ex);
            return ResponseEntity.internalServerError().build();
        }

        return ResponseEntity.ok().build();
    }
}
