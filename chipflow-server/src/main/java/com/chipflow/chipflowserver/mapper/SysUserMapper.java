package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysUserMapper {

    /**
     * 根据用户名查询用户
     */
    @Select("""
        SELECT
            id,
            username,
            password,
            real_name AS realName,
            phone,
            email,
            status,
            created_at AS createdAt,
            updated_at AS updatedAt
        FROM sys_user
        WHERE username = #{username}
        LIMIT 1
        """)
    SysUser findByUsername(@Param("username") String username);


    /**
     * 根据用户 ID 查询用户
     */
    @Select("""
        SELECT
            id,
            username,
            password,
            real_name AS realName,
            phone,
            email,
            status,
            created_at AS createdAt,
            updated_at AS updatedAt
        FROM sys_user
        WHERE id = #{id}
        """)
    SysUser findById(@Param("id") Long id);


    /**
     * 查询用户角色编码
     */
    @Select("""
        SELECT r.role_code
        FROM sys_user_role ur
        JOIN sys_role r ON ur.role_id = r.id
        WHERE ur.user_id = #{userId}
        """)
    List<String> findRoleCodesByUserId(@Param("userId") Long userId);


    /**
     * 查询用户角色名称
     */
    @Select("""
        SELECT r.role_name
        FROM sys_user_role ur
        JOIN sys_role r ON ur.role_id = r.id
        WHERE ur.user_id = #{userId}
        """)
    List<String> findRoleNamesByUserId(@Param("userId") Long userId);


    /**
     * 查询用户总数
     */
    @Select("SELECT COUNT(*) FROM sys_user")
    long countUsers();


    /**
     * 分页查询用户
     */
    @Select("""
    <script>
    SELECT
        u.id,
        u.username,
        u.real_name AS realName,
        u.phone,
        u.email,
        u.status,
        u.created_at AS createdAt
    FROM sys_user u
    WHERE 1 = 1

    <if test="keyword != null and keyword != ''">
        AND (
            u.username LIKE CONCAT('%', #{keyword}, '%')
            OR u.real_name LIKE CONCAT('%', #{keyword}, '%')
            OR u.phone LIKE CONCAT('%', #{keyword}, '%')
        )
    </if>

    <if test="status != null">
        AND u.status = #{status}
    </if>

    ORDER BY u.id ASC
    LIMIT #{offset}, #{pageSize}
    </script>
    """)
    List<com.chipflow.chipflowserver.vo.UserVO> findUserPage(
            @Param("keyword") String keyword,
            @Param("status") Integer status,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );


    /**
     * 统计符合条件的用户数量
     */
    @Select("""
    <script>
    SELECT COUNT(*)
    FROM sys_user
    WHERE 1 = 1

    <if test="keyword != null and keyword != ''">
        AND (
            username LIKE CONCAT('%', #{keyword}, '%')
            OR real_name LIKE CONCAT('%', #{keyword}, '%')
            OR phone LIKE CONCAT('%', #{keyword}, '%')
        )
    </if>

    <if test="status != null">
        AND status = #{status}
    </if>
    </script>
    """)
    long countUserPage(
            @Param("keyword") String keyword,
            @Param("status") Integer status
    );


    /**
     * 初始化系统角色
     */
    @Insert("""
        INSERT IGNORE INTO sys_role
            (role_code, role_name, description)
        VALUES
            ('ADMIN', '系统管理员', '拥有系统管理权限'),
            ('PRODUCTION', '生产人员', '负责生产执行与生产报工'),
            ('QUALITY', '质量人员', '负责质量管理与芯片追溯')
        """)
    int insertDefaultRoles();


    /**
     * 根据角色编码查询角色 ID
     */
    @Select("""
        SELECT id
        FROM sys_role
        WHERE role_code = #{roleCode}
        """)
    Long findRoleIdByCode(@Param("roleCode") String roleCode);


    /**
     * 新增用户
     */
    @Insert("""
        INSERT INTO sys_user (
            username,
            password,
            real_name,
            phone,
            email,
            status
        ) VALUES (
            #{username},
            #{password},
            #{realName},
            #{phone},
            #{email},
            1
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    /**
     * 绑定用户角色
     */
    @Insert("""
        INSERT IGNORE INTO sys_user_role (
            user_id,
            role_id
        ) VALUES (
            #{userId},
            #{roleId}
        )
        """)
    int insertUserRole(
            @Param("userId") Long userId,
            @Param("roleId") Long roleId
    );


    /**
     * 修改用户账号状态
     */
    @Update("""
        UPDATE sys_user
        SET status = #{status},
            updated_at = CURRENT_TIMESTAMP
        WHERE id = #{userId}
        """)
    int updateUserStatus(
            @Param("userId") Long userId,
            @Param("status") Integer status
    );


    /**
     * 判断用户是否拥有管理员角色
     */
    @Select("""
        SELECT COUNT(*)
        FROM sys_user_role ur
        JOIN sys_role r ON ur.role_id = r.id
        WHERE ur.user_id = #{userId}
          AND r.role_code = 'ADMIN'
        """)
    int countAdminRoleByUserId(@Param("userId") Long userId);


    /**
     * 统计启用状态的管理员数量
     */
    @Select("""
        SELECT COUNT(DISTINCT u.id)
        FROM sys_user u
        JOIN sys_user_role ur ON u.id = ur.user_id
        JOIN sys_role r ON ur.role_id = r.id
        WHERE u.status = 1
          AND r.role_code = 'ADMIN'
        """)
    int countEnabledAdmins();


    /**
     * 锁定 ADMIN 角色记录
     *
     * 必须在事务中调用。
     * 用于串行化管理员账号禁用操作。
     */
    @Select("""
        SELECT id
        FROM sys_role
        WHERE role_code = 'ADMIN'
        FOR UPDATE
        """)
    Long lockAdminRole();

}