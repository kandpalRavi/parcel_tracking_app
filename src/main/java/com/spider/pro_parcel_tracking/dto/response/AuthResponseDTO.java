package com.spider.pro_parcel_tracking.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponseDTO {

    private String token;

    private String email;

    private String role;

    private String message;
}
