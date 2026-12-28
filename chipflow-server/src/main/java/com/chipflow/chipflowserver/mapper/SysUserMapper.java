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
            status
        ) VALUES (
            #{username},
            #{password},
            #{realName},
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
}