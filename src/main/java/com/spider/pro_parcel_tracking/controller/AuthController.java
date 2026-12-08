package com.spider.pro_parcel_tracking.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spider.pro_parcel_tracking.dto.request.CustomerRequestDTO;
import com.spider.pro_parcel_tracking.dto.request.LoginRequestDTO;
import com.spider.pro_parcel_tracking.dto.response.AuthResponseDTO;
import com.spider.pro_parcel_tracking.dto.response.CustomerResponseDTO;
import com.spider.pro_parcel_tracking.service.CustomerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/auth/api")
@RequiredArgsConstructor
public class AuthController {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

	private final CustomerService customerService;

	// Register Customer
	@PostMapping("/customerRegister")
	public ResponseEntity<CustomerResponseDTO> saveCustomer(@Valid @RequestBody CustomerRequestDTO requestDTO) {

		CustomerResponseDTO response = customerService.saveCustomer(requestDTO);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// Register Customer
	@PostMapping("/customerLogin")
	public ResponseEntity<AuthResponseDTO> loginCustomer(@RequestBody LoginRequestDTO requestDTO) {

		LOGGER.info("logincustomer controller started");
		
		AuthResponseDTO response = customerService.loginCustomer(requestDTO);

		return new ResponseEntity<>(response, HttpStatus.OK);
	}
}
