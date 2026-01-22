package com.example.demo.service;

import com.example.demo.dto.OrderDto;
import com.example.demo.dto.OrderCreateRequest;
import com.example.demo.dto.PagedResponse;
import com.example.demo.entity.Order;
import com.example.demo.entity.Store;
import com.example.demo.entity.Tenant;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.StoreRepository;
import com.example.demo.repository.TenantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final StoreRepository storeRepository;
    private final TenantRepository tenantRepository;
    
    public OrderService(OrderRepository orderRepository, StoreRepository storeRepository,
                       TenantRepository tenantRepository) {
        this.orderRepository = orderRepository;
        this.storeRepository = storeRepository;
        this.tenantRepository = tenantRepository;
    }
    
    public OrderDto create(OrderCreateRequest request) {
        Tenant tenant = tenantRepository.findById(request.getOrgId())
            .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        Store store = storeRepository.findById(request.getWebsiteId())
            .filter(s -> s.getTenant().getTenantId().equals(request.getOrgId()))
            .orElseThrow(() -> new ResourceNotFoundException("Website not found"));
        

        Optional<Order> existing = orderRepository.findByTenant_TenantIdAndStore_StoreIdAndExternalOrderId(
            request.getOrgId(), request.getWebsiteId(), request.getExternalOrderId());
        
        Order order;
        if (existing.isPresent()) {
            order = existing.get();
        } else {
            order = new Order();
            order.setTenant(tenant);
            order.setStore(store);
            order.setExternalOrderId(request.getExternalOrderId());
        }
        
        if (request.getExternalOrderNumber() != null) {
            order.setExternalOrderNumber(request.getExternalOrderNumber());
        }
        if (request.getStatus() != null) {
            order.setOrderStatus(Order.OrderStatus.valueOf(request.getStatus()));
        }
        if (request.getFinancialStatus() != null) {
            order.setFinancialStatus(Order.FinancialStatus.valueOf(request.getFinancialStatus()));
        }
        if (request.getFulfillmentStatus() != null) {
            order.setFulfillmentStatus(Order.FulfillmentOverallStatus.valueOf(request.getFulfillmentStatus()));
        }
        order.setCustomerEmail(request.getCustomerEmail());
        order.setOrderTotalAmount(request.getOrderTotal() != null ? request.getOrderTotal() : BigDecimal.ZERO);
        order.setCurrency(request.getCurrency());
        order.setOrderCreatedAt(request.getOrderCreatedAt());
        if (request.getOrderUpdatedAt() != null) {
            order.setOrderUpdatedAt(request.getOrderUpdatedAt());
        } else {
            order.setOrderUpdatedAt(LocalDateTime.now());
        }
        
        order = orderRepository.save(order);
        return toDto(order);
    }
    
    public OrderDto getById(UUID orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return toDto(order);
    }
    
    public PagedResponse<OrderDto> search(UUID orgId, UUID websiteId,
                                         String status, String financialStatus, String fulfillmentStatus,
                                         LocalDateTime from, LocalDateTime to,
                                         int page, int size, String sort) {
        Pageable pageable = createPageable(page, size, sort);
        Order.OrderStatus statusEnum = status != null ? Order.OrderStatus.valueOf(status) : null;
        Order.FinancialStatus financialStatusEnum = financialStatus != null ? 
            Order.FinancialStatus.valueOf(financialStatus) : null;
        Order.FulfillmentOverallStatus fulfillmentStatusEnum = fulfillmentStatus != null ? 
            Order.FulfillmentOverallStatus.valueOf(fulfillmentStatus) : null;
        
        Page<Order> pageResult = orderRepository.search(orgId, websiteId, statusEnum, 
                                                       financialStatusEnum, fulfillmentStatusEnum,
                                                       from, to, pageable);
        return new PagedResponse<>(
            pageResult.getContent().stream().map(this::toDto).toList(),
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements()
        );
    }
    
    public PagedResponse<OrderDto> searchByExternal(UUID orgId, UUID websiteId,
                                                    String externalOrderId, String externalOrderNumber,
                                                    int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> pageResult = orderRepository.searchByExternal(orgId, websiteId, 
                                                                externalOrderId, externalOrderNumber, pageable);
        return new PagedResponse<>(
            pageResult.getContent().stream().map(this::toDto).toList(),
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements()
        );
    }
    
    public OrderDto update(UUID orderId, OrderCreateRequest request) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        
        if (request.getExternalOrderNumber() != null) {
            order.setExternalOrderNumber(request.getExternalOrderNumber());
        }
        if (request.getStatus() != null) {
            order.setOrderStatus(Order.OrderStatus.valueOf(request.getStatus()));
        }
        if (request.getFinancialStatus() != null) {
            order.setFinancialStatus(Order.FinancialStatus.valueOf(request.getFinancialStatus()));
        }
        if (request.getFulfillmentStatus() != null) {
            order.setFulfillmentStatus(Order.FulfillmentOverallStatus.valueOf(request.getFulfillmentStatus()));
        }
        order.setCustomerEmail(request.getCustomerEmail());
        if (request.getOrderTotal() != null) {
            order.setOrderTotalAmount(request.getOrderTotal());
        }
        order.setCurrency(request.getCurrency());
        order.setOrderCreatedAt(request.getOrderCreatedAt());
        order.setOrderUpdatedAt(request.getOrderUpdatedAt() != null ? 
                               request.getOrderUpdatedAt() : LocalDateTime.now());
        
        order = orderRepository.save(order);
        return toDto(order);
    }
    
    public void delete(UUID orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found");
        }
        orderRepository.deleteById(orderId);
    }
    
    private OrderDto toDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getOrderId());
        dto.setOrgId(order.getTenant().getTenantId());
        dto.setWebsiteId(order.getStore().getStoreId());
        dto.setExternalOrderId(order.getExternalOrderId());
        dto.setExternalOrderNumber(order.getExternalOrderNumber());
        dto.setStatus(order.getOrderStatus().name());
        dto.setFinancialStatus(order.getFinancialStatus().name());
        dto.setFulfillmentStatus(order.getFulfillmentStatus().name());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setOrderTotal(order.getOrderTotalAmount());
        dto.setCurrency(order.getCurrency());
        dto.setOrderCreatedAt(order.getOrderCreatedAt());
        dto.setOrderUpdatedAt(order.getOrderUpdatedAt());
        dto.setIngestedAt(order.getIngestedAt());
        dto.setCreatedAt(order.getIngestedAt());
        dto.setUpdatedAt(order.getOrderUpdatedAt());
        return dto;
    }
    
    private Pageable createPageable(int page, int size, String sort) {
        Sort sortObj = Sort.by("orderUpdatedAt").descending();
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

