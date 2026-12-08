package com.spider.pro_parcel_tracking.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParcelBookingRequestDto {

	private String description;

	private String parcelType;

	private Integer customerId;

	private AddressRequestDto pickupAddress;

	private AddressRequestDto droppedAddress;

}
