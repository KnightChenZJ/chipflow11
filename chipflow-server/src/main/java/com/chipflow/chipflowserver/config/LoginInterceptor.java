package com.chipflow.chipflowserver.config;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.controller.AuthController;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import com.chipflow.chipflowserver.mapper.SysUserMapper;
import com.chipflow.chipflowserver.entity.SysUser;
import com.chipflow.chipflowserver.vo.LoginUserVO;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    private final ObjectMapper objectMapper;
    private final SysUserMapper userMapper;

    public LoginInterceptor(
            ObjectMapper objectMapper,
            SysUserMapper userMapper
    ) {
        this.objectMapper = objectMapper;
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {

        HttpSession session = request.getSession(false);

        // 1. 检查 Session
        if (session == null) {
            return unauthorized(response, "请先登录");
        }

        // 2. 获取当前登录用户
        LoginUserVO loginUser = (LoginUserVO)
                session.getAttribute(AuthController.LOGIN_USER);

        if (loginUser == null) {
            session.invalidate();
            return unauthorized(response, "请先登录");
        }

        // 3. 查询数据库中的最新用户信息
        SysUser user = userMapper.findById(loginUser.getId());

        // 4. 用户不存在或已被禁用，销毁旧 Session
        if (user == null
                || user.getStatus() == null
                || user.getStatus() != 1) {

            session.invalidate();
            return unauthorized(response, "账号已被禁用或不存在，请重新登录");
        }

        return true;
    }

    /**
     * 返回未登录响应
     */
    private boolean unauthorized(
            HttpServletResponse response,
            String message
    ) throws Exception {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        objectMapper.writeValue(
                response.getWriter(),
                ApiResponse.error(message)
        );

        return false;
    }
}