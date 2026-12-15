package com.spider.pro_parcel_tracking.security_config;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.spider.pro_parcel_tracking.entity.UserAccount;
import com.spider.pro_parcel_tracking.repository.UserAccountRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class ParcelProCustomUserDetailsService implements UserDetailsService {

	private final UserAccountRepository userAccountRepository;

	@Override
	public UserDetails loadUserByUsername(String username)
	        throws UsernameNotFoundException {

	    UserAccount account = userAccountRepository.findByEmailIgnoreCase(username)
	            .orElseThrow(() ->
	                    new UsernameNotFoundException(
	                            "Account not found: " + username
	                    ));

	    return org.springframework.security.core.userdetails.User
	            .withUsername(account.getEmail())
	            .password(account.getPassword())
	            .authorities(account.getRole().getName())
	            .disabled(!account.isEnabled())
	            .build();
	}
}
