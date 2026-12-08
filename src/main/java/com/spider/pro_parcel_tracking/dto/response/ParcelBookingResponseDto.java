package com.spider.pro_parcel_tracking.dto.response;

import com.spider.pro_parcel_tracking.enums.ParcelStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParcelBookingResponseDto {

	private Integer id;

	private String trackingNumber;

	private String description;

	private String parcelType;

	private ParcelStatus status;

	private AddressResponseDto pickupAddress;

	private AddressResponseDto droppedAddress;

	private Integer customerId;
}
