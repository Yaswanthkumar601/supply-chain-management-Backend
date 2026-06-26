package com.supplychain.scmapp.procurement.service;

import com.supplychain.scmapp.common.exception.ResourceNotFoundException;
import com.supplychain.scmapp.procurement.dto.ApprovalRequest;
import com.supplychain.scmapp.procurement.dto.ProcurementRequest;
import com.supplychain.scmapp.procurement.dto.ProcurementResponse;
import com.supplychain.scmapp.procurement.model.POStatus;
import com.supplychain.scmapp.procurement.model.PurchaseOrder;
import com.supplychain.scmapp.procurement.repository.ProcurementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProcurementService {

    private final ProcurementRepository procurementRepository;

    public ProcurementResponse createPO(ProcurementRequest request) {
        PurchaseOrder po = PurchaseOrder.builder()
                .supplierId(request.getSupplierId())
                .supplierName(request.getSupplierName())
                .itemDescription(request.getItemDescription())
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .totalAmount(request.getQuantity() * request.getUnitPrice())
                .deliveryAddress(request.getDeliveryAddress())
                .expectedDeliveryDate(request.getExpectedDeliveryDate())
                .notes(request.getNotes())
                .status(POStatus.DRAFT)
                .build();

        return mapToResponse(procurementRepository.save(po));
    }

    public Page<ProcurementResponse> getAllPOs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return procurementRepository.findAll(pageable).map(this::mapToResponse);
    }

    public ProcurementResponse getPOById(Long id) {
        PurchaseOrder po = procurementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));
        return mapToResponse(po);
    }

    public ProcurementResponse getPOByNumber(String poNumber) {
        PurchaseOrder po = procurementRepository.findByPoNumber(poNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "poNumber", poNumber));
        return mapToResponse(po);
    }

    public ProcurementResponse submitPO(Long id) {
        PurchaseOrder po = procurementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));

        if (po.getStatus() != POStatus.DRAFT) {
            throw new RuntimeException("Only DRAFT purchase orders can be submitted");
        }

        po.setStatus(POStatus.SUBMITTED);
        return mapToResponse(procurementRepository.save(po));
    }

    public ProcurementResponse approvePO(Long id, ApprovalRequest request) {
        PurchaseOrder po = procurementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));

        if (po.getStatus() != POStatus.SUBMITTED) {
            throw new RuntimeException("Only SUBMITTED purchase orders can be approved");
        }

        po.setStatus(POStatus.APPROVED);
        po.setApprovedBy(request.getApprovedBy());
        po.setApprovedAt(LocalDateTime.now());
        if (request.getNotes() != null)
            po.setNotes(request.getNotes());

        return mapToResponse(procurementRepository.save(po));
    }

    public ProcurementResponse rejectPO(Long id, String reason) {
        PurchaseOrder po = procurementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));

        if (po.getStatus() != POStatus.SUBMITTED) {
            throw new RuntimeException("Only SUBMITTED purchase orders can be rejected");
        }

        po.setStatus(POStatus.REJECTED);
        po.setRejectionReason(reason);
        return mapToResponse(procurementRepository.save(po));
    }

    public ProcurementResponse markAsOrdered(Long id) {
        PurchaseOrder po = procurementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));

        if (po.getStatus() != POStatus.APPROVED) {
            throw new RuntimeException("Only APPROVED purchase orders can be marked as ordered");
        }

        po.setStatus(POStatus.ORDERED);
        return mapToResponse(procurementRepository.save(po));
    }

    public ProcurementResponse markAsReceived(Long id) {
        PurchaseOrder po = procurementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));

        if (po.getStatus() != POStatus.ORDERED) {
            throw new RuntimeException("Only ORDERED purchase orders can be marked as received");
        }

        po.setStatus(POStatus.RECEIVED);
        return mapToResponse(procurementRepository.save(po));
    }

    public ProcurementResponse cancelPO(Long id) {
        PurchaseOrder po = procurementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));

        if (po.getStatus() == POStatus.RECEIVED) {
            throw new RuntimeException("Cannot cancel a received purchase order");
        }
        if (po.getStatus() == POStatus.CANCELLED) {
            throw new RuntimeException("Purchase order is already cancelled");
        }

        po.setStatus(POStatus.CANCELLED);
        return mapToResponse(procurementRepository.save(po));
    }

    public Page<ProcurementResponse> getPOsByStatus(String status, int page, int size) {
        try {
            POStatus poStatus = POStatus.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            return procurementRepository.findByStatus(poStatus, pageable).map(this::mapToResponse);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }
    }

    public Page<ProcurementResponse> getPOsBySupplier(Long supplierId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return procurementRepository.findBySupplierId(supplierId, pageable).map(this::mapToResponse);
    }

    private ProcurementResponse mapToResponse(PurchaseOrder po) {
        return ProcurementResponse.builder()
                .id(po.getId())
                .poNumber(po.getPoNumber())
                .supplierId(po.getSupplierId())
                .supplierName(po.getSupplierName())
                .itemDescription(po.getItemDescription())
                .quantity(po.getQuantity())
                .unitPrice(po.getUnitPrice())
                .totalAmount(po.getTotalAmount())
                .deliveryAddress(po.getDeliveryAddress())
                .expectedDeliveryDate(po.getExpectedDeliveryDate())
                .status(po.getStatus())
                .approvedBy(po.getApprovedBy())
                .approvedAt(po.getApprovedAt())
                .rejectionReason(po.getRejectionReason())
                .notes(po.getNotes())
                .createdAt(po.getCreatedAt())
                .updatedAt(po.getUpdatedAt())
                .build();
    }
}