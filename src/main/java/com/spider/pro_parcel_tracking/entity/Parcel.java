package com.spider.pro_parcel_tracking.entity;

import com.spider.pro_parcel_tracking.enums.ParcelStatus;
import com.spider.pro_parcel_tracking.enums.ParcelType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Parcel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String TrackingNumber;
	private String description;

	private String parcelType;

	@Enumerated(value = EnumType.STRING)
	private ParcelStatus status = ParcelStatus.BOOKED;

	@OneToOne
	@JoinColumn(name = "customer-id")
	private Customer customer;

	@OneToOne
	@JoinColumn(name = "pickup_address_id")
	private Address pickupAddress;

	@OneToOne
	@JoinColumn(name = "dropped_address_id")
	private Address droppedAddress;
}
