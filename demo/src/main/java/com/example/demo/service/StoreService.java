package com.example.demo.service;

import com.example.demo.dto.WebsiteDto;
import com.example.demo.dto.PagedResponse;
import com.example.demo.entity.Store;
import com.example.demo.entity.Tenant;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.StoreRepository;
import com.example.demo.repository.TenantRepository;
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
public class StoreService {
    
    private final StoreRepository storeRepository;
    private final TenantRepository tenantRepository;
    
    public StoreService(StoreRepository storeRepository, TenantRepository tenantRepository) {
        this.storeRepository = storeRepository;
        this.tenantRepository = tenantRepository;
    }
    
    public WebsiteDto create(UUID orgId, WebsiteDto request) {
        Tenant tenant = tenantRepository.findById(orgId)
            .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + orgId));
        
        Store store = new Store();
        store.setTenant(tenant);
        store.setStoreCode(request.getCode());
        store.setStoreName(request.getName());
        if (request.getPlatform() != null) {
            store.setPlatform(Store.Platform.valueOf(request.getPlatform()));
        }
        store.setDomain(request.getDomain());
        if (request.getStatus() != null) {
            store.setStatus(Store.StoreStatus.valueOf(request.getStatus()));
        }
        store = storeRepository.save(store);
        return toDto(store);
    }
    
    public WebsiteDto getById(UUID orgId, UUID websiteId) {
        Store store = storeRepository.findById(websiteId)
            .filter(s -> s.getTenant().getTenantId().equals(orgId))
            .orElseThrow(() -> new ResourceNotFoundException("Website not found"));
        return toDto(store);
    }
    
    public PagedResponse<WebsiteDto> search(UUID orgId, String status, String platform,
                                           String code, String domain,
                                           LocalDateTime from, LocalDateTime to,
                                           int page, int size, String sort) {
        Pageable pageable = createPageable(page, size, sort);
        Store.StoreStatus statusEnum = status != null ? Store.StoreStatus.valueOf(status) : null;
        Store.Platform platformEnum = platform != null ? Store.Platform.valueOf(platform) : null;
        Page<Store> pageResult = storeRepository.search(orgId, statusEnum, platformEnum, 
                                                        code, domain, from, to, pageable);
        return new PagedResponse<>(
            pageResult.getContent().stream().map(this::toDto).toList(),
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements()
        );
    }
    
    public WebsiteDto update(UUID orgId, UUID websiteId, WebsiteDto request) {
        Store store = storeRepository.findById(websiteId)
            .filter(s -> s.getTenant().getTenantId().equals(orgId))
            .orElseThrow(() -> new ResourceNotFoundException("Website not found"));
        store.setStoreCode(request.getCode());
        store.setStoreName(request.getName());
        if (request.getPlatform() != null) {
            store.setPlatform(Store.Platform.valueOf(request.getPlatform()));
        }
        store.setDomain(request.getDomain());
        if (request.getStatus() != null) {
            store.setStatus(Store.StoreStatus.valueOf(request.getStatus()));
        }
        store = storeRepository.save(store);
        return toDto(store);
    }
    
    public void delete(UUID orgId, UUID websiteId) {
        Store store = storeRepository.findById(websiteId)
            .filter(s -> s.getTenant().getTenantId().equals(orgId))
            .orElseThrow(() -> new ResourceNotFoundException("Website not found"));
        storeRepository.delete(store);
    }
    
    private WebsiteDto toDto(Store store) {
        WebsiteDto dto = new WebsiteDto();
        dto.setId(store.getStoreId());
        dto.setOrgId(store.getTenant().getTenantId());
        dto.setCode(store.getStoreCode());
        dto.setName(store.getStoreName());
        dto.setPlatform(store.getPlatform().name());
        dto.setDomain(store.getDomain());
        dto.setStatus(store.getStatus().name());
        dto.setCreatedAt(store.getCreatedAt());
        dto.setUpdatedAt(store.getUpdatedAt());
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

