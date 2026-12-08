package com.spider.pro_parcel_tracking.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressResponseDto {

	private Integer id;

	private String street;

	private String city;

	private String state;

	private String pincode;

	private String country;

	private String type;
}
