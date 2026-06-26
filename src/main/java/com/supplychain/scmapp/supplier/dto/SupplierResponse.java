package com.supplychain.scmapp.supplier.dto;

import com.supplychain.scmapp.supplier.model.SupplierStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierResponse {

    private Long id;
    private String supplierCode;
    private String companyName;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private String country;
    private SupplierStatus status;
    private Integer performanceRating;
    private String productCategories;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}