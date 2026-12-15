package com.spider.pro_parcel_tracking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.spider.pro_parcel_tracking.dto.request.AgentActivationRequestDTO;
import com.spider.pro_parcel_tracking.dto.request.AgentRegistrationRequestDTO;
import com.spider.pro_parcel_tracking.dto.response.AgentProvisioningResponseDTO;
import com.spider.pro_parcel_tracking.entity.AgentActivation;
import com.spider.pro_parcel_tracking.entity.DeliveryAgent;
import com.spider.pro_parcel_tracking.entity.Role;
import com.spider.pro_parcel_tracking.repository.AgentActivationRepository;
import com.spider.pro_parcel_tracking.repository.CustomerRepository;
import com.spider.pro_parcel_tracking.repository.DeliveryAgentRepository;
import com.spider.pro_parcel_tracking.repository.RoleRepository;
import com.spider.pro_parcel_tracking.repository.UserAccountRepository;
import com.spider.pro_parcel_tracking.mapper.CustomerMapper;
import com.spider.pro_parcel_tracking.security_config.ParcelJwtCodeGenerator;
import com.spider.pro_parcel_tracking.service.AccountService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

class AccountServiceTest {

	@Test
	void agentRegistrationReturnsOneTimeCodeWithoutEnablingAccount() throws Exception {
		UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
		DeliveryAgentRepository deliveryAgentRepository = mock(DeliveryAgentRepository.class);
		AgentActivationRepository activationRepository = mock(AgentActivationRepository.class);
		RoleRepository roleRepository = mock(RoleRepository.class);
		PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
		Role agentRole = new Role();
		agentRole.setName("ROLE_AGENT");

		when(userAccountRepository.existsByEmailIgnoreCase("agent@example.test")).thenReturn(false);
		when(roleRepository.findByName("ROLE_AGENT")).thenReturn(Optional.of(agentRole));
		when(passwordEncoder.encode(anyString())).thenReturn("encoded-placeholder-password");
		when(deliveryAgentRepository.save(any())).thenAnswer(invocation -> {
			DeliveryAgent agent = invocation.getArgument(0);
			agent.setId(42);
			return agent;
		});
		when(activationRepository.findByAgent_Id(42)).thenReturn(Optional.empty());
		when(activationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		ArgumentCaptor<DeliveryAgent> agentCaptor = ArgumentCaptor.forClass(DeliveryAgent.class);
		ArgumentCaptor<AgentActivation> activationCaptor = ArgumentCaptor.forClass(AgentActivation.class);

		AccountService service = accountService(
				userAccountRepository,
				deliveryAgentRepository,
				activationRepository,
				roleRepository,
				passwordEncoder);
		AgentRegistrationRequestDTO request = new AgentRegistrationRequestDTO();
		request.setName("Test Agent");
		request.setEmail("Agent@Example.Test");
		request.setPhone("9876543210");

		AgentProvisioningResponseDTO response = service.registerAgent(request);

		assertEquals("agent@example.test", response.getEmail());
		assertNotNull(response.getActivationCode());
		assertEquals(43, response.getActivationCode().length());
		assertTrue(response.getActivationExpiresAt().isAfter(Instant.now()));
		verify(deliveryAgentRepository).save(agentCaptor.capture());
		verify(activationRepository).save(activationCaptor.capture());
		assertFalse(agentCaptor.getValue().isEnabled());
		assertEquals(hash(response.getActivationCode()), activationCaptor.getValue().getTokenHash());
		assertNotEquals(response.getActivationCode(), activationCaptor.getValue().getTokenHash());
	}

	@Test
	void activationSetsAgentPasswordAndConsumesCode() throws Exception {
		UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
		AgentActivationRepository activationRepository = mock(AgentActivationRepository.class);
		PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
		String activationCode = "a".repeat(43);
		DeliveryAgent agent = new DeliveryAgent();
		agent.setEmail("agent@example.test");
		agent.setPassword("placeholder-hash");
		agent.setEnabled(false);
		Role role = new Role();
		role.setName("ROLE_AGENT");
		agent.setRole(role);

		AgentActivation activation = new AgentActivation();
		activation.setAgent(agent);
		activation.setTokenHash(hash(activationCode));
		activation.setExpiresAt(Instant.now().plusSeconds(60));
		when(activationRepository.findUnusedByTokenHashForUpdate(eq(hash(activationCode))))
				.thenReturn(Optional.of(activation));
		when(passwordEncoder.encode("newAgentPassword123")).thenReturn("encoded-agent-password");

		AccountService service = accountService(
				userAccountRepository,
				mock(DeliveryAgentRepository.class),
				activationRepository,
				mock(RoleRepository.class),
				passwordEncoder);
		AgentActivationRequestDTO request = new AgentActivationRequestDTO();
		request.setActivationCode(activationCode);
		request.setPassword("newAgentPassword123");

		var response = service.activateAgent(request);

		assertEquals("agent@example.test", response.getEmail());
		assertEquals("encoded-agent-password", agent.getPassword());
		assertTrue(agent.isEnabled());
		assertNotNull(activation.getUsedAt());
		assertNotEquals(activationCode, activation.getTokenHash());
		verify(activationRepository).findUnusedByTokenHashForUpdate(hash(activationCode));
	}

	private AccountService accountService(
			UserAccountRepository userAccountRepository,
			DeliveryAgentRepository deliveryAgentRepository,
			AgentActivationRepository activationRepository,
			RoleRepository roleRepository,
			PasswordEncoder passwordEncoder) {
		return new AccountService(
				userAccountRepository,
				mock(CustomerRepository.class),
				deliveryAgentRepository,
				activationRepository,
				roleRepository,
				mock(CustomerMapper.class),
				passwordEncoder,
				mock(AuthenticationManager.class),
				mock(ParcelJwtCodeGenerator.class));
	}

	private String hash(String activationCode) throws Exception {
		byte[] digest = MessageDigest.getInstance("SHA-256")
				.digest(activationCode.getBytes(StandardCharsets.UTF_8));
		return HexFormat.of().formatHex(digest);
	}
}
