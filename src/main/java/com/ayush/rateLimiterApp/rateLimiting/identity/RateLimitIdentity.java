package com.ayush.rateLimiterApp.rateLimiting.identity;

import com.ayush.rateLimiterApp.rateLimiting.enums.IdentityType;

import java.util.UUID;

public class RateLimitIdentity {

    private final UUID tenantId;
    private final String identifier;    //Which specific user/IP/tenant are we limiting
    private final IdentityType identityType;    //what type of identity are we using like ip or userId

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
