package com.deliveryapp.backend.payment.controller;

import com.deliveryapp.backend.payment.dto.MercadoPagoStatusDTO;
import com.deliveryapp.backend.payment.service.MercadoPagoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final MercadoPagoService mercadoPagoService;

    @GetMapping("/status")
    public ResponseEntity<MercadoPagoStatusDTO> getMercadoPagoStatus() {
        log.info("Checking Mercado Pago connection");

        MercadoPagoStatusDTO status = mercadoPagoService.checkConnection();

        log.info("Mercado Pago connected: {}", status.isConnected());

        return ResponseEntity.ok(status);
    }
}
