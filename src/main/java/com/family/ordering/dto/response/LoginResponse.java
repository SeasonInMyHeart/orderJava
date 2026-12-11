package com.family.ordering.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private String token;
    private String tokenType;
    private Long expireIn;
    private UserProfileResponse userInfo;
}
