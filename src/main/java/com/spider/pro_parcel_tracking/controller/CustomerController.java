package com.spider.pro_parcel_tracking.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spider.pro_parcel_tracking.dto.request.ParcelBookingRequestDto;
import com.spider.pro_parcel_tracking.dto.response.ParcelBookingResponseDto;
import com.spider.pro_parcel_tracking.service.AddressService;
import com.spider.pro_parcel_tracking.service.ParcelService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/customer/api")
@RequiredArgsConstructor
public class CustomerController {

	private final ParcelService parcelService;
	
	private final AddressService addressService;
	
	@PostMapping(value = "parcelBooking")
	private ParcelBookingResponseDto parcelBooking(@RequestBody ParcelBookingRequestDto bookingRequestDto,Authentication authentication) {
		
		return null;
	}
}
