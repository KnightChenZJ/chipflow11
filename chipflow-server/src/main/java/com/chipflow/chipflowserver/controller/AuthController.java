
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.LoginRequest;
import com.chipflow.chipflowserver.service.AuthService;
import com.chipflow.chipflowserver.vo.LoginUserVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Session 中保存登录用户的属性名称
    public static final String LOGIN_USER = "loginUser";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginUserVO>> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {

        if (request == null
                || request.getUsername() == null
                || request.getUsername().isBlank()
                || request.getPassword() == null
                || request.getPassword().isBlank()) {

            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error("用户名和密码不能为空"));
        }

        // 验证用户名和密码
        LoginUserVO user = authService.login(
                request.getUsername(),
                request.getPassword()
        );

        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("用户名或密码错误，或账号已停用"));
        }

        if (request.getRoleCode() != null && !request.getRoleCode().isBlank()) {
            if (user.getRoleCodes() == null || !user.getRoleCodes().contains(request.getRoleCode())) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("该账号没有所选角色的登录权限"));
            }
        }

        // 创建 Session
        HttpSession session = httpRequest.getSession(true);

        // 更换 Session ID，降低会话固定风险
        httpRequest.changeSessionId();

        // 保存当前登录用户
        session.setAttribute(LOGIN_USER, user);

        return ResponseEntity.ok(
                ApiResponse.success("登录成功", user)
        );
    }

    /**
     * 获取当前登录用户
     */
    @GetMapping("/current")
    public ResponseEntity<ApiResponse<LoginUserVO>> current(
            HttpSession session
    ) {

        LoginUserVO user = (LoginUserVO)
                session.getAttribute(LOGIN_USER);

        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("当前未登录"));
        }

        return ResponseEntity.ok(
                ApiResponse.success(user)
        );
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {

        session.invalidate();

        return ApiResponse.success("退出登录成功", null);
    }
}
