package com.deliveryapp.backend.complaint.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EComplaintReason {
    ORDER_NOT_DELIVERED("Pedido no entregado"),
    MISSING_OR_DAMAGED_ITEMS("Productos faltantes o en mal estado"),
    UNJUSTIFIED_CANCELLATION("Cancelación injustificada"),
    PAYMENT_ISSUE("Problema con el pago"),
    OTHER("Otro motivo");

    private final String label;
}