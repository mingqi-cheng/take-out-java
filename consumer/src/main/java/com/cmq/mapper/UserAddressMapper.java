package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cmq.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户地址数据访问层
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
    
    /**
     * 根据用户ID查询地址列表
     */
    @Select("SELECT * FROM user_addresses WHERE user_id = #{userId} ORDER BY is_default DESC, created_at DESC")
    List<UserAddress> findByUserIdOrderByIsDefaultDescCreatedAtDesc(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查询默认地址
     */
    @Select("SELECT * FROM user_addresses WHERE user_id = #{userId} AND is_default = 1")
    UserAddress findByUserIdAndIsDefaultTrue(@Param("userId") Long userId);
    
    /**
     * 检查用户是否有默认地址
     */
    @Select("SELECT COUNT(*) FROM user_addresses WHERE user_id = #{userId} AND is_default = 1")
    int existsByUserIdAndIsDefaultTrue(@Param("userId") Long userId);
    
    /**
     * 清除用户的所有默认地址标记
     */
    @Update("UPDATE user_addresses SET is_default = 0 WHERE user_id = #{userId}")
    int clearDefaultAddress(@Param("userId") Long userId);
    
    /**
     * 统计用户地址数量
     */
    @Select("SELECT COUNT(*) FROM user_addresses WHERE user_id = #{userId}")
    long countByUserId(@Param("userId") Long userId);
}