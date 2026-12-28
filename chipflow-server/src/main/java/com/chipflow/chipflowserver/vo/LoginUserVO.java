package com.chipflow.chipflowserver.vo;

import lombok.Data;

import java.util.List;

@Data
public class LoginUserVO {

    private Long id;

    private String username;

    private String realName;

    private String phone;

    private String email;

    private List<String> roleCodes;

    private List<String> roles;
}