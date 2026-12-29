
package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import lombok.Data;

import java.util.List;

@Data
public class UserCreateRequest {

    /**
     * 登录账号
     */
    @NotBlank(message = "登录账号不能为空")
    @Size(max = 50, message = "登录账号不能超过50个字符")
    private String username;

    /**
     * 初始密码
     */
    @NotBlank(message = "初始密码不能为空")
    @Size(min = 8, max = 64, message = "密码长度必须在8到64个字符之间")
    private String password;

    /**
     * 真实姓名
     */
    @NotBlank(message = "真实姓名不能为空")
    @Size(max = 50, message = "真实姓名不能超过50个字符")
    private String realName;

    /**
     * 手机号
     */
    @Size(max = 20, message = "手机号不能超过20个字符")
    private String phone;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;

    /**
     * 角色编码，例如 ADMIN、PRODUCTION、QUALITY
     */
    @NotEmpty(message = "至少需要分配一个角色")
    private List<String> roleCodes;
}
