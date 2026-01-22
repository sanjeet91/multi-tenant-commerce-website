package com.example.demo.controller;

import com.example.demo.dto.TrackingDto;
import com.example.demo.dto.TrackingCreateRequest;
import com.example.demo.dto.PagedResponse;
import com.example.demo.service.TrackingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/fulfillments/{fulfillmentId}/tracking")
public class TrackingController {
    
    private final TrackingService trackingService;
    
    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }
    
    @PostMapping
    public ResponseEntity<TrackingDto> createTracking(
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody TrackingCreateRequest request) {
        TrackingDto dto = new TrackingDto();
        dto.setTrackingNumber(request.getTrackingNumber());
        dto.setCarrier(request.getCarrier());
        dto.setTrackingUrl(request.getTrackingUrl());
        dto.setStatus(request.getStatus());
        dto.setIsPrimary(request.getIsPrimary());
        dto.setLastEventAt(request.getLastEventAt());
        dto = trackingService.create(fulfillmentId, dto);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<PagedResponse<TrackingDto>> listTracking(
            @PathVariable UUID fulfillmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String carrier,
            @RequestParam(required = false) String trackingNumber) {
        PagedResponse<TrackingDto> response = trackingService.search(fulfillmentId, status, carrier, 
                                                                    trackingNumber, from, to, page, size, sort);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<TrackingDto>> searchTrackingByNumber(
            @PathVariable UUID fulfillmentId,
            @RequestParam String trackingNumber,
            @RequestParam(required = false) String carrier,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        PagedResponse<TrackingDto> response = trackingService.search(fulfillmentId, null, carrier, 
                                                                     trackingNumber, null, null, page, size, "updatedAt,desc");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{trackingId}")
    public ResponseEntity<TrackingDto> getTrackingById(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId) {
        TrackingDto dto = trackingService.getById(fulfillmentId, trackingId);
        return ResponseEntity.ok(dto);
    }
    
    @PutMapping("/{trackingId}")
    public ResponseEntity<TrackingDto> updateTracking(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingDto request) {
        TrackingDto dto = trackingService.update(fulfillmentId, trackingId, request);
        return ResponseEntity.ok(dto);
    }
    
    @PatchMapping("/{trackingId}")
    public ResponseEntity<TrackingDto> patchTracking(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @RequestBody TrackingDto request) {
        TrackingDto dto = trackingService.update(fulfillmentId, trackingId, request);
        return ResponseEntity.ok(dto);
    }
    
    @DeleteMapping("/{trackingId}")
    public ResponseEntity<Void> deleteTracking(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId) {
        trackingService.delete(fulfillmentId, trackingId);
        return ResponseEntity.noContent().build();
    }
}

