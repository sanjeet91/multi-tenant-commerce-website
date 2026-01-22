package com.example.demo.controller;

import com.example.demo.dto.FulfillmentDto;
import com.example.demo.dto.FulfillmentCreateRequest;
import com.example.demo.dto.PagedResponse;
import com.example.demo.service.FulfillmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/orders/{orderId}/fulfillments")
public class FulfillmentController {
    
    private final FulfillmentService fulfillmentService;
    
    public FulfillmentController(FulfillmentService fulfillmentService) {
        this.fulfillmentService = fulfillmentService;
    }
    
    @PostMapping
    public ResponseEntity<FulfillmentDto> createFulfillment(
            @PathVariable UUID orderId,
            @Valid @RequestBody FulfillmentCreateRequest request) {
        FulfillmentDto dto = fulfillmentService.create(orderId, request);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<PagedResponse<FulfillmentDto>> listFulfillments(
            @PathVariable UUID orderId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String carrier) {
        PagedResponse<FulfillmentDto> response = fulfillmentService.search(orderId, status, carrier, from, to, page, size, sort);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<FulfillmentDto>> searchFulfillmentsByExternal(
            @PathVariable UUID orderId,
            @RequestParam String externalFulfillmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        PagedResponse<FulfillmentDto> response = fulfillmentService.search(orderId, null, null, null, null, page, size, "updatedAt,desc");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{fulfillmentId}")
    public ResponseEntity<FulfillmentDto> getFulfillmentById(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId) {
        FulfillmentDto dto = fulfillmentService.getById(orderId, fulfillmentId);
        return ResponseEntity.ok(dto);
    }
    
    @PutMapping("/{fulfillmentId}")
    public ResponseEntity<FulfillmentDto> updateFulfillment(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody FulfillmentCreateRequest request) {
        FulfillmentDto dto = fulfillmentService.update(orderId, fulfillmentId, request);
        return ResponseEntity.ok(dto);
    }
    
    @PatchMapping("/{fulfillmentId}")
    public ResponseEntity<FulfillmentDto> patchFulfillment(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @RequestBody FulfillmentCreateRequest request) {
        FulfillmentDto dto = fulfillmentService.update(orderId, fulfillmentId, request);
        return ResponseEntity.ok(dto);
    }
    
    @DeleteMapping("/{fulfillmentId}")
    public ResponseEntity<Void> deleteFulfillment(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId) {
        fulfillmentService.delete(orderId, fulfillmentId);
        return ResponseEntity.noContent().build();
    }
}

