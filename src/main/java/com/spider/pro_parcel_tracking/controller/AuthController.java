package com.spider.pro_parcel_tracking.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spider.pro_parcel_tracking.dto.request.CustomerRequestDTO;
import com.spider.pro_parcel_tracking.dto.request.AgentActivationRequestDTO;
import com.spider.pro_parcel_tracking.dto.request.LoginRequestDTO;
import com.spider.pro_parcel_tracking.dto.response.AccountResponseDTO;
import com.spider.pro_parcel_tracking.dto.response.AuthResponseDTO;
import com.spider.pro_parcel_tracking.service.AccountService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/auth/api")
@RequiredArgsConstructor
public class AuthController {
	
	private final AccountService accountService;

	// Register Customer
	@PostMapping("/customerRegister")
	public ResponseEntity<AccountResponseDTO> saveCustomer(@Valid @RequestBody CustomerRequestDTO requestDTO) {

		AccountResponseDTO response = accountService.registerCustomer(requestDTO);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	@PostMapping({"/login", "/customerLogin"})
	public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO requestDTO) {
		AuthResponseDTO response = accountService.login(requestDTO);

		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@PostMapping("/agentActivation")
	public ResponseEntity<AccountResponseDTO> activateAgent(
			@Valid @RequestBody AgentActivationRequestDTO requestDTO) {
		return ResponseEntity.ok(accountService.activateAgent(requestDTO));
	}
}
