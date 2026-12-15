package com.spider.pro_parcel_tracking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spider.pro_parcel_tracking.entity.DeliveryAgent;

public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent, Integer> {
}
