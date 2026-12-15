package com.spider.pro_parcel_tracking.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import com.spider.pro_parcel_tracking.dto.request.AgentRegistrationRequestDTO;
import com.spider.pro_parcel_tracking.dto.response.AgentProvisioningResponseDTO;
import com.spider.pro_parcel_tracking.service.AccountService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class AdminController {

	private final AccountService accountService;

	@PostMapping("/agents")
	public ResponseEntity<AgentProvisioningResponseDTO> registerAgent(
			@Valid @RequestBody AgentRegistrationRequestDTO request) {
		return new ResponseEntity<>(accountService.registerAgent(request), HttpStatus.CREATED);
	}

	@PostMapping("/agents/{agentId}/activation")
	public ResponseEntity<AgentProvisioningResponseDTO> renewAgentActivation(
			@PathVariable Integer agentId) {
		return ResponseEntity.ok(accountService.renewAgentActivation(agentId));
	}
}
