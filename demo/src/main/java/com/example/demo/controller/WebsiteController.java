package com.example.demo.controller;

import com.example.demo.dto.WebsiteDto;
import com.example.demo.dto.WebsiteCreateRequest;
import com.example.demo.dto.PagedResponse;
import com.example.demo.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/organizations/{orgId}/websites")
public class WebsiteController {
    
    private final StoreService storeService;
    
    public WebsiteController(StoreService storeService) {
        this.storeService = storeService;
    }
    
    @PostMapping
    public ResponseEntity<WebsiteDto> createWebsite(
            @PathVariable UUID orgId,
            @Valid @RequestBody WebsiteCreateRequest request) {
        WebsiteDto dto = new WebsiteDto();
        dto.setCode(request.getCode());
        dto.setName(request.getName());
        dto.setPlatform(request.getPlatform());
        dto.setDomain(request.getDomain());
        dto.setStatus(request.getStatus());
        dto = storeService.create(orgId, dto);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<PagedResponse<WebsiteDto>> listWebsites(
            @PathVariable UUID orgId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String domain) {
        PagedResponse<WebsiteDto> response = storeService.search(orgId, status, platform, code, domain, from, to, page, size, sort);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<WebsiteDto>> searchWebsites(
            @PathVariable UUID orgId,
            @RequestParam(required = false) UUID websiteId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String domain,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        PagedResponse<WebsiteDto> response = storeService.search(orgId, null, null, code, domain, null, null, page, size, "updatedAt,desc");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{websiteId}")
    public ResponseEntity<WebsiteDto> getWebsiteById(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId) {
        WebsiteDto dto = storeService.getById(orgId, websiteId);
        return ResponseEntity.ok(dto);
    }
    
    @PutMapping("/{websiteId}")
    public ResponseEntity<WebsiteDto> updateWebsite(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @Valid @RequestBody WebsiteDto request) {
        WebsiteDto dto = storeService.update(orgId, websiteId, request);
        return ResponseEntity.ok(dto);
    }
    
    @PatchMapping("/{websiteId}")
    public ResponseEntity<WebsiteDto> patchWebsite(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @RequestBody WebsiteDto request) {
        WebsiteDto dto = storeService.update(orgId, websiteId, request);
        return ResponseEntity.ok(dto);
    }
    
    @DeleteMapping("/{websiteId}")
    public ResponseEntity<Void> deleteWebsite(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId) {
        storeService.delete(orgId, websiteId);
        return ResponseEntity.noContent().build();
    }
}

