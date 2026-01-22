package com.example.demo.dto;

import jakarta.validation.constraints.Size;

public class OrganizationCreateRequest {
    private String externalId;
    
    @Size(min = 2, message = "Name must be at least 2 characters")
    private String name;
    
    private String status;
    
    public OrganizationCreateRequest() {}
    

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

