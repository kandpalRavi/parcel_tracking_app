package com.spider.pro_parcel_tracking.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.spider.pro_parcel_tracking.dto.request.AgentActivationRequestDTO;
import com.spider.pro_parcel_tracking.dto.request.AgentRegistrationRequestDTO;
import com.spider.pro_parcel_tracking.dto.request.CustomerRequestDTO;
import com.spider.pro_parcel_tracking.dto.request.LoginRequestDTO;
import com.spider.pro_parcel_tracking.dto.response.AccountResponseDTO;
import com.spider.pro_parcel_tracking.dto.response.AgentProvisioningResponseDTO;
import com.spider.pro_parcel_tracking.dto.response.AuthResponseDTO;
import com.spider.pro_parcel_tracking.entity.AgentActivation;
import com.spider.pro_parcel_tracking.entity.Customer;
import com.spider.pro_parcel_tracking.entity.DeliveryAgent;
import com.spider.pro_parcel_tracking.entity.Role;
import com.spider.pro_parcel_tracking.entity.UserAccount;
import com.spider.pro_parcel_tracking.mapper.CustomerMapper;
import com.spider.pro_parcel_tracking.repository.AgentActivationRepository;
import com.spider.pro_parcel_tracking.repository.CustomerRepository;
import com.spider.pro_parcel_tracking.repository.DeliveryAgentRepository;
import com.spider.pro_parcel_tracking.repository.RoleRepository;
import com.spider.pro_parcel_tracking.repository.UserAccountRepository;
import com.spider.pro_parcel_tracking.security_config.ParcelJwtCodeGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {

	private static final String CUSTOMER_ROLE = "ROLE_CUSTOMER";
	private static final String AGENT_ROLE = "ROLE_AGENT";
	private static final Duration AGENT_ACTIVATION_TTL = Duration.ofHours(24);

	private final UserAccountRepository userAccountRepository;
	private final CustomerRepository customerRepository;
	private final DeliveryAgentRepository deliveryAgentRepository;
	private final AgentActivationRepository agentActivationRepository;
	private final RoleRepository roleRepository;
	private final CustomerMapper customerMapper;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final ParcelJwtCodeGenerator codeGenerator;
	private final SecureRandom secureRandom = new SecureRandom();

	public AccountResponseDTO registerCustomer(CustomerRequestDTO request) {
		String email = normalizeEmail(request.getEmail());
		ensureEmailAvailable(email);

		Customer customer = customerMapper.toEntity(request);
		customer.setEmail(email);
		customer.setPassword(passwordEncoder.encode(request.getPassword()));
		customer.setRole(requireRole(CUSTOMER_ROLE));

		return toResponse(customerRepository.save(customer));
	}

	@Transactional
	public AgentProvisioningResponseDTO registerAgent(AgentRegistrationRequestDTO request) {
		String email = normalizeEmail(request.getEmail());
		ensureEmailAvailable(email);

		DeliveryAgent agent = new DeliveryAgent();
		agent.setName(request.getName().trim());
		agent.setEmail(email);
		agent.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
		agent.setPhone(Long.valueOf(request.getPhone()));
		agent.setEnabled(false);
		agent.setRole(requireRole(AGENT_ROLE));

		DeliveryAgent savedAgent = deliveryAgentRepository.save(agent);
		return issueActivationCode(savedAgent);
	}

	@Transactional
	public AccountResponseDTO activateAgent(AgentActivationRequestDTO request) {
		String tokenHash = hashActivationCode(request.getActivationCode().trim());
		AgentActivation activation = agentActivationRepository.findUnusedByTokenHashForUpdate(tokenHash)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.BAD_REQUEST, "Activation code is invalid or expired"));

		Instant now = Instant.now();
		if (!activation.getExpiresAt().isAfter(now)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Activation code is invalid or expired");
		}

		DeliveryAgent agent = activation.getAgent();
		if (agent.isEnabled()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Agent account is already active");
		}

		agent.setPassword(passwordEncoder.encode(request.getPassword()));
		agent.setEnabled(true);
		activation.setUsedAt(now);
		return toResponse(agent);
	}

	@Transactional
	public AgentProvisioningResponseDTO renewAgentActivation(Integer agentId) {
		DeliveryAgent agent = deliveryAgentRepository.findById(agentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agent not found"));
		if (agent.isEnabled()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Agent account is already active");
		}
		return issueActivationCode(agent);
	}

	public AuthResponseDTO login(LoginRequestDTO request) {
		String email = normalizeEmail(request.getEmail());
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(email, request.getPassword()));

		UserAccount account = userAccountRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

		AuthResponseDTO response = new AuthResponseDTO();
		response.setEmail(account.getEmail());
		response.setRole(account.getRole().getName());
		response.setMessage("Login successful");
		response.setToken(codeGenerator.generateJwtCode(authentication));
		return response;
	}

	private void ensureEmailAvailable(String email) {
		if (userAccountRepository.existsByEmailIgnoreCase(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
		}
	}

	private Role requireRole(String roleName) {
		return roleRepository.findByName(roleName)
				.orElseThrow(() -> new IllegalStateException("Required role is not initialized: " + roleName));
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private AccountResponseDTO toResponse(UserAccount account) {
		AccountResponseDTO response = new AccountResponseDTO();
		response.setId(account.getId());
		response.setName(account.getName());
		response.setEmail(account.getEmail());
		response.setPhone(account.getPhone());
		response.setRole(account.getRole().getName());
		return response;
	}

	private AgentProvisioningResponseDTO issueActivationCode(DeliveryAgent agent) {
		String activationCode = generateActivationCode();
		Instant expiresAt = Instant.now().plus(AGENT_ACTIVATION_TTL);

		AgentActivation activation = agentActivationRepository.findByAgent_Id(agent.getId())
				.orElseGet(AgentActivation::new);
		activation.setAgent(agent);
		activation.setTokenHash(hashActivationCode(activationCode));
		activation.setExpiresAt(expiresAt);
		activation.setUsedAt(null);
		agentActivationRepository.save(activation);

		AgentProvisioningResponseDTO response = new AgentProvisioningResponseDTO();
		AccountResponseDTO accountResponse = toResponse(agent);
		response.setId(accountResponse.getId());
		response.setName(accountResponse.getName());
		response.setEmail(accountResponse.getEmail());
		response.setPhone(accountResponse.getPhone());
		response.setRole(accountResponse.getRole());
		response.setActivationCode(activationCode);
		response.setActivationExpiresAt(expiresAt);
		return response;
	}

	private String generateActivationCode() {
		byte[] randomBytes = new byte[32];
		secureRandom.nextBytes(randomBytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
	}

	private String hashActivationCode(String activationCode) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256")
					.digest(activationCode.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 is not available", ex);
		}
	}
}
