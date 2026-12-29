
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.UserCreateRequest;
import com.chipflow.chipflowserver.service.UserService;
import com.chipflow.chipflowserver.vo.LoginUserVO;
import com.chipflow.chipflowserver.vo.UserPageVO;
import com.chipflow.chipflowserver.vo.UserVO;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 检查当前登录用户是否具有管理员权限
     */
    private boolean isAdmin(HttpSession session) {

        LoginUserVO loginUser = (LoginUserVO)
                session.getAttribute(AuthController.LOGIN_USER);

        return loginUser != null
                && loginUser.getRoleCodes() != null
                && loginUser.getRoleCodes().contains("ADMIN");
    }

    /**
     * 分页查询用户
     */
    @GetMapping
    public ResponseEntity<ApiResponse<UserPageVO>> findUserPage(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpSession session
    ) {

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("没有用户管理权限"));
        }

        UserPageVO result = userService.findUserPage(
                keyword,
                status,
                pageNum,
                pageSize
        );

        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }

    /**
     * 新增用户
     */
    @PostMapping
    public ResponseEntity<ApiResponse<UserVO>> createUser(
            @Valid @RequestBody UserCreateRequest request,
            HttpSession session
    ) {

        // 1. 检查管理员权限
        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("没有用户管理权限"));
        }

        // 2. 创建用户
        UserVO result = userService.createUser(request);

        // 3. 返回 HTTP 201
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("用户创建成功", result));
    }


    /**
     * 修改用户账号状态
     */
    @PutMapping("/{userId}/status")
    public ResponseEntity<ApiResponse<Void>> updateUserStatus(
            @PathVariable Long userId,
            @RequestBody Map<String, Integer> request,
            HttpSession session
    ) {
        // 1. 校验管理员权限
        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("没有用户管理权限"));
        }

        // 2. 获取当前登录管理员
        LoginUserVO loginUser = (LoginUserVO)
                session.getAttribute(AuthController.LOGIN_USER);

        // 3. 获取目标状态
        Integer status = request.get("status");

        // 4. 调用业务层
        userService.updateUserStatus(
                userId,
                status,
                loginUser.getId()
        );

        return ResponseEntity.ok(
                ApiResponse.success("用户状态修改成功", null)
        );
    }

}
