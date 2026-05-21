package com.dileep.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.dileep.dto.LicenseValidationResponse;
import com.dileep.service.ILicenseValidatorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/license")
public class LicenseValidatorController {

	@Autowired
	private ILicenseValidatorService service;

	@Operation(summary = "Validate License File")
	@PostMapping(value = "/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public LicenseValidationResponse validate(
			@RequestBody(content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE, schema = @Schema(type = "object", format = "binary")))
			@RequestPart("file") MultipartFile file) {

		return service.validate(file);
	}
}