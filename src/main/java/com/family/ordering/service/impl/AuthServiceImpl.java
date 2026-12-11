package com.family.ordering.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.config.JwtProperties;
import com.family.ordering.dto.request.LoginRequest;
import com.family.ordering.dto.request.RegisterRequest;
import com.family.ordering.dto.response.LoginResponse;
import com.family.ordering.dto.response.UserProfileResponse;
import com.family.ordering.entity.User;
import com.family.ordering.mapper.UserMapper;
import com.family.ordering.security.JwtTokenService;
import com.family.ordering.security.UserPrincipal;
import com.family.ordering.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse register(RegisterRequest request) {
        User existedUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())
                .last("limit 1"));
        if (existedUser != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "账号已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setAvatar(request.getAvatar());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);

        return buildLoginResponse(new UserPrincipal(user));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return buildLoginResponse(userPrincipal);
        } catch (BadCredentialsException exception) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "账号或密码错误");
        } catch (InternalAuthenticationServiceException exception) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "数据库未初始化，请检查数据库连接和建表脚本");
        }
    }

    @Override
    public UserProfileResponse currentUser(UserPrincipal principal) {
        if (principal == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        return buildUserProfile(principal.getUser());
    }

    private LoginResponse buildLoginResponse(UserPrincipal userPrincipal) {
        return LoginResponse.builder()
                .token(jwtTokenService.generateToken(userPrincipal))
                .tokenType("Bearer")
                .expireIn(jwtProperties.getAccessTokenExpire() / 1000)
                .userInfo(buildUserProfile(userPrincipal.getUser()))
                .build();
    }

    private UserProfileResponse buildUserProfile(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .build();
    }
}
