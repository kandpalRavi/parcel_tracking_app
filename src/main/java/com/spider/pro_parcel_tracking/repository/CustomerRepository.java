package com.spider.pro_parcel_tracking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spider.pro_parcel_tracking.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
}
