package com.spider.pro_parcel_tracking.security_config;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.spider.pro_parcel_tracking.entity.Customer;
import com.spider.pro_parcel_tracking.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class ParcelProCustomUserDetailsService implements UserDetailsService {

	private final CustomerRepository customerRepository;

	@Override
	public UserDetails loadUserByUsername(String username)
	        throws UsernameNotFoundException {

	    Customer customer = customerRepository.findByEmail(username)
	            .orElseThrow(() ->
	                    new UsernameNotFoundException(
	                            "Customer not found: " + username
	                    ));

	    UserDetails userDetails =
	            org.springframework.security.core.userdetails.User
	                    .withUsername(customer.getEmail())
	                    .password(customer.getPassword())
	                    .authorities("ROLE_" + customer.getRole().getName())
	                    .build();

	    return userDetails;
	}
}
