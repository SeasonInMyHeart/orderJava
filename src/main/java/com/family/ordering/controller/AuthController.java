package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.request.LoginRequest;
import com.family.ordering.dto.request.RegisterRequest;
import com.family.ordering.dto.response.LoginResponse;
import com.family.ordering.dto.response.UserProfileResponse;
import com.family.ordering.security.UserPrincipal;
import com.family.ordering.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success("注册成功", authService.register(request));
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success("登录成功", authService.login(request));
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<UserProfileResponse> currentUser(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(authService.currentUser(principal));
    }
}
