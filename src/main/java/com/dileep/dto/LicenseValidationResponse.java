package com.dileep.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LicenseValidationResponse {

    private boolean valid;

    private String message;

    private String licenseId;

    private String organizationId;

    private String organizationName;

    private String subscriptionPlan;

    private Integer maxUsers;
}	