package com.spider.pro_parcel_tracking.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountResponseDTO {

	private Integer id;

	private String name;

	private String email;

	private Long phone;

	private String role;
}
