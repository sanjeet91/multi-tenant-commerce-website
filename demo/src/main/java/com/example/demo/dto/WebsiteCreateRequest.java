package com.example.demo.dto;

import jakarta.validation.constraints.Size;

public class WebsiteCreateRequest {
    @Size(min = 2, message = "Code must be at least 2 characters")
    private String code;
    
    @Size(min = 2, message = "Name must be at least 2 characters")
    private String name;
    
    private String platform;
    private String domain;
    private String status;
    
    public WebsiteCreateRequest() {}
    

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

