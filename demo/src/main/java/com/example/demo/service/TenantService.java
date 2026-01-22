package com.example.demo.service;

import com.example.demo.dto.OrganizationDto;
import com.example.demo.dto.OrganizationCreateRequest;
import com.example.demo.dto.PagedResponse;
import com.example.demo.entity.Tenant;
import com.example.demo.exception.ResourceNotFoundException;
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
public class TenantService {
    
    private final TenantRepository tenantRepository;
    
    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }
    
    public OrganizationDto create(OrganizationCreateRequest request) {
        Tenant tenant = new Tenant();
        tenant.setTenantName(request.getName());
        if (request.getStatus() != null) {
            tenant.setStatus(Tenant.TenantStatus.valueOf(request.getStatus()));
        }
        tenant = tenantRepository.save(tenant);
        return toDto(tenant);
    }
    
    public OrganizationDto getById(UUID id) {
        Tenant tenant = tenantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
        return toDto(tenant);
    }
    
    public PagedResponse<OrganizationDto> search(String status, String name, 
                                                LocalDateTime from, LocalDateTime to,
                                                int page, int size, String sort) {
        Pageable pageable = createPageable(page, size, sort);
        Tenant.TenantStatus statusEnum = status != null ? Tenant.TenantStatus.valueOf(status) : null;
        Page<Tenant> pageResult = tenantRepository.search(statusEnum, name, from, to, pageable);
        return new PagedResponse<>(
            pageResult.getContent().stream().map(this::toDto).toList(),
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements()
        );
    }
    
    public OrganizationDto update(UUID id, OrganizationCreateRequest request) {
        Tenant tenant = tenantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
        tenant.setTenantName(request.getName());
        if (request.getStatus() != null) {
            tenant.setStatus(Tenant.TenantStatus.valueOf(request.getStatus()));
        }
        tenant = tenantRepository.save(tenant);
        return toDto(tenant);
    }
    
    public void delete(UUID id) {
        if (!tenantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Organization not found with id: " + id);
        }
        tenantRepository.deleteById(id);
    }
    
    private OrganizationDto toDto(Tenant tenant) {
        OrganizationDto dto = new OrganizationDto();
        dto.setId(tenant.getTenantId());
        dto.setName(tenant.getTenantName());
        dto.setStatus(tenant.getStatus().name());
        dto.setCreatedAt(tenant.getCreatedAt());
        dto.setUpdatedAt(tenant.getUpdatedAt());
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

