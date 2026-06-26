package com.supplychain.scmapp.supplier.repository;

import com.supplychain.scmapp.supplier.model.Supplier;
import com.supplychain.scmapp.supplier.model.SupplierStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    Optional<Supplier> findByEmail(String email);

    Optional<Supplier> findBySupplierCode(String supplierCode);

    boolean existsByEmail(String email);

    Page<Supplier> findByStatus(SupplierStatus status, Pageable pageable);

    Page<Supplier> findByCompanyNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Supplier> findByCountryIgnoreCase(String country, Pageable pageable);
}