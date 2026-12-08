package com.spider.pro_parcel_tracking.service;

import org.springframework.stereotype.Service;

import com.spider.pro_parcel_tracking.repository.ParcelRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParcelService {

	private final ParcelRepository parcelRepository;
}
