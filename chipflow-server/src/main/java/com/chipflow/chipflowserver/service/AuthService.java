package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.SysUser;
import com.chipflow.chipflowserver.mapper.SysUserMapper;
import com.chipflow.chipflowserver.vo.LoginUserVO;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final SysUserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    public AuthService(
            SysUserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 用户登录
     */
    public LoginUserVO login(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        // 根据用户名查询用户
        SysUser user = userMapper.findByUsername(username);

        // 用户不存在
        if (user == null) {
            return null;
        }

        // 用户已禁用
        if (user.getStatus() == null || user.getStatus() != 1) {
            return null;
        }

        // BCrypt 密码验证
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }

        // 查询角色
        List<String> roleCodes =
                userMapper.findRoleCodesByUserId(user.getId());

        List<String> roles =
                userMapper.findRoleNamesByUserId(user.getId());

        // 构建安全的用户信息
        LoginUserVO vo = new LoginUserVO();

        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setRoleCodes(roleCodes);
        vo.setRoles(roles);

        return vo;
    }
}