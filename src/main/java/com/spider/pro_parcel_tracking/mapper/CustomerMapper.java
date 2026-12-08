package com.spider.pro_parcel_tracking.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.spider.pro_parcel_tracking.dto.request.CustomerRequestDTO;
import com.spider.pro_parcel_tracking.dto.response.CustomerResponseDTO;
import com.spider.pro_parcel_tracking.entity.Customer;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

	 // Convert RequestDTO to Entity
	@Mapping(target = "role", ignore = true)
    Customer toEntity(CustomerRequestDTO customerRequestDTO);

    // Convert Entity to ResponseDTO
    CustomerResponseDTO toResponseDTO(Customer customer);
}
