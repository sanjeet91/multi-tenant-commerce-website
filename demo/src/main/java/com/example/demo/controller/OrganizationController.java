package com.example.demo.controller;

import com.example.demo.dto.OrganizationDto;
import com.example.demo.dto.OrganizationCreateRequest;
import com.example.demo.dto.PagedResponse;
import com.example.demo.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/organizations")
public class OrganizationController {
    
    private final TenantService tenantService;
    
    public OrganizationController(TenantService tenantService) {
        this.tenantService = tenantService;
    }
    
    @PostMapping
    public ResponseEntity<OrganizationDto> createOrganization(
            @Valid @RequestBody OrganizationCreateRequest request) {
        OrganizationDto dto = tenantService.create(request);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<PagedResponse<OrganizationDto>> listOrganizations(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String name) {
        PagedResponse<OrganizationDto> response = tenantService.search(status, name, from, to, page, size, sort);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<OrganizationDto>> searchOrganizationsByRef(
            @RequestParam(required = false) String externalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        // Simplified search - can be enhanced
        PagedResponse<OrganizationDto> response = tenantService.search(null, null, null, null, page, size, "updatedAt,desc");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<OrganizationDto> getOrganizationById(@PathVariable UUID id) {
        OrganizationDto dto = tenantService.getById(id);
        return ResponseEntity.ok(dto);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<OrganizationDto> updateOrganization(
            @PathVariable UUID id,
            @Valid @RequestBody OrganizationCreateRequest request) {
        OrganizationDto dto = tenantService.update(id, request);
        return ResponseEntity.ok(dto);
    }
    
    @PatchMapping("/{id}")
    public ResponseEntity<OrganizationDto> patchOrganization(
            @PathVariable UUID id,
            @RequestBody OrganizationCreateRequest request) {
        OrganizationDto dto = tenantService.update(id, request);
        return ResponseEntity.ok(dto);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrganization(@PathVariable UUID id) {
        tenantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

