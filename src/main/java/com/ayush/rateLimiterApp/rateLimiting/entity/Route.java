package com.ayush.rateLimiterApp.rateLimiting.entity;

import com.ayush.rateLimiterApp.rateLimiting.enums.HttpMethod;
import com.ayush.rateLimiterApp.tenantManagement.entity.Tenants;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "route",
    uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_tenant_method_path",
                columnNames = {"tenant_id", "http_method", "path"}
        )
    }
    )
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID routeId;

    @Column(nullable = false)
    private String path;

    @Column(nullable = false)
    private String backendUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HttpMethod httpMethod;

    @ManyToOne()
    @JoinColumn(name = "policy_id", nullable = false)
    private Policies policy;

    @ManyToOne()
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenants tenant;

    public UUID getRouteId() {
        return routeId;
    }

    public void setRouteId(UUID routeId) {
        this.routeId = routeId;
    }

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

    public Policies getPolicy() {
        return policy;
    }

    public void setPolicy(Policies policy) {
        this.policy = policy;
    }

    public Tenants getTenant() {
        return tenant;
    }

    public void setTenant(Tenants tenant) {
        this.tenant = tenant;
    }
}
