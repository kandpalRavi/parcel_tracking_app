package com.spider.pro_parcel_tracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AgentActivationRequestDTO {

	@NotBlank(message = "Activation code is required")
	@Size(min = 43, max = 43, message = "Activation code is invalid")
	private String activationCode;

	@NotBlank(message = "Password is required")
	@Size(min = 8, max = 20, message = "Password must be between 8 and 20 characters")
	private String password;
}
