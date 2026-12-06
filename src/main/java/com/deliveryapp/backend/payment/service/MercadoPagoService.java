package com.deliveryapp.backend.payment.service;

import com.deliveryapp.backend.order.model.Order;
import com.deliveryapp.backend.order.model.OrderItem;
import com.deliveryapp.backend.payment.dto.MercadoPagoStatusDTO;
import com.deliveryapp.backend.payment.dto.PreferenceResponseDTO;
import com.deliveryapp.backend.payment.exception.PaymentException;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.client.user.UserClient;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.preference.Preference;
import com.mercadopago.resources.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class MercadoPagoService {

    private static final String CURRENCY = "ARS";
    private static final String FRONTEND_URL = "http://localhost:4200";

    private final String accessToken;
    private final UserClient userClient;
    private final PreferenceClient preferenceClient;

    public MercadoPagoService(@Value("${mercadopago.access-token:}") String accessToken) {
        this.accessToken = accessToken == null ? "" : accessToken.trim();

        if (!this.accessToken.isBlank()) {
            MercadoPagoConfig.setAccessToken(this.accessToken);
        }

        this.userClient = new UserClient();
        this.preferenceClient = new PreferenceClient();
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

        PreferenceRequest request = PreferenceRequest.builder()
                .items(toPreferenceItems(order))
                .externalReference(order.getId().toString())
                .backUrls(backUrlsFor(order))
                .build();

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
