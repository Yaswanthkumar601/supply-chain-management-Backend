package com.supplychain.scmapp.supplier.service;

import com.supplychain.scmapp.common.exception.ResourceNotFoundException;
import com.supplychain.scmapp.supplier.dto.SupplierRequest;
import com.supplychain.scmapp.supplier.dto.SupplierResponse;
import com.supplychain.scmapp.supplier.model.Supplier;
import com.supplychain.scmapp.supplier.model.SupplierStatus;
import com.supplychain.scmapp.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierResponse addSupplier(SupplierRequest request) {
        if (supplierRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Supplier with this email already exists");
        }

        Supplier supplier = Supplier.builder()
                .companyName(request.getCompanyName())
                .contactPerson(request.getContactPerson())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .country(request.getCountry())
                .performanceRating(request.getPerformanceRating() != null ? request.getPerformanceRating() : 0)
                .productCategories(request.getProductCategories())
                .notes(request.getNotes())
                .status(SupplierStatus.ACTIVE)
                .build();

        return mapToResponse(supplierRepository.save(supplier));
    }

    public Page<SupplierResponse> getAllSuppliers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("companyName").ascending());
        return supplierRepository.findAll(pageable).map(this::mapToResponse);
    }

    public SupplierResponse getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));
        return mapToResponse(supplier);
    }

    public SupplierResponse getSupplierByCode(String code) {
        Supplier supplier = supplierRepository.findBySupplierCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "code", code));
        return mapToResponse(supplier);
    }

    public SupplierResponse updateSupplier(Long id, SupplierRequest request) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));

        supplier.setCompanyName(request.getCompanyName());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setPhone(request.getPhone());
        supplier.setAddress(request.getAddress());
        supplier.setCountry(request.getCountry());
        supplier.setProductCategories(request.getProductCategories());
        supplier.setNotes(request.getNotes());
        if (request.getPerformanceRating() != null) {
            supplier.setPerformanceRating(request.getPerformanceRating());
        }

        return mapToResponse(supplierRepository.save(supplier));
    }

    public SupplierResponse updateSupplierStatus(Long id, String status) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));

        try {
            supplier.setStatus(SupplierStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }

        return mapToResponse(supplierRepository.save(supplier));
    }

    public SupplierResponse rateSupplier(Long id, Integer rating) {
        if (rating < 0 || rating > 5) {
            throw new RuntimeException("Rating must be between 0 and 5");
        }

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));

        supplier.setPerformanceRating(rating);
        return mapToResponse(supplierRepository.save(supplier));
    }

    public Page<SupplierResponse> getSuppliersByStatus(String status, int page, int size) {
        try {
            SupplierStatus supplierStatus = SupplierStatus.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by("companyName").ascending());
            return supplierRepository.findByStatus(supplierStatus, pageable).map(this::mapToResponse);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }
    }

    public Page<SupplierResponse> searchSuppliers(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("companyName").ascending());
        return supplierRepository.findByCompanyNameContainingIgnoreCase(name, pageable)
                .map(this::mapToResponse);
    }

    public void deleteSupplier(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new ResourceNotFoundException("Supplier", "id", id);
        }
        supplierRepository.deleteById(id);
    }

    private SupplierResponse mapToResponse(Supplier supplier) {
        return SupplierResponse.builder()
                .id(supplier.getId())
                .supplierCode(supplier.getSupplierCode())
                .companyName(supplier.getCompanyName())
                .contactPerson(supplier.getContactPerson())
                .email(supplier.getEmail())
                .phone(supplier.getPhone())
                .address(supplier.getAddress())
                .country(supplier.getCountry())
                .status(supplier.getStatus())
                .performanceRating(supplier.getPerformanceRating())
                .productCategories(supplier.getProductCategories())
                .notes(supplier.getNotes())
                .createdAt(supplier.getCreatedAt())
                .updatedAt(supplier.getUpdatedAt())
                .build();
    }
}