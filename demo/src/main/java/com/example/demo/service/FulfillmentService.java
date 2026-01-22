package com.example.demo.service;

import com.example.demo.dto.FulfillmentDto;
import com.example.demo.dto.FulfillmentCreateRequest;
import com.example.demo.dto.PagedResponse;
import com.example.demo.entity.Fulfillment;
import com.example.demo.entity.Order;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.FulfillmentRepository;
import com.example.demo.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class FulfillmentService {
    
    private final FulfillmentRepository fulfillmentRepository;
    private final OrderRepository orderRepository;
    
    public FulfillmentService(FulfillmentRepository fulfillmentRepository, OrderRepository orderRepository) {
        this.fulfillmentRepository = fulfillmentRepository;
        this.orderRepository = orderRepository;
    }
    
    public FulfillmentDto create(UUID orderId, FulfillmentCreateRequest request) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        

        Optional<Fulfillment> existing = fulfillmentRepository
            .findByTenant_TenantIdAndOrder_OrderIdAndExternalFulfillmentId(
                order.getTenant().getTenantId(), orderId, request.getExternalFulfillmentId());
        
        Fulfillment fulfillment;
        if (existing.isPresent()) {
            fulfillment = existing.get();
        } else {
            fulfillment = new Fulfillment();
            fulfillment.setTenant(order.getTenant());
            fulfillment.setOrder(order);
            fulfillment.setExternalFulfillmentId(request.getExternalFulfillmentId());
        }
        
        if (request.getStatus() != null) {
            fulfillment.setFulfillmentStatus(Fulfillment.FulfillmentStatus.valueOf(request.getStatus()));
        }
        fulfillment.setCarrier(request.getCarrier());
        fulfillment.setServiceLevel(request.getServiceLevel());
        fulfillment.setShippedAt(request.getShippedAt());
        fulfillment.setDeliveredAt(request.getDeliveredAt());
        
        fulfillment = fulfillmentRepository.save(fulfillment);
        return toDto(fulfillment);
    }
    
    public FulfillmentDto getById(UUID orderId, UUID fulfillmentId) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
            .filter(f -> f.getOrder().getOrderId().equals(orderId))
            .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found"));
        return toDto(fulfillment);
    }
    
    public PagedResponse<FulfillmentDto> search(UUID orderId, String status, String carrier,
                                                LocalDateTime from, LocalDateTime to,
                                                int page, int size, String sort) {
        Pageable pageable = createPageable(page, size, sort);
        Fulfillment.FulfillmentStatus statusEnum = status != null ? 
            Fulfillment.FulfillmentStatus.valueOf(status) : null;
        Page<Fulfillment> pageResult = fulfillmentRepository.search(orderId, statusEnum, carrier, from, to, pageable);
        return new PagedResponse<>(
            pageResult.getContent().stream().map(this::toDto).toList(),
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements()
        );
    }
    
    public FulfillmentDto update(UUID orderId, UUID fulfillmentId, FulfillmentCreateRequest request) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
            .filter(f -> f.getOrder().getOrderId().equals(orderId))
            .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found"));
        
        if (request.getStatus() != null) {
            fulfillment.setFulfillmentStatus(Fulfillment.FulfillmentStatus.valueOf(request.getStatus()));
        }
        fulfillment.setCarrier(request.getCarrier());
        fulfillment.setServiceLevel(request.getServiceLevel());
        fulfillment.setShippedAt(request.getShippedAt());
        fulfillment.setDeliveredAt(request.getDeliveredAt());
        
        fulfillment = fulfillmentRepository.save(fulfillment);
        return toDto(fulfillment);
    }
    
    public void delete(UUID orderId, UUID fulfillmentId) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
            .filter(f -> f.getOrder().getOrderId().equals(orderId))
            .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found"));
        fulfillmentRepository.delete(fulfillment);
    }
    
    private FulfillmentDto toDto(Fulfillment fulfillment) {
        FulfillmentDto dto = new FulfillmentDto();
        dto.setId(fulfillment.getFulfillmentId());
        dto.setOrderId(fulfillment.getOrder().getOrderId());
        dto.setExternalFulfillmentId(fulfillment.getExternalFulfillmentId());
        dto.setStatus(fulfillment.getFulfillmentStatus().name());
        dto.setCarrier(fulfillment.getCarrier());
        dto.setServiceLevel(fulfillment.getServiceLevel());
        dto.setShippedAt(fulfillment.getShippedAt());
        dto.setDeliveredAt(fulfillment.getDeliveredAt());
        dto.setCreatedAt(fulfillment.getCreatedAt());
        dto.setUpdatedAt(fulfillment.getUpdatedAt());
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

