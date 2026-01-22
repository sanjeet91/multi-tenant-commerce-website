package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.DecimalMin;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "order_id")
    private UUID orderId;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    @JsonIgnore
    private Tenant tenant;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    @JsonIgnore
    private Store store;
    
    @NotNull
    @Size(max = 128)
    @Column(name = "external_order_id", nullable = false)
    private String externalOrderId;
    
    @Size(max = 128)
    @Column(name = "external_order_number")
    private String externalOrderNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus orderStatus = OrderStatus.CREATED;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "financial_status", nullable = false)
    private FinancialStatus financialStatus = FinancialStatus.UNKNOWN;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "fulfillment_status", nullable = false)
    private FulfillmentOverallStatus fulfillmentStatus = FulfillmentOverallStatus.UNKNOWN;
    
    @Email
    @Size(max = 320)
    @Column(name = "customer_email")
    private String customerEmail;
    
    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "order_total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal orderTotalAmount = BigDecimal.ZERO;
    
    @Size(min = 3, max = 3)
    @Column(name = "currency", length = 3)
    private String currency;
    
    @Column(name = "order_created_at")
    private LocalDateTime orderCreatedAt;
    
    @Column(name = "order_updated_at")
    private LocalDateTime orderUpdatedAt;
    
    @Column(name = "ingested_at", nullable = false, updatable = false)
    private LocalDateTime ingestedAt;
    
    @Column(name = "raw_payload_json", columnDefinition = "TEXT")
    private String rawPayloadJson;
    
    @PrePersist
    protected void onCreate() {
        if (ingestedAt == null) {
            ingestedAt = LocalDateTime.now();
        }
    }
    
    public enum OrderStatus {
        CREATED, CANCELLED, CLOSED
    }
    
    public enum FinancialStatus {
        UNKNOWN, PENDING, PAID, PARTIALLY_PAID, REFUNDED, PARTIALLY_REFUNDED, VOIDED
    }
    
    public enum FulfillmentOverallStatus {
        UNFULFILLED, PARTIAL, FULFILLED, CANCELLED, UNKNOWN
    }
    

    public UUID getOrderId() {
        return orderId;
    }
    
    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }
    
    public Tenant getTenant() {
        return tenant;
    }
    
    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }
    
    public Store getStore() {
        return store;
    }
    
    public void setStore(Store store) {
        this.store = store;
    }
    
    public String getExternalOrderId() {
        return externalOrderId;
    }
    
    public void setExternalOrderId(String externalOrderId) {
        this.externalOrderId = externalOrderId;
    }
    
    public String getExternalOrderNumber() {
        return externalOrderNumber;
    }
    
    public void setExternalOrderNumber(String externalOrderNumber) {
        this.externalOrderNumber = externalOrderNumber;
    }
    
    public OrderStatus getOrderStatus() {
        return orderStatus;
    }
    
    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }
    
    public FinancialStatus getFinancialStatus() {
        return financialStatus;
    }
    
    public void setFinancialStatus(FinancialStatus financialStatus) {
        this.financialStatus = financialStatus;
    }
    
    public FulfillmentOverallStatus getFulfillmentStatus() {
        return fulfillmentStatus;
    }
    
    public void setFulfillmentStatus(FulfillmentOverallStatus fulfillmentStatus) {
        this.fulfillmentStatus = fulfillmentStatus;
    }
    
    public String getCustomerEmail() {
        return customerEmail;
    }
    
    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }
    
    public BigDecimal getOrderTotalAmount() {
        return orderTotalAmount;
    }
    
    public void setOrderTotalAmount(BigDecimal orderTotalAmount) {
        this.orderTotalAmount = orderTotalAmount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public LocalDateTime getOrderCreatedAt() {
        return orderCreatedAt;
    }
    
    public void setOrderCreatedAt(LocalDateTime orderCreatedAt) {
        this.orderCreatedAt = orderCreatedAt;
    }
    
    public LocalDateTime getOrderUpdatedAt() {
        return orderUpdatedAt;
    }
    
    public void setOrderUpdatedAt(LocalDateTime orderUpdatedAt) {
        this.orderUpdatedAt = orderUpdatedAt;
    }
    
    public LocalDateTime getIngestedAt() {
        return ingestedAt;
    }
    
    public void setIngestedAt(LocalDateTime ingestedAt) {
        this.ingestedAt = ingestedAt;
    }
    
    public String getRawPayloadJson() {
        return rawPayloadJson;
    }
    
    public void setRawPayloadJson(String rawPayloadJson) {
        this.rawPayloadJson = rawPayloadJson;
    }
}

