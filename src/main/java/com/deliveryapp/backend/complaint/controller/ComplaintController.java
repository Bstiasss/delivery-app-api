package com.deliveryapp.backend.complaint.controller;

import com.deliveryapp.backend.complaint.dto.ComplaintResponseDTO;
import com.deliveryapp.backend.complaint.dto.CreateComplaintRequestDTO;
import com.deliveryapp.backend.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders/{orderId}/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    public ResponseEntity<ComplaintResponseDTO> create(
            @PathVariable Long orderId,
            @Valid @RequestBody CreateComplaintRequestDTO dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complaintService.create(orderId, dto));
    }
}