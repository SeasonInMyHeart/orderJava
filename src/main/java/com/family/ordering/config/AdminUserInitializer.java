package com.family.ordering.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.ordering.entity.User;
import com.family.ordering.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminUserInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Value("${BOOTSTRAP_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${DEV_CHEF_PASSWORD:}")
    private String chefPassword;

    @Value("${DEV_USER_PASSWORD:}")
    private String userPassword;

    @Override
    public void run(String... args) {
        createIfMissing("admin", adminPassword, "系统管理员", "ADMIN");
        if (environment.acceptsProfiles(Profiles.of("dev"))) {
            createIfMissing("dev-chef", chefPassword, "测试厨师", "CHEF");
            createIfMissing("dev-user", userPassword, "测试成员", "USER");
        }
    }

    private void createIfMissing(String username, String password, String nickname, String role) {
        if (password.isBlank() || userMapper.exists(new LambdaQueryWrapper<User>().eq(User::getUsername, username))) {
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setRole(role);
        user.setStatus(1);
        userMapper.insert(user);
    }
}
