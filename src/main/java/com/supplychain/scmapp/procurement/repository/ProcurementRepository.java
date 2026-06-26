package com.supplychain.scmapp.procurement.repository;

import com.supplychain.scmapp.procurement.model.POStatus;
import com.supplychain.scmapp.procurement.model.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProcurementRepository extends JpaRepository<PurchaseOrder, Long> {

    Optional<PurchaseOrder> findByPoNumber(String poNumber);

    Page<PurchaseOrder> findByStatus(POStatus status, Pageable pageable);

    Page<PurchaseOrder> findBySupplierId(Long supplierId, Pageable pageable);

    @Query("SELECT SUM(p.totalAmount) FROM PurchaseOrder p WHERE p.status = 'APPROVED' OR p.status = 'ORDERED'")
    Double getTotalPendingSpend();

    @Query("SELECT SUM(p.totalAmount) FROM PurchaseOrder p WHERE p.status = 'RECEIVED'")
    Double getTotalReceivedSpend();
}