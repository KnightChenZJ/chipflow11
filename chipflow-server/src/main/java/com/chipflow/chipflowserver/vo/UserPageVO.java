package com.chipflow.chipflowserver.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserPageVO {

    /**
     * 用户列表
     */
    private List<UserVO> records;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页数量
     */
    private Integer pageSize;
}