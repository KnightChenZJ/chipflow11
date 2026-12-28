package com.chipflow.chipflowserver.init;

import com.chipflow.chipflowserver.entity.SysUser;
import com.chipflow.chipflowserver.mapper.SysUserMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(AdminInitializer.class);

    private final SysUserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    @Value("${CHIPFLOW_ADMIN_USERNAME:}")
    private String adminUsername;

    @Value("${CHIPFLOW_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${CHIPFLOW_ADMIN_REAL_NAME:系统管理员}")
    private String adminRealName;

    public AdminInitializer(
            SysUserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        // 初始化系统角色
        userMapper.insertDefaultRoles();

        // 如果已有用户，不再创建初始管理员
        if (userMapper.countUsers() > 0) {
            log.info("系统用户已存在，跳过首次管理员初始化");
            return;
        }

        // 检查环境变量
        if (adminUsername == null || adminUsername.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {

            log.warn("尚未配置初始管理员环境变量，跳过管理员初始化");
            return;
        }

        // BCrypt 最多有效处理 72 字节密码
        int passwordBytes = adminPassword.getBytes(
                StandardCharsets.UTF_8
        ).length;

        if (passwordBytes < 12 || passwordBytes > 72) {
            throw new IllegalStateException(
                    "初始管理员密码应至少包含 12 个字符，且不能超过 BCrypt 的 72 字节限制"
            );
        }

        // 创建管理员
        SysUser user = new SysUser();

        user.setUsername(adminUsername);
        user.setPassword(passwordEncoder.encode(adminPassword));
        user.setRealName(adminRealName);
        user.setStatus(1);

        userMapper.insert(user);

        // 查询 ADMIN 角色
        Long roleId = userMapper.findRoleIdByCode("ADMIN");

        if (roleId == null) {
            throw new IllegalStateException("ADMIN 角色初始化失败");
        }

        // 绑定管理员角色
        userMapper.insertUserRole(user.getId(), roleId);

        log.info("初始管理员创建成功，用户名：{}", adminUsername);
    }
}