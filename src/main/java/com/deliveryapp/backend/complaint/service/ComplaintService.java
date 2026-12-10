package com.deliveryapp.backend.complaint.service;

import com.deliveryapp.backend.common.email.EmailService;
import com.deliveryapp.backend.common.pagination.PaginationQuery;
import com.deliveryapp.backend.common.pagination.PaginationResult;
import com.deliveryapp.backend.common.services.AuthFacadeService;
import com.deliveryapp.backend.complaint.dto.ComplaintResponseDTO;
import com.deliveryapp.backend.complaint.dto.CreateComplaintRequestDTO;
import com.deliveryapp.backend.complaint.dto.ResolveComplaintRequestDTO;
import com.deliveryapp.backend.complaint.enums.EComplaintStatus;
import com.deliveryapp.backend.complaint.exception.ComplaintNotFoundException;
import com.deliveryapp.backend.complaint.exception.InvalidComplaintException;
import com.deliveryapp.backend.complaint.mapper.ComplaintMapper;
import com.deliveryapp.backend.complaint.model.Complaint;
import com.deliveryapp.backend.complaint.repository.ComplaintRepository;
import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.exception.OrderNotFoundException;
import com.deliveryapp.backend.order.model.OrderHistory;
import com.deliveryapp.backend.order.model.OrderHistoryItem;
import com.deliveryapp.backend.order.repository.OrderHistoryRepository;
import com.deliveryapp.backend.product.exception.InvalidParameterSortByException;
import com.deliveryapp.backend.user.enums.ERole;
import com.deliveryapp.backend.user.exception.UserNotAuthorizedException;
import com.deliveryapp.backend.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final AuthFacadeService authFacadeService;
    private final EmailService emailService;

    @Transactional
    public ComplaintResponseDTO create(Long orderId, CreateComplaintRequestDTO dto) {
        User currentUser = authFacadeService.getCurrentUser();

        if (!currentUser.getRole().equals(ERole.ROLE_CONSUMER)) {
            throw new UserNotAuthorizedException("Solo los consumidores pueden enviar reclamos");
        }

        OrderHistory history = orderHistoryRepository.findByOriginalOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (!history.getConsumerId().equals(currentUser.getId())) {
            throw new UserNotAuthorizedException("No tenés permiso para reclamar sobre este pedido");
        }

        if (history.getStatus() != EOrderStatus.COMPLETED && history.getStatus() != EOrderStatus.CANCELLED) {
            throw new InvalidComplaintException("Solo podés solicitar ayuda en pedidos completados o cancelados");
        }

        if (complaintRepository.existsByOrderId(orderId)) {
            throw new InvalidComplaintException("Ya enviaste una solicitud de ayuda para este pedido");
        }

        List<OrderHistoryItem> historyItems = history.getItems() != null ? history.getItems() : List.of();
        List<Complaint.ComplaintItem> complaintItems = historyItems.stream()
                .map(item -> Complaint.ComplaintItem.builder()
                        .productId(item.productId())
                        .productName(item.productName())
                        .quantity(item.quantity())
                        .build())
                .toList();

        Complaint complaint = Complaint.builder()
                .consumer(currentUser)
                .orderHistory(history)
                .reason(dto.getReason())
                .description(dto.getDescription().trim())
                .contactEmail(dto.getContactEmail().trim())
                .status(EComplaintStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .orderId(history.getOriginalOrderId())
                .storeName(history.getStoreName())
                .orderStatus(history.getStatus().name())
                .paymentType(history.getPaymentType().name())
                .total(history.getTotal())
                .customerAddress(history.getCustomerAddress())
                .items(complaintItems)
                .build();

        return ComplaintMapper.toResponse(complaintRepository.save(complaint));
    }

    @Transactional(readOnly = true)
    public PaginationResult<ComplaintResponseDTO> findAll(EComplaintStatus status, PaginationQuery paginationQuery) {
        if (!authFacadeService.isRole(ERole.ROLE_ADMINISTRATOR)) {
            throw new UserNotAuthorizedException("Solo los administradores pueden ver los reclamos");
        }

        if (!(paginationQuery.getDirection().equalsIgnoreCase("asc")
                || paginationQuery.getDirection().equalsIgnoreCase("desc"))) {
            throw new InvalidParameterSortByException("Parametro direction solo acepta valores: asc , desc");
        }

        if (!(paginationQuery.getSortBy().equalsIgnoreCase("id")
                || paginationQuery.getSortBy().equalsIgnoreCase("createdAt")
                || paginationQuery.getSortBy().equalsIgnoreCase("status"))) {
            throw new InvalidParameterSortByException("Parametro sortBy solo acepta valores: id, createdAt, status");
        }

        PageRequest pageRequest = PageRequest.of(
                paginationQuery.getPage(),
                paginationQuery.getSize(),
                Sort.by(Sort.Direction.fromString(paginationQuery.getDirection()), paginationQuery.getSortBy())
        );

        Page<Complaint> page = (status != null)
                ? complaintRepository.findByStatus(status, pageRequest)
                : complaintRepository.findAll(pageRequest);

        return new PaginationResult<>(
                page.getContent().stream().map(ComplaintMapper::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Transactional
    public ComplaintResponseDTO resolve(Long id, ResolveComplaintRequestDTO dto) {
        if (!authFacadeService.isRole(ERole.ROLE_ADMINISTRATOR)) {
            throw new UserNotAuthorizedException("Solo los administradores pueden responder reclamos");
        }

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ComplaintNotFoundException(id));

        if (complaint.getStatus() == EComplaintStatus.RESOLVED) {
            throw new InvalidComplaintException("Este reclamo ya fue respondido y cerrado");
        }

        String respuesta = dto.getAdminResponse().trim();
        complaint.setAdminResponse(respuesta);
        complaint.setStatus(EComplaintStatus.RESOLVED);
        complaint.setResolvedAt(LocalDateTime.now());

        Complaint updated = complaintRepository.save(complaint);

        String consumerFullName = complaint.getConsumer().getName() + " " + complaint.getConsumer().getLastName();
        emailService.sendComplaintResolutionEmail(
                complaint.getContactEmail(),
                consumerFullName,
                complaint.getOrderId(),
                complaint.getStoreName(),
                complaint.getReason().getLabel(),
                respuesta
        );

        return ComplaintMapper.toResponse(updated);
    }
}