package com.family.ordering.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.dto.request.AdminUserCreateRequest;
import com.family.ordering.dto.request.AdminUserUpdateRequest;
import com.family.ordering.dto.response.AdminUserResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.entity.User;
import com.family.ordering.mapper.UserMapper;
import com.family.ordering.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResponse<AdminUserResponse> page(Long pageNo, Long pageSize, String keyword) {
        long safePageNo = pageNo == null || pageNo < 1 ? 1 : pageNo;
        long safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .like(keyword != null && !keyword.isBlank(), User::getUsername, keyword)
                .orderByDesc(User::getId);
        Page<User> page = userMapper.selectPage(Page.of(safePageNo, safePageSize), wrapper);
        return PageResponse.<AdminUserResponse>builder()
                .total(page.getTotal())
                .pageNo(page.getCurrent())
                .pageSize(page.getSize())
                .pages(page.getPages())
                .records(page.getRecords().stream().map(this::toResponse).toList())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserResponse create(AdminUserCreateRequest request) {
        ensureUsernameAvailable(request.getUsername(), null);

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getUsername());
        user.setPhone(null);
        user.setAvatar(request.getAvatar());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
        return toResponse(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserResponse update(Long id, AdminUserUpdateRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        ensureUsernameAvailable(request.getUsername(), id);
        user.setUsername(request.getUsername());
        user.setNickname(request.getUsername());
        user.setAvatar(request.getAvatar());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        userMapper.updateById(user);
        return toResponse(user);
    }

    private AdminUserResponse toResponse(User user) {
        return AdminUserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private void ensureUsernameAvailable(String username, Long excludeUserId) {
        User existedUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .ne(excludeUserId != null, User::getId, excludeUserId)
                .last("limit 1"));
        if (existedUser != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "登录账号已存在");
        }
    }
}
