
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.UserCreateRequest;
import com.chipflow.chipflowserver.vo.UserPageVO;
import com.chipflow.chipflowserver.vo.UserVO;

public interface UserService {

    /**
     * 分页查询用户
     */
    UserPageVO findUserPage(
            String keyword,
            Integer status,
            Integer pageNum,
            Integer pageSize
    );

    /**
     * 创建用户
     *
     * @param request 用户创建请求
     * @return 创建成功后的用户信息
     */
    UserVO createUser(UserCreateRequest request);


    /**
     * 修改用户账号状态
     *
     * @param userId 目标用户ID
     * @param status 目标状态：1启用，0禁用
     * @param operatorId 当前操作管理员ID
     */
    void updateUserStatus(
            Long userId,
            Integer status,
            Long operatorId
    );

}
