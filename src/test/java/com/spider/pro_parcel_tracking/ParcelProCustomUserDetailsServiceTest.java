package com.spider.pro_parcel_tracking;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.spider.pro_parcel_tracking.entity.Admin;
import com.spider.pro_parcel_tracking.entity.Customer;
import com.spider.pro_parcel_tracking.entity.DeliveryAgent;
import com.spider.pro_parcel_tracking.entity.Role;
import com.spider.pro_parcel_tracking.entity.UserAccount;
import com.spider.pro_parcel_tracking.repository.UserAccountRepository;
import com.spider.pro_parcel_tracking.security_config.ParcelProCustomUserDetailsService;

class ParcelProCustomUserDetailsServiceTest {

	@Test
	void loadsCustomerAgentAndAdminWithTheirStoredAuthorities() {
		UserAccountRepository repository = mock(UserAccountRepository.class);
		ParcelProCustomUserDetailsService userDetailsService =
				new ParcelProCustomUserDetailsService(repository);

		Stream.of(
				account(new Customer(), "ROLE_CUSTOMER"),
				account(new DeliveryAgent(), "ROLE_AGENT"),
				account(new Admin(), "ROLE_ADMIN"))
				.forEach(account -> {
					when(repository.findByEmailIgnoreCase(account.getEmail())).thenReturn(Optional.of(account));
					var userDetails = userDetailsService.loadUserByUsername(account.getEmail());
					assertTrue(userDetails.getAuthorities()
							.contains(new SimpleGrantedAuthority(account.getRole().getName())));
				});
	}

	@Test
	void keepsUnactivatedAgentDisabled() {
		UserAccountRepository repository = mock(UserAccountRepository.class);
		ParcelProCustomUserDetailsService userDetailsService =
				new ParcelProCustomUserDetailsService(repository);
		DeliveryAgent agent = (DeliveryAgent) account(new DeliveryAgent(), "ROLE_AGENT");
		agent.setEnabled(false);
		when(repository.findByEmailIgnoreCase(agent.getEmail())).thenReturn(Optional.of(agent));

		assertFalse(userDetailsService.loadUserByUsername(agent.getEmail()).isEnabled());
	}

	private UserAccount account(UserAccount account, String roleName) {
		account.setEmail(roleName.toLowerCase() + "@example.test");
		account.setPassword("encoded-password");
		Role role = new Role();
		role.setName(roleName);
		account.setRole(role);
		return account;
	}
}
