package com.spider.pro_parcel_tracking.commandline_runner;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import com.spider.pro_parcel_tracking.entity.Role;
import com.spider.pro_parcel_tracking.repository.RoleRepository;

@Service
@Order(1)
public class RoleService implements CommandLineRunner {

	private static final Logger LOGGER = LoggerFactory.getLogger(RoleService.class);

	private final RoleRepository roleRepository;

	public RoleService(RoleRepository roleRepository) {
		this.roleRepository = roleRepository;
	}

	@Override
	public void run(String... args) {
		List.of("ROLE_CUSTOMER", "ROLE_AGENT", "ROLE_ADMIN").forEach(roleName ->
				roleRepository.findByName(roleName).orElseGet(() -> {
					Role role = new Role();
					role.setName(roleName);
					return roleRepository.save(role);
				}));

		LOGGER.info("Application roles are initialized");
	}
}
