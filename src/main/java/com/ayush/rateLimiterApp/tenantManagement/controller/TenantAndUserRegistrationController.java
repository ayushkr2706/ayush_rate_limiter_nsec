package com.ayush.rateLimiterApp.tenantManagement.controller;

import com.ayush.rateLimiterApp.tenantManagement.dto.RegistrationRequestDto;
import com.ayush.rateLimiterApp.tenantManagement.dto.RegistrationResponseDto;
import com.ayush.rateLimiterApp.tenantManagement.service.TenantAndUserRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class TenantAndUserRegistrationController {

    //The Tenant Controller is responsible only for the registration of the tenant
    //along with the OWNER.
    private final TenantAndUserRegistrationService tenantAndUserRegistrationService;

    public TenantAndUserRegistrationController(TenantAndUserRegistrationService tenantAndUserRegistrationService){
        this.tenantAndUserRegistrationService = tenantAndUserRegistrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponseDto> registerTenant(@Valid @RequestBody RegistrationRequestDto
                                                                              registrationRequestDto){
        RegistrationResponseDto response = tenantAndUserRegistrationService.registerTenant(registrationRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

//    @PatchMapping
//    public ResponseEntity<Void> softDeleteTenant(@PathVariable UUID tenantId){
//        boolean isDeleted = tenantRegistrationService.softDeleteTenant(tenantId);
//        return null;
//    }

}
