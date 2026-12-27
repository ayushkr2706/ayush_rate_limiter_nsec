package com.ayush.rateLimiterApp.subsidiaryManagement.service;

import com.ayush.rateLimiterApp.apiCredentialManagement.entity.ApiCredentials;
import com.ayush.rateLimiterApp.apiCredentialManagement.enums.ApiCredentialStatus;
import com.ayush.rateLimiterApp.apiCredentialManagement.repository.ApiRepository;
import com.ayush.rateLimiterApp.apiCredentialManagement.utility.ApiKeyUtil;
import com.ayush.rateLimiterApp.rateLimiting.exception.InvalidApiKeyException;
import com.ayush.rateLimiterApp.rateLimiting.exception.TenantInactiveException;
import com.ayush.rateLimiterApp.rateLimiting.exception.TenantNotAllowedException;
import com.ayush.rateLimiterApp.subsidiaryManagement.dto.SubsidiaryRequestDto;
import com.ayush.rateLimiterApp.subsidiaryManagement.dto.SubsidiaryResponseDto;
import com.ayush.rateLimiterApp.tenantManagement.entity.Tenants;
import com.ayush.rateLimiterApp.tenantManagement.enums.TenantStatus;
import com.ayush.rateLimiterApp.tenantManagement.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SubsidiaryService {

    private final ApiRepository apiRepository;

    private final TenantRepository tenantRepository;

    public SubsidiaryService(ApiRepository apiRepository,
                             TenantRepository tenantRepository){

        this.apiRepository = apiRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public SubsidiaryResponseDto createSubsidiary(SubsidiaryRequestDto subsidiaryRequestDto,
                                                  String authorization){

        if(authorization == null || authorization.isBlank()){
            throw new InvalidApiKeyException();
        }
        String plainApiKey = authorization.trim();

        String keyHash = ApiKeyUtil.hash(plainApiKey);
        ApiCredentials apiCredential = apiRepository.findByKeyHash(keyHash)
                .orElseThrow(() -> new InvalidApiKeyException());

        if(!apiCredential.getStatus().equals(ApiCredentialStatus.ACTIVE)){
            throw new InvalidApiKeyException();
        }

        Tenants parentTenant = apiCredential.getTenant();
        String parentTenantId = String.valueOf(parentTenant.getTenantId());

        if(parentTenant.getParentTenantId() != null){
            throw new TenantNotAllowedException("Only root tenants can create " +
                    "subsidiaries");
        }

        if(apiCredential.getStatus().equals(ApiCredentialStatus.ACTIVE)){

            Tenants subsidiaryToBeSaved = mapToTenantsEntity(subsidiaryRequestDto, parentTenantId);
            Tenants savedSubsidiary = tenantRepository.saveAndFlush(subsidiaryToBeSaved);

            String subsidiaryApiKey = ApiKeyUtil.generate();
            apiRepository.save(mapToApiCredentialsEntity(savedSubsidiary, subsidiaryApiKey));

            SubsidiaryResponseDto response = mapToSubsidiaryResponseDto(savedSubsidiary);
            response.setApiKey(subsidiaryApiKey);
            response.setCreatedAt(savedSubsidiary.getCreatedAt());
            response.setParentCompanyName(parentTenant.getCompanyName());
            return response;
        }
       else {
           throw new TenantInactiveException("Parent tenant with tenant id "
           + parentTenantId + " is inactive");
        }
    }

    private Tenants mapToTenantsEntity(SubsidiaryRequestDto subsidiaryRequestDto,
                                       String parentTenantId){

        Tenants tenant = new Tenants();
        tenant.setParentTenantId(UUID.fromString(parentTenantId));
        tenant.setCompanyName(subsidiaryRequestDto.getCompanyName());
        tenant.setCreatedAt(LocalDateTime.now());
        tenant.setUpdatedAt(LocalDateTime.now());
        tenant.setStatus(TenantStatus.ACTIVE);
        return tenant;
    }

    private ApiCredentials mapToApiCredentialsEntity(Tenants savedSubsidiary, String subsidiaryApiKey){

        ApiCredentials apiCredential = new ApiCredentials();
        apiCredential.setKeyHash(ApiKeyUtil.hash(subsidiaryApiKey));
        apiCredential.setKeyHint(subsidiaryApiKey.substring(0, 12));
        apiCredential.setTenant(savedSubsidiary);
        apiCredential.setStatus(ApiCredentialStatus.ACTIVE);
        apiCredential.setCreatedAt(LocalDateTime.now());
        apiCredential.setUpdatedAt(LocalDateTime.now());
        return apiCredential;
    }

    private SubsidiaryResponseDto mapToSubsidiaryResponseDto(Tenants subsidiary){

        SubsidiaryResponseDto response = new SubsidiaryResponseDto();
        response.setCompanyName(subsidiary.getCompanyName());
        response.setStatus(TenantStatus.ACTIVE);
        return response;
    }
}
