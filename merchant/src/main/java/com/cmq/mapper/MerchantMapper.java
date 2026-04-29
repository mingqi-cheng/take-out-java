package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商家数据访问层
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {
    @Select("SELECT user_id,name,description,logo_url,cover_url,phone,address,latitude,longitude,business_hours,delivery_fee,min_order_amount,rating,status,user_id,created_at,updated_at FROM merchants WHERE user_id=#{userId}")
    Merchant selectById(@Param("userId") Long userId);
    
    /**
     * 增加商家销量
     */
    @Update("UPDATE merchants SET sales_volume = COALESCE(sales_volume, 0) + #{salesCount} WHERE user_id = #{id}")
    void increaseSalesCount(@Param("id") Long id, @Param("salesCount") Integer salesCount);
    
    /**
     * 根据用户ID查找商家
     */
    @Select("SELECT * FROM merchants WHERE user_id = #{userId}")
    Merchant findByUserId(@Param("userId") Long userId);
    
    /**
     * 根据状态查询商家
     */
    @Select("SELECT * FROM merchants WHERE status = #{status}")
    List<Merchant> findByStatus(@Param("status") Integer status);
    
    /**
     * 根据商家名称查询商家
     */
    @Select("SELECT * FROM merchants WHERE name = #{name}")
    Merchant findByName(@Param("name") String name);
    
    /**
     * 分页查询商家（按距离排序）
     */
    @Select({"<script>",
            "SELECT * FROM merchants m ",
            "WHERE m.status = 1 ",
            "<if test='name != null and name != \"\"'>",
            "AND m.name LIKE CONCAT('%', #{name}, '%') ",
            "</if>",
            "ORDER BY ",
            "<choose>",
            "<when test='latitude != null and longitude != null'>",
            "ST_Distance_Sphere(POINT(m.longitude, m.latitude), POINT(#{longitude}, #{latitude}))",
            "</when>",
            "<otherwise>",
            "m.id",
            "</otherwise>",
            "</choose>",
            "</script>"})
    IPage<Merchant> findMerchantsWithDistance(
            Page<Merchant> page,
            @Param("name") String name,
            @Param("latitude") BigDecimal latitude,
            @Param("longitude") BigDecimal longitude);
    
    /**
     * 查询营业中的商家
     */
    @Select("SELECT * FROM merchants WHERE status = 1")
    List<Merchant> findActiveMerchants();


    /**
     * 统计总商家数
     */
    @Select("SELECT COUNT(*) FROM merchants")
    long countAllMerchants();

    /**
     * 统计指定状态的商家数
     */
    @Select("SELECT COUNT(*) FROM merchants WHERE status = #{status}")
    long countMerchantsByStatus(@Param("status") Integer status);

    /**
     * 查询热门商家TOP5（按销量排序）
     */
    @Select("SELECT * FROM merchants WHERE status = 1 ORDER BY sales_volume DESC LIMIT 5")
    List<Merchant> findTopMerchants();
}