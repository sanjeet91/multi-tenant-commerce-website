package com.example.demo.controller;

import com.example.demo.dto.OrderDto;
import com.example.demo.dto.OrderCreateRequest;
import com.example.demo.dto.PagedResponse;
import com.example.demo.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        OrderDto dto = orderService.create(request);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<PagedResponse<OrderDto>> searchOrders(
            @RequestParam UUID orgId,
            @RequestParam(required = false) UUID websiteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String financialStatus,
            @RequestParam(required = false) String fulfillmentStatus) {
        PagedResponse<OrderDto> response = orderService.search(orgId, websiteId, status, financialStatus, 
                                                               fulfillmentStatus, from, to, page, size, sort);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<OrderDto>> searchOrderByExternal(
            @RequestParam UUID orgId,
            @RequestParam(required = false) UUID websiteId,
            @RequestParam(required = false) String externalOrderId,
            @RequestParam(required = false) String externalOrderNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        PagedResponse<OrderDto> response = orderService.searchByExternal(orgId, websiteId, 
                                                                        externalOrderId, externalOrderNumber, 
                                                                        page, size);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable UUID orderId) {
        OrderDto dto = orderService.getById(orderId);
        return ResponseEntity.ok(dto);
    }
    
    @PutMapping("/{orderId}")
    public ResponseEntity<OrderDto> updateOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody OrderCreateRequest request) {
        OrderDto dto = orderService.update(orderId, request);
        return ResponseEntity.ok(dto);
    }
    
    @PatchMapping("/{orderId}")
    public ResponseEntity<OrderDto> patchOrder(
            @PathVariable UUID orderId,
            @RequestBody OrderCreateRequest request) {
        OrderDto dto = orderService.update(orderId, request);
        return ResponseEntity.ok(dto);
    }
    
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID orderId) {
        orderService.delete(orderId);
        return ResponseEntity.noContent().build();
    }
}

