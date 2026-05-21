package com.dileep.service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.PublicKey;
import java.time.Duration;
import java.util.Map;

import javax.naming.ServiceUnavailableException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.dileep.dto.ActivationRequest;
import com.dileep.dto.ActivationResponse;
import com.dileep.dto.LicenseValidationResponse;
import com.dileep.util.AESUtil;
import com.dileep.util.KeyLoaderUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import reactor.util.retry.Retry;

@Service
public class LicenseValidatorServiceImpl implements ILicenseValidatorService {

	@Autowired
    private WebClient webClient;

	@Value("${license.validator}")
	private String validatorURL;
	@Override
	public LicenseValidationResponse validate(MultipartFile file) {

		try {
			// Load Public Key
			PublicKey publicKey = KeyLoaderUtil.loadPublicKey("keys/public.key");
			// Read Uploaded File
			InputStream inputStream = file.getInputStream();
			String json = new String(inputStream.readAllBytes());
			// JSON -> Map
			ObjectMapper mapper = new ObjectMapper();
			Map<String, Object> map = mapper.readValue(json, new TypeReference<>() {
			});
			// Extract JWT
			String token = map.get("licenseToken").toString();
			// Validate JWT
			Claims claims = Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload();
			
			
			/* Data Contains the encrpted payload and payload has decrypted values instead of claims has to use this payload */
			String encryptedPayload = claims.get("data").toString();
			// Decrypt payload
			String decryptedJson = AESUtil.decrypt(encryptedPayload);
			// JSON → Map
			Map<String, Object> payload = mapper.readValue(decryptedJson, new TypeReference<>() {});
			
			String licenseId = payload.get("licenseId").toString();
			String organizationId= payload.get("organizationId").toString();
//			String subscriptionId = payload.get("subscriptionId").toString();
			
//			ActivationResponse response = webClient.post()
//					.uri(validatorURL)
//					.bodyValue(new ActivationRequest(licenseId, payload.get("organizationId").toString(), ""))
//							//payload.get("subscriptionId").toString()))
//					.retrieve()
//					.bodyToMono(ActivationResponse.class)
//					.block();
			
			ActivationResponse response = webClient.post()
			        .uri(validatorURL)
			        .bodyValue(new ActivationRequest(
			                licenseId,
			                payload.get("organizationId").toString(),
			                ""
			        ))
			        .retrieve()
			        .bodyToMono(ActivationResponse.class)
			        
			        // Retry only when service is unavailable/network issue
			        .retryWhen(
			                Retry.fixedDelay(3, Duration.ofSeconds(5))
			                        .filter(ex -> ex instanceof WebClientRequestException)
			                        .onRetryExhaustedThrow((retrySpec, signal) ->
			                                new ServiceUnavailableException(
			                                        "Validator service is unavailable after 3 retry attempts"
			                                ))
			        )
			        .block();
			
			
			
            if(!response.getValid()){

                throw new RuntimeException(
                        response.getMessage());
            }

			
			// STORE ACTIVATED LICENSE
			Path folder = Path.of("activated-license");
			if (!Files.exists(folder)) {
				Files.createDirectories(folder);
			}
			Path target = folder.resolve("company.key");
			Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
//			return LicenseValidationResponse.builder().valid(true).message("License Activated Successfully")
//					.licenseId(claims.get("licenseId").toString())
//					.organizationId(claims.get("organizationId").toString())
//					.organizationName(claims.get("organizationName").toString())
//					.subscriptionPlan(claims.get("subscriptionPlan").toString())
//					.maxUsers(Integer.valueOf(claims.get("maxUsers").toString())).build();
			return LicenseValidationResponse.builder().valid(true).message("License Activated Successfully")
					.licenseId(payload.get("licenseId").toString())
					.organizationId(payload.get("organizationId").toString())
					.organizationName(payload.get("organizationName").toString())
					.subscriptionPlan(payload.get("subscriptionPlan").toString())
					.maxUsers(Integer.valueOf(payload.get("maxUsers").toString())).build();
		} catch (Exception e) {

			return LicenseValidationResponse.builder().valid(false).message("Invalid License : " + e.getMessage())
					.build();
		}
	}
	
	
//	public void performHeartbeat() {
//		try {
//			LicenseResponse response = webClient.get().uri("/license/heartbeat/{id}", licenseId).retrieve()
//					.bodyToMono(LicenseResponse.class).block();
//			heartbeat.setFailedAttempts(0);
//			heartbeat.setLastSuccessfulValidation(LocalDateTime.now());
//		} catch (Exception e) {
//			heartbeat.setFailedAttempts(heartbeat.getFailedAttempts() + 1);
//			long days = Duration.between(heartbeat.getLastSuccessfulValidation(), LocalDateTime.now()).toDays();
//			if (days > 7) {
//				throw new RuntimeException("Please connect internet");
//			}
//		}
//	}
	
	
}