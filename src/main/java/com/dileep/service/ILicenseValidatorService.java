package com.dileep.service;

import org.springframework.web.multipart.MultipartFile;

import com.dileep.dto.LicenseValidationResponse;

public interface ILicenseValidatorService {

	LicenseValidationResponse validate(MultipartFile file);
}