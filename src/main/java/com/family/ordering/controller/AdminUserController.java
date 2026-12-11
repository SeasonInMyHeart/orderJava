package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.request.AdminUserCreateRequest;
import com.family.ordering.dto.request.AdminUserUpdateRequest;
import com.family.ordering.dto.response.AdminUserResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台用户管理")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "后台分页查询用户")
    @GetMapping
    public Result<PageResponse<AdminUserResponse>> page(@RequestParam(defaultValue = "1") Long pageNo,
                                                        @RequestParam(defaultValue = "10") Long pageSize,
                                                        @RequestParam(required = false) String keyword) {
        return Result.success(adminUserService.page(pageNo, pageSize, keyword));
    }

    @Operation(summary = "后台新增小程序登录用户")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    public Result<AdminUserResponse> create(@Valid @RequestBody AdminUserCreateRequest request) {
        return Result.success(adminUserService.create(request));
    }

    @Operation(summary = "后台编辑小程序登录用户")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    public Result<AdminUserResponse> update(@PathVariable Long id,
                                            @Valid @RequestBody AdminUserUpdateRequest request) {
        return Result.success(adminUserService.update(id, request));
    }
}
