package com.spider.pro_parcel_tracking.commandline_runner;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.spider.pro_parcel_tracking.entity.Admin;
import com.spider.pro_parcel_tracking.entity.Role;
import com.spider.pro_parcel_tracking.repository.AdminRepository;
import com.spider.pro_parcel_tracking.repository.RoleRepository;
import com.spider.pro_parcel_tracking.repository.UserAccountRepository;

import lombok.RequiredArgsConstructor;

@Component
@Order(2)
@RequiredArgsConstructor
public class InitialAdminBootstrap implements CommandLineRunner {

	private static final Logger LOGGER = LoggerFactory.getLogger(InitialAdminBootstrap.class);

	private final Environment environment;
	private final AdminRepository adminRepository;
	private final UserAccountRepository userAccountRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) {
		if (adminRepository.count() > 0) {
			return;
		}

		String name = environment.getProperty("APP_BOOTSTRAP_ADMIN_NAME");
		String email = environment.getProperty("APP_BOOTSTRAP_ADMIN_EMAIL");
		String password = environment.getProperty("APP_BOOTSTRAP_ADMIN_PASSWORD");

		if (isBlank(name) && isBlank(email) && isBlank(password)) {
			LOGGER.info("No initial admin configured; set APP_BOOTSTRAP_ADMIN_* values to provision one");
			return;
		}
		if (isBlank(name) || isBlank(email) || isBlank(password)) {
			throw new IllegalStateException(
					"APP_BOOTSTRAP_ADMIN_NAME, APP_BOOTSTRAP_ADMIN_EMAIL, and APP_BOOTSTRAP_ADMIN_PASSWORD must all be set");
		}
		if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new IllegalStateException("Initial admin password must be 12-72 bytes");
		}

		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
		if (userAccountRepository.existsByEmailIgnoreCase(normalizedEmail)) {
			throw new IllegalStateException("The initial admin email already belongs to another account");
		}

		Role adminRole = roleRepository.findByName("ROLE_ADMIN")
				.orElseThrow(() -> new IllegalStateException("ROLE_ADMIN is not initialized"));

		Admin admin = new Admin();
		admin.setName(name.trim());
		admin.setEmail(normalizedEmail);
		admin.setPassword(passwordEncoder.encode(password));
		admin.setRole(adminRole);
		adminRepository.save(admin);

		LOGGER.info("Initial admin account created; remove APP_BOOTSTRAP_ADMIN_* values after setup");
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
