package com.spider.pro_parcel_tracking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.spider.pro_parcel_tracking.dto.request.CustomerRequestDTO;
import com.spider.pro_parcel_tracking.dto.request.LoginRequestDTO;
import com.spider.pro_parcel_tracking.dto.response.AuthResponseDTO;
import com.spider.pro_parcel_tracking.dto.response.CustomerResponseDTO;
import com.spider.pro_parcel_tracking.entity.Customer;
import com.spider.pro_parcel_tracking.entity.Role;
import com.spider.pro_parcel_tracking.mapper.CustomerMapper;
import com.spider.pro_parcel_tracking.repository.CustomerRepository;
import com.spider.pro_parcel_tracking.repository.RoleRepository;
import com.spider.pro_parcel_tracking.security_config.ParcelJwtCodeGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CustomerService.class);

	private final CustomerRepository customerRepository;

	private final CustomerMapper customerMapper;
	
	private final PasswordEncoder passwordEncoder;
	
	private final RoleRepository roleRepository;
	
	//jwt code generator 
	private final ParcelJwtCodeGenerator codeGenerator;
	
	private final AuthenticationManager authenticationManager;

	public CustomerResponseDTO saveCustomer(CustomerRequestDTO requestDTO) {

		// Convert DTO into Entity
		Customer customer = customerMapper.toEntity(requestDTO);
		
		customer.setPassword(passwordEncoder.encode(requestDTO.getPassword()));
		
		Role role=roleRepository.findByName(requestDTO.getRole()).orElseThrow(()->new RuntimeException("role not found"));

		customer.setRole(role);
		
		// Save customer into database
		Customer savedCustomer = customerRepository.save(customer);

		// Convert Entity into ResponseDTO
		return customerMapper.toResponseDTO(savedCustomer);
	}
	
	public AuthResponseDTO loginCustomer(LoginRequestDTO requestDTO) {
		
		LOGGER.info("logincustomer() service started....");
		
		Authentication authentication=authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(requestDTO.getEmail(), requestDTO.getPassword()));
		
		LOGGER.warn("check your Authentication code line number 68 in Customer Service");
		
		Customer customer=customerRepository
				.findByEmail(requestDTO.getEmail()).orElseThrow(()-> new RuntimeException("customer not found"));
		
		
		String token=codeGenerator.generateJwtCode(authentication);
		
		AuthResponseDTO authResponseDTO = new AuthResponseDTO();
		authResponseDTO.setEmail(customer.getEmail());
		authResponseDTO.setMessage("customer has been loggedin successfully!!!");
		authResponseDTO.setRole(customer.getRole().getName());
		authResponseDTO.setToken(token);
		
		return authResponseDTO;
	}
}
