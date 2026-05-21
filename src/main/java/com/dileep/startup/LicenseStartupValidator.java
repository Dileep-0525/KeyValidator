//package com.dileep.startup;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import com.dileep.dto.LicenseValidationResponse;
//import com.dileep.service.ILicenseValidatorService;
//
//import jakarta.annotation.PostConstruct;
//
//@Component
//public class LicenseStartupValidator {
//
//	@Autowired
//	private ILicenseValidatorService service;
//
//	@PostConstruct
//	public void validateLicense() {
//		LicenseValidationResponse response = service.validate(filePath);
//		if (!response.isValid()) {
//			throw new RuntimeException("APPLICATION BLOCKED : " + response.getMessage());
//		}
//		System.out.println("LICENSE VERIFIED SUCCESSFULLY");
//	}
//}