package com.ayush.rateLimiterApp.routing.dto;

import com.ayush.rateLimiterApp.rateLimiting.enums.HttpMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class RoutingRequestDto {

    @NotBlank(message = "Path is required")
    private String path;

    @NotNull(message = "HTTP method is required")
    private HttpMethod httpMethod;

    @NotBlank(message = "Backend URL is required")
    @Pattern(
            regexp = "^https?://.+",
            message = "Backend URL must start with http:// or https://"
    )
    private String backendUrl;

    @NotNull(message = "Policy ID is required")
    private UUID policyId;

}