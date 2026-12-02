package com.deliveryapp.backend.payment.service;

import com.deliveryapp.backend.payment.dto.MercadoPagoStatusDTO;
import tools.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Service
@Slf4j
public class MercadoPagoService {

    private static final String API_URL = "https://api.mercadopago.com";

    private final String accessToken;
    private final RestClient restClient;

    public MercadoPagoService(@Value("${mercadopago.access-token:}") String accessToken) {
        this.accessToken = accessToken == null ? "" : accessToken.trim();
        this.restClient = RestClient.builder()
                .baseUrl(API_URL)
                .build();
    }

    public MercadoPagoStatusDTO checkConnection() {
        if (accessToken.isBlank()) {
            log.warn("Mercado Pago access token is not configured");
            return MercadoPagoStatusDTO.builder()
                    .connected(false)
                    .message("MERCADOPAGO_ACCESS_TOKEN no esta configurado")
                    .build();
        }

        try {
            JsonNode user = restClient.get()
                    .uri("/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(JsonNode.class);

            if (user == null) {
                return MercadoPagoStatusDTO.builder()
                        .connected(false)
                        .message("Mercado Pago no devolvio datos de la cuenta")
                        .build();
            }

            return MercadoPagoStatusDTO.builder()
                    .connected(true)
                    .userId(user.hasNonNull("id") ? user.get("id").asLong() : null)
                    .email(user.path("email").asText(null))
                    .build();
        } catch (RestClientResponseException ex) {
            log.warn("Mercado Pago rejected the connection check: {}", ex.getStatusCode());
            return MercadoPagoStatusDTO.builder()
                    .connected(false)
                    .message("Mercado Pago rechazo las credenciales (" + ex.getStatusCode().value() + ")")
                    .build();
        } catch (RestClientException ex) {
            log.error("Could not reach Mercado Pago", ex);
            return MercadoPagoStatusDTO.builder()
                    .connected(false)
                    .message("No se pudo conectar con Mercado Pago")
                    .build();
        }
    }
}
