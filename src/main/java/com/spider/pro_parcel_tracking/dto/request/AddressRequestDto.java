package com.spider.pro_parcel_tracking.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressRequestDto {

	private String street;

	private String city;

	private String state;

	private String pincode;

	private String country;

	// pickup or dropped
	private String type;
}
