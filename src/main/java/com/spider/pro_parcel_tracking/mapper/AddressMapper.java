package com.spider.pro_parcel_tracking.mapper;

import org.mapstruct.Mapper;

import com.spider.pro_parcel_tracking.dto.request.AddressRequestDto;
import com.spider.pro_parcel_tracking.dto.response.AddressResponseDto;
import com.spider.pro_parcel_tracking.entity.Address;

@Mapper(componentModel = "spring")
public interface AddressMapper {

	// Request DTO to Entity
    Address toEntity(AddressRequestDto dto);

    // Entity to Response DTO
    AddressResponseDto toResponseDto(Address address);
    
}
