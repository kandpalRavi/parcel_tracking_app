package com.spider.pro_parcel_tracking.dto.response;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AgentProvisioningResponseDTO extends AccountResponseDTO {

	private String activationCode;

	private Instant activationExpiresAt;
}
