package com.deliveryapp.backend.complaint.controller;

import com.deliveryapp.backend.common.pagination.PaginationQuery;
import com.deliveryapp.backend.common.pagination.PaginationResult;
import com.deliveryapp.backend.complaint.dto.ComplaintResponseDTO;
import com.deliveryapp.backend.complaint.dto.ResolveComplaintRequestDTO;
import com.deliveryapp.backend.complaint.enums.EComplaintStatus;
import com.deliveryapp.backend.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/complaints")
@RequiredArgsConstructor
public class AdminComplaintController {

    private final ComplaintService complaintService;

    @GetMapping
    public ResponseEntity<PaginationResult<ComplaintResponseDTO>> findAll(
            @RequestParam(required = false) EComplaintStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        PaginationQuery query = new PaginationQuery(page, size, sortBy, direction);
        return ResponseEntity.ok(complaintService.findAll(status, query));
    }

    @PatchMapping("/{id}/resolve")
    public ResponseEntity<ComplaintResponseDTO> resolve(
            @PathVariable Long id,
            @Valid @RequestBody ResolveComplaintRequestDTO dto
    ) {
        return ResponseEntity.ok(complaintService.resolve(id, dto));
    }
}