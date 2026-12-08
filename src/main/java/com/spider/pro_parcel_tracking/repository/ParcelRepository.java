package com.spider.pro_parcel_tracking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spider.pro_parcel_tracking.entity.Parcel;

public interface ParcelRepository extends JpaRepository<Parcel, Integer>{

}
