package com.spider.pro_parcel_tracking.service;

import org.springframework.stereotype.Service;

import com.spider.pro_parcel_tracking.repository.AddressRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressService {

	private final AddressRepository addressRepository;
	
	
}
