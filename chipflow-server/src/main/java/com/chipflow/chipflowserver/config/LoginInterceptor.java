package com.chipflow.chipflowserver.config;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.controller.AuthController;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    public LoginInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {

        HttpSession session = request.getSession(false);

        // 没有 Session 或没有登录信息
        if (session == null
                || session.getAttribute(AuthController.LOGIN_USER) == null) {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");

            objectMapper.writeValue(
                    response.getWriter(),
                    ApiResponse.error("请先登录")
            );

            return false;
        }

        return true;
    }
}