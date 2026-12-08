package com.spider.pro_parcel_tracking.commandline_runner;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import com.spider.pro_parcel_tracking.entity.Role;
import com.spider.pro_parcel_tracking.repository.RoleRepository;

@Service
public class RoleService implements CommandLineRunner{
	
	@Autowired
	private RoleRepository  roleRepository;
	
	
	private static final Logger LOGGER = LoggerFactory.getLogger(RoleService.class);

	@Override
	public void run(String... args) throws Exception {
		
		LOGGER.info("run method is started in RoleService");
		
		List<Role> roles = new ArrayList<Role>();

		Role customer = new Role();
		customer.setName("ROLE_CUSTOMER");

		Role agent = new Role();
		agent.setName("ROLE_AGENT");

		Role admin = new Role();
		admin.setName("ROLE_ADMIN");

		roles.add(customer);
		roles.add(agent);
		roles.add(admin);
		
		if(roleRepository.count()==0) {
			
			roleRepository.saveAll(roles);
			
			LOGGER.info("role saved success-fully");
		}
		
		LOGGER.info("Role Already Created....");
	}

}
