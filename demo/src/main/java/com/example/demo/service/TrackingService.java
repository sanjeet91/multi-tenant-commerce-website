package com.example.demo.service;

import com.example.demo.dto.TrackingDto;
import com.example.demo.dto.PagedResponse;
import com.example.demo.entity.Fulfillment;
import com.example.demo.entity.Tracking;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.FulfillmentRepository;
import com.example.demo.repository.TrackingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class TrackingService {
    
    private final TrackingRepository trackingRepository;
    private final FulfillmentRepository fulfillmentRepository;
    
    public TrackingService(TrackingRepository trackingRepository, FulfillmentRepository fulfillmentRepository) {
        this.trackingRepository = trackingRepository;
        this.fulfillmentRepository = fulfillmentRepository;
    }
    
    public TrackingDto create(UUID fulfillmentId, TrackingDto request) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found"));
        
        Tracking tracking = new Tracking();
        tracking.setTenant(fulfillment.getTenant());
        tracking.setFulfillment(fulfillment);
        tracking.setTrackingNumber(request.getTrackingNumber());
        tracking.setCarrier(request.getCarrier());
        tracking.setTrackingUrl(request.getTrackingUrl());
        if (request.getStatus() != null) {
            tracking.setTrackingStatus(Tracking.TrackingStatus.valueOf(request.getStatus()));
        }
        tracking.setIsPrimary(request.getIsPrimary() != null ? request.getIsPrimary() : false);
        tracking.setLastEventAt(request.getLastEventAt());
        
        tracking = trackingRepository.save(tracking);
        return toDto(tracking);
    }
    
    public TrackingDto getById(UUID fulfillmentId, UUID trackingId) {
        Tracking tracking = trackingRepository.findById(trackingId)
            .filter(t -> t.getFulfillment().getFulfillmentId().equals(fulfillmentId))
            .orElseThrow(() -> new ResourceNotFoundException("Tracking not found"));
        return toDto(tracking);
    }
    
    public PagedResponse<TrackingDto> search(UUID fulfillmentId, String status, String carrier,
                                             String trackingNumber,
                                             LocalDateTime from, LocalDateTime to,
                                             int page, int size, String sort) {
        Pageable pageable = createPageable(page, size, sort);
        Tracking.TrackingStatus statusEnum = status != null ? Tracking.TrackingStatus.valueOf(status) : null;
        Page<Tracking> pageResult = trackingRepository.search(fulfillmentId, statusEnum, carrier, 
                                                             trackingNumber, from, to, pageable);
        return new PagedResponse<>(
            pageResult.getContent().stream().map(this::toDto).toList(),
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements()
        );
    }
    
    public TrackingDto update(UUID fulfillmentId, UUID trackingId, TrackingDto request) {
        Tracking tracking = trackingRepository.findById(trackingId)
            .filter(t -> t.getFulfillment().getFulfillmentId().equals(fulfillmentId))
            .orElseThrow(() -> new ResourceNotFoundException("Tracking not found"));
        
        if (request.getCarrier() != null) {
            tracking.setCarrier(request.getCarrier());
        }
        if (request.getTrackingUrl() != null) {
            tracking.setTrackingUrl(request.getTrackingUrl());
        }
        if (request.getStatus() != null) {
            tracking.setTrackingStatus(Tracking.TrackingStatus.valueOf(request.getStatus()));
        }
        if (request.getIsPrimary() != null) {
            tracking.setIsPrimary(request.getIsPrimary());
        }
        if (request.getLastEventAt() != null) {
            tracking.setLastEventAt(request.getLastEventAt());
        }
        
        tracking = trackingRepository.save(tracking);
        return toDto(tracking);
    }
    
    public void delete(UUID fulfillmentId, UUID trackingId) {
        Tracking tracking = trackingRepository.findById(trackingId)
            .filter(t -> t.getFulfillment().getFulfillmentId().equals(fulfillmentId))
            .orElseThrow(() -> new ResourceNotFoundException("Tracking not found"));
        trackingRepository.delete(tracking);
    }
    
    private TrackingDto toDto(Tracking tracking) {
        TrackingDto dto = new TrackingDto();
        dto.setId(tracking.getTrackingId());
        dto.setFulfillmentId(tracking.getFulfillment().getFulfillmentId());
        dto.setTrackingNumber(tracking.getTrackingNumber());
        dto.setCarrier(tracking.getCarrier());
        dto.setTrackingUrl(tracking.getTrackingUrl());
        dto.setStatus(tracking.getTrackingStatus().name());
        dto.setIsPrimary(tracking.getIsPrimary());
        dto.setLastEventAt(tracking.getLastEventAt());
        dto.setCreatedAt(tracking.getCreatedAt());
        dto.setUpdatedAt(tracking.getUpdatedAt());
        return dto;
    }
    
    private Pageable createPageable(int page, int size, String sort) {
        Sort sortObj = Sort.by("updatedAt").descending();
        if (sort != null && !sort.isEmpty()) {
            String[] parts = sort.split(",");
            if (parts.length == 2) {
                Sort.Direction direction = parts[1].equalsIgnoreCase("asc") ? 
                    Sort.Direction.ASC : Sort.Direction.DESC;
                sortObj = Sort.by(direction, parts[0]);
            }
        }
        return PageRequest.of(page, size, sortObj);
    }
}

