package com.deliveryapp.backend.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenceResponseDTO {

    private String initPoint;
    private String sandboxInitPoint;
}
