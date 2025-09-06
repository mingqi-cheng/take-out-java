package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问层
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名查找用户
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(@Param("username") String username);
    
    /**
     * 根据手机号查找用户
     */
    @Select("SELECT * FROM users WHERE phone = #{phone}")
    User findByPhone(@Param("phone") String phone);
    
    /**
     * 根据邮箱查找用户
     */
    @Select("SELECT * FROM users WHERE email = #{email}")
    User findByEmail(@Param("email") String email);
    
    /**
     * 检查用户名是否存在
     */
    @Select("SELECT COUNT(*) FROM users WHERE username = #{username}")
    int existsByUsername(@Param("username") String username);
    
    /**
     * 检查手机号是否存在
     */
    @Select("SELECT COUNT(*) FROM users WHERE phone = #{phone}")
    int existsByPhone(@Param("phone") String phone);
    
    /**
     * 检查邮箱是否存在
     */
    @Select("SELECT COUNT(*) FROM users WHERE email = #{email}")
    int existsByEmail(@Param("email") String email);
    
    /**
     * 根据用户名或手机号查找用户
     */
    @Select("SELECT * FROM users WHERE username = #{account} OR phone = #{account}")
    User findByUsernameOrPhone(@Param("account") String account);
    
    /**
     * 根据角色分页查询用户
     */
    @Select("SELECT * FROM users WHERE role = #{role} AND status = #{status}")
    IPage<User> findByRoleAndStatus(Page<User> page, @Param("role") Integer role, @Param("status") Integer status);
    
    /**
     * 模糊查询用户
     */
    @Select({"<script>",
            "SELECT * FROM users WHERE 1=1 ",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND (username LIKE CONCAT('%', #{keyword}, '%') ",
            "OR nickname LIKE CONCAT('%', #{keyword}, '%') ",
            "OR phone LIKE CONCAT('%', #{keyword}, '%')) ",
            "</if>",
            "<if test='role != null'>",
            "AND role = #{role} ",
            "</if>",
            "<if test='status != null'>",
            "AND status = #{status} ",
            "</if>",
            "</script>"})
    IPage<User> searchUsers(Page<User> page,
                           @Param("keyword") String keyword,
                           @Param("role") Integer role,
                           @Param("status") Integer status);
}