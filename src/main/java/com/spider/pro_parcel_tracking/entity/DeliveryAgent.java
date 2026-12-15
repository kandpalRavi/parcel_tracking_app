package com.spider.pro_parcel_tracking.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DELIVERY_AGENT")
public class DeliveryAgent extends UserAccount {
}
