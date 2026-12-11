package com.family.ordering.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileResponse {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String avatar;
    private String role;
}
