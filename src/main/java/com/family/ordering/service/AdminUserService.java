package com.family.ordering.service;

import com.family.ordering.dto.request.AdminUserCreateRequest;
import com.family.ordering.dto.request.AdminUserUpdateRequest;
import com.family.ordering.dto.response.AdminUserResponse;
import com.family.ordering.dto.response.PageResponse;

public interface AdminUserService {

    PageResponse<AdminUserResponse> page(Long pageNo, Long pageSize, String keyword);

    AdminUserResponse create(AdminUserCreateRequest request);

    AdminUserResponse update(Long id, AdminUserUpdateRequest request);
}
