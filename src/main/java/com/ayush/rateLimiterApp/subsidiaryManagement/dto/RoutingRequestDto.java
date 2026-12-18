package com.ayush.rateLimiterApp.subsidiaryManagement.dto;

import com.ayush.rateLimiterApp.rateLimiting.enums.HttpMethod;

import java.util.UUID;

public class RoutingRequestDto {

    private String path;
    private String backendUrl;
    private HttpMethod httpMethod;
    private UUID policyId;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getBackendUrl() {
        return backendUrl;
    }

    public void setBackendUrl(String backendUrl) {
        this.backendUrl = backendUrl;
    }

    public HttpMethod getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(HttpMethod httpMethod) {
        this.httpMethod = httpMethod;
    }

    public UUID getPolicyId() {
        return policyId;
    }

    public void setPolicyId(UUID policyId) {
        this.policyId = policyId;
    }
}
