package com.example.demo.repository;

import com.example.demo.entity.Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StoreRepository extends JpaRepository<Store, UUID> {
    Optional<Store> findByTenant_TenantIdAndStoreCode(UUID tenantId, String storeCode);
    
    @Query("SELECT s FROM Store s WHERE s.tenant.tenantId = :tenantId AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:platform IS NULL OR s.platform = :platform) AND " +
           "(:code IS NULL OR s.storeCode = :code) AND " +
           "(:domain IS NULL OR s.storeName LIKE CONCAT('%', :domain, '%')) AND " +
           "(:from IS NULL OR s.createdAt >= :from) AND " +
           "(:to IS NULL OR s.createdAt <= :to)")
    Page<Store> search(@Param("tenantId") UUID tenantId,
                      @Param("status") Store.StoreStatus status,
                      @Param("platform") Store.Platform platform,
                      @Param("code") String code,
                      @Param("domain") String domain,
                      @Param("from") LocalDateTime from,
                      @Param("to") LocalDateTime to,
                      Pageable pageable);
}

