package com.family.ordering.service;

import com.family.ordering.dto.request.LoginRequest;
import com.family.ordering.dto.request.RegisterRequest;
import com.family.ordering.dto.response.LoginResponse;
import com.family.ordering.dto.response.UserProfileResponse;
import com.family.ordering.security.UserPrincipal;

public interface AuthService {

    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    UserProfileResponse currentUser(UserPrincipal principal);
}
