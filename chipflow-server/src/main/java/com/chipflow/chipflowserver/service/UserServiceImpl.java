
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.UserCreateRequest;
import com.chipflow.chipflowserver.entity.SysUser;
import com.chipflow.chipflowserver.mapper.SysUserMapper;
import com.chipflow.chipflowserver.vo.UserPageVO;
import com.chipflow.chipflowserver.vo.UserVO;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private static final Set<String> ALLOWED_ROLES =
            Set.of("ADMIN", "PRODUCTION", "QUALITY");

    public UserServiceImpl(
            SysUserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 分页查询用户
     */
    @Override
    public UserPageVO findUserPage(
            String keyword,
            Integer status,
            Integer pageNum,
            Integer pageSize
    ) {

        if (pageNum == null || pageNum < 1) {
            throw new IllegalArgumentException("当前页码必须大于0");
        }

        if (pageSize == null || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException("每页数量必须在1到100之间");
        }

        if (status != null && status != 0 && status != 1) {
            throw new IllegalArgumentException("账号状态不合法");
        }

        if (keyword != null) {
            keyword = keyword.trim();

            if (keyword.isEmpty()) {
                keyword = null;
            }
        }

        long offset = (long) (pageNum - 1) * pageSize;

        List<UserVO> records = userMapper.findUserPage(
                keyword,
                status,
                (int) offset,
                pageSize
        );

        for (UserVO user : records) {
            user.setRoles(
                    userMapper.findRoleNamesByUserId(user.getId())
            );
        }

        long total = userMapper.countUserPage(keyword, status);

        UserPageVO pageVO = new UserPageVO();
        pageVO.setRecords(records);
        pageVO.setTotal(total);
        pageVO.setPageNum(pageNum);
        pageVO.setPageSize(pageSize);

        return pageVO;
    }

    /**
     * 创建用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO createUser(UserCreateRequest request) {

        // 1. 基本参数处理
        String username = request.getUsername().trim();
        String realName = request.getRealName().trim();

        String phone = request.getPhone() == null
                ? null : request.getPhone().trim();

        String email = request.getEmail() == null
                ? null : request.getEmail().trim();

        if (phone != null && phone.isEmpty()) {
            phone = null;
        }

        if (email != null && email.isEmpty()) {
            email = null;
        }

        // 2. 检查账号是否已经存在
        if (userMapper.findByUsername(username) != null) {
            throw new IllegalArgumentException("该登录账号已经存在");
        }

        // 3. 检查角色是否合法
        if (request.getRoleCodes() == null
                || request.getRoleCodes().isEmpty()) {
            throw new IllegalArgumentException("至少需要分配一个角色");
        }

        List<String> roleCodes = new ArrayList<>();

        for (String roleCode : request.getRoleCodes()) {

            if (roleCode == null) {
                throw new IllegalArgumentException("角色编码不能为空");
            }

            String code = roleCode.trim().toUpperCase();

            if (!ALLOWED_ROLES.contains(code)) {
                throw new IllegalArgumentException("不支持的角色：" + code);
            }

            if (!roleCodes.contains(code)) {
                roleCodes.add(code);
            }
        }

        // 4. 确保默认角色存在
        userMapper.insertDefaultRoles();

        // 5. 创建用户实体
        SysUser user = new SysUser();

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setStatus(1);

        // 6. 保存用户
        int rows = userMapper.insert(user);

        if (rows != 1 || user.getId() == null) {
            throw new IllegalStateException("用户创建失败");
        }

        // 7. 绑定角色
        for (String roleCode : roleCodes) {

            Long roleId = userMapper.findRoleIdByCode(roleCode);

            if (roleId == null) {
                throw new IllegalArgumentException(
                        "角色不存在：" + roleCode
                );
            }

            int roleRows = userMapper.insertUserRole(
                    user.getId(),
                    roleId
            );

            if (roleRows != 1) {
                throw new IllegalStateException(
                        "用户角色绑定失败：" + roleCode
                );
            }
        }

        // 8. 查询创建后的用户信息
        SysUser savedUser = userMapper.findById(user.getId());

        if (savedUser == null) {
            throw new IllegalStateException("用户创建后查询失败");
        }

        // 9. 组装安全返回对象，不返回密码
        UserVO userVO = new UserVO();

        userVO.setId(savedUser.getId());
        userVO.setUsername(savedUser.getUsername());
        userVO.setRealName(savedUser.getRealName());
        userVO.setPhone(savedUser.getPhone());
        userVO.setEmail(savedUser.getEmail());
        userVO.setStatus(savedUser.getStatus());
        userVO.setCreatedAt(savedUser.getCreatedAt());
        userVO.setRoles(
                userMapper.findRoleNamesByUserId(savedUser.getId())
        );

        return userVO;
    }


    /**
     * 修改用户账号状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(
            Long userId,
            Integer status,
            Long operatorId
    ) {
        // 1. 参数校验
        if (userId == null || operatorId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("账号状态不合法");
        }

        // 2. 禁止管理员修改自己的账号状态
        if (userId.equals(operatorId)) {
            throw new IllegalArgumentException("不能修改自己的账号状态");
        }

        // 3. 查询目标用户
        SysUser targetUser = userMapper.findById(userId);

        if (targetUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 4. 如果状态没有变化，直接返回
        if (targetUser.getStatus() != null
                && targetUser.getStatus().equals(status)) {
            return;
        }

// 5. 禁止禁用最后一个启用状态的管理员
        if (status == 0
                && userMapper.countAdminRoleByUserId(userId) > 0) {

            // 先锁定 ADMIN 角色记录，保证管理员禁用操作串行执行
            Long adminRoleId = userMapper.lockAdminRole();

            if (adminRoleId == null) {
                throw new IllegalStateException("系统管理员角色不存在");
            }

            // 获得锁后重新统计启用管理员数量
            int enabledAdminCount = userMapper.countEnabledAdmins();

            if (enabledAdminCount <= 1) {
                throw new IllegalArgumentException(
                        "系统至少需要保留一个启用状态的管理员"
                );
            }
        }

        // 6. 更新账号状态
        int rows = userMapper.updateUserStatus(userId, status);

        if (rows != 1) {
            throw new IllegalStateException("修改用户状态失败");
        }
    }


}
