package com.dileep.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivationRequest {

    private String licenseId;

    private String organizationId;
    
    private String SubscriptionId;

}