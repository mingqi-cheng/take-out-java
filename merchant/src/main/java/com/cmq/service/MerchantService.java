package com.cmq.service;

import com.cmq.dto.MerchantDTO;
import com.cmq.dto.MerchantQueryDTO;
import com.cmq.entity.Merchant;
import com.cmq.vo.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 商家服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
public interface MerchantService {
    
    /**
     * 创建商家
     */
    Merchant createMerchant(MerchantDTO merchantDTO);
    
    /**
     * 更新商家信息
     */
    Merchant updateMerchant(Long id, MerchantDTO merchantDTO);
    
    /**
     * 根据ID获取商家信息
     */
    Merchant getMerchantById(Long id);
    
    /**
     * 根据用户ID获取商家信息
     */
    Merchant getMerchantByUserId(Long userId);
    
    /**
     * 分页查询商家
     */
    PageResult<Merchant> getMerchants(MerchantQueryDTO queryDTO);
    
    /**
     * 获取所有营业中的商家
     */
    List<Merchant> getActiveMerchants();
    
    /**
     * 更新商家状态
     */
    void updateMerchantStatus(Long id, Integer status);
    
    /**
     * 删除商家
     */
    /**
     * 获取商家统计数据
     */
    void deleteMerchant(Long id);
    java.util.Map<String, Object> getMerchantStatistics();
}