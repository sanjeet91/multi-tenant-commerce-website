package com.example.demo.repository;

import com.example.demo.entity.Tracking;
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
public interface TrackingRepository extends JpaRepository<Tracking, UUID> {
    Optional<Tracking> findByTenant_TenantIdAndTrackingNumber(UUID tenantId, String trackingNumber);
    
    @Query("SELECT t FROM Tracking t WHERE t.fulfillment.fulfillmentId = :fulfillmentId AND " +
           "(:status IS NULL OR t.trackingStatus = :status) AND " +
           "(:carrier IS NULL OR t.carrier = :carrier) AND " +
           "(:trackingNumber IS NULL OR t.trackingNumber = :trackingNumber) AND " +
           "(:from IS NULL OR t.updatedAt >= :from) AND " +
           "(:to IS NULL OR t.updatedAt <= :to)")
    Page<Tracking> search(@Param("fulfillmentId") UUID fulfillmentId,
                         @Param("status") Tracking.TrackingStatus status,
                         @Param("carrier") String carrier,
                         @Param("trackingNumber") String trackingNumber,
                         @Param("from") LocalDateTime from,
                         @Param("to") LocalDateTime to,
                         Pageable pageable);
}

