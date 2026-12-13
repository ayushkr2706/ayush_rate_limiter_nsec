package com.ayush.rateLimiterApp.rateLimiting.identity;

import com.ayush.rateLimiterApp.rateLimiting.enums.IdentityType;

import java.util.UUID;

public class RateLimitIdentity {

    private final UUID tenantId;
    private final String identifier;
    private final IdentityType identityType;

    public RateLimitIdentity(UUID tenantId,
                             String identifier,
                             IdentityType identityType){
        this.tenantId = tenantId;
        this.identifier = identifier;
        this.identityType = identityType;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getIdentifier() {
        return identifier;
    }

    public IdentityType getIdentityType() {
        return identityType;
    }
}
