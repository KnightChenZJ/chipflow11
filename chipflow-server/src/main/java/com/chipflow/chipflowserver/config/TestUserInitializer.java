package com.chipflow.chipflowserver.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时初始化各角色的测试账号（幂等）
 */
@Component
public class TestUserInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public TestUserInitializer(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        List<RoleSeed> roles = List.of(
                new RoleSeed("ADMIN", "系统管理员"),
                new RoleSeed("ENGINEER", "工程师"),
                new RoleSeed("PRODUCTION", "生产人员"),
                new RoleSeed("QUALITY", "质量人员"),
                new RoleSeed("EQUIPMENT", "设备人员")
        );

        for (RoleSeed role : roles) {
            ensureRole(role.code(), role.name());
        }

        List<UserSeed> users = List.of(
                new UserSeed("admin", "系统管理员", "13800000001", "admin@chipflow.com", "ADMIN"),
                new UserSeed("engineer", "测试工程师", "13800000002", "engineer@chipflow.com", "ENGINEER"),
                new UserSeed("production", "测试生产员", "13800000003", "production@chipflow.com", "PRODUCTION"),
                new UserSeed("quality", "测试质检员", "13800000004", "quality@chipflow.com", "QUALITY"),
                new UserSeed("equipment", "测试设备员", "13800000005", "equipment@chipflow.com", "EQUIPMENT")
        );

        for (UserSeed user : users) {
            ensureUser(user);
        }
    }

    private void ensureRole(String roleCode, String roleName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_role WHERE role_code = ?",
                Integer.class,
                roleCode
        );
        if (count == null || count == 0) {
            jdbcTemplate.update(
                    "INSERT INTO sys_role (role_code, role_name) VALUES (?, ?)",
                    roleCode,
                    roleName
            );
        }
    }

    private void ensureUser(UserSeed seed) {
        Integer userCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE username = ?",
                Integer.class,
                seed.username()
        );

        Long userId;
        if (userCount == null || userCount == 0) {
            String encodedPassword = passwordEncoder.encode("123456");
            jdbcTemplate.update(
                    "INSERT INTO sys_user (username, password, real_name, phone, email, status) VALUES (?, ?, ?, ?, ?, 1)",
                    seed.username(),
                    encodedPassword,
                    seed.realName(),
                    seed.phone(),
                    seed.email()
            );
        }

        userId = jdbcTemplate.queryForObject(
                "SELECT id FROM sys_user WHERE username = ?",
                Long.class,
                seed.username()
        );

        Long roleId = jdbcTemplate.queryForObject(
                "SELECT id FROM sys_role WHERE role_code = ?",
                Long.class,
                seed.roleCode()
        );

        if (userId != null && roleId != null) {
            Integer linkCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM sys_user_role WHERE user_id = ? AND role_id = ?",
                    Integer.class,
                    userId,
                    roleId
            );
            if (linkCount == null || linkCount == 0) {
                jdbcTemplate.update(
                        "INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)",
                        userId,
                        roleId
                );
            }
        }
    }

    private record RoleSeed(String code, String name) {}

    private record UserSeed(String username, String realName, String phone, String email, String roleCode) {}
}
