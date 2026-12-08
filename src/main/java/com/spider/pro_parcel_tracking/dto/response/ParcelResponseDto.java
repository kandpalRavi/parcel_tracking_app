package com.spider.pro_parcel_tracking.dto.response;

import com.spider.pro_parcel_tracking.enums.ParcelStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParcelResponseDto {

	private Integer id;

	private String trackingNumber;

	private String description;

	private String parcelType;

	private ParcelStatus status;

	private Integer customerId;

	private Integer pickupAddressId;

	private Integer droppedAddressId;
}
