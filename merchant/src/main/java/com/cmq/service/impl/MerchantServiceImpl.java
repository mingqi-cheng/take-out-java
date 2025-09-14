package com.cmq.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.dto.MerchantDTO;
import com.cmq.dto.MerchantQueryDTO;
import com.cmq.entity.Merchant;
import com.cmq.exception.BusinessException;
import com.cmq.mapper.MerchantMapper;
import com.cmq.service.MerchantService;
import com.cmq.vo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商家服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {
    
    private final MerchantMapper merchantMapper;
    
    @Override
    @Transactional
    public Merchant createMerchant(MerchantDTO merchantDTO) {
        // 检查商家名称是否已存在
        if (merchantMapper.findByName(merchantDTO.getName()) != null) {
            throw new BusinessException("商家名称已存在");
        }
        
        // 检查用户是否已有商家
        if (merchantDTO.getUserId() != null && 
            merchantMapper.findByUserId(merchantDTO.getUserId()) != null) {
            throw new BusinessException("该用户已经拥有商家，不能重复创建");
        }
        
        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        
        merchantMapper.insert(merchant);
        return merchant;
    }
    
    @Override
    @Transactional
    public Merchant updateMerchant(Long id, MerchantDTO merchantDTO) {
        Merchant merchant = getMerchantById(id);
        
        // 检查商家名称变更
        if (merchantDTO.getName() != null && 
            !merchantDTO.getName().equals(merchant.getName())) {
            if (merchantMapper.findByName(merchantDTO.getName()) != null) {
                throw new BusinessException("商家名称已存在");
            }
        }
        
        // 检查用户ID变更
        if (merchantDTO.getUserId() != null && 
            !merchantDTO.getUserId().equals(merchant.getUserId())) {
            if (merchantMapper.findByUserId(merchantDTO.getUserId()) != null) {
                throw new BusinessException("该用户已经拥有其他商家");
            }
        }
        
        BeanUtils.copyProperties(merchantDTO, merchant, "id", "createdAt");
        
        merchantMapper.updateById(merchant);
        return merchant;
    }
    
    @Override
    public Merchant getMerchantById(Long userId) {
        Merchant merchant = merchantMapper.selectById(userId);

        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        return merchant;
    }
    
    @Override
    public Merchant getMerchantByUserId(Long userId) {
        Merchant merchant = merchantMapper.findByUserId(userId);
        if (merchant == null) {
            throw new BusinessException("该用户没有关联的商家");
        }
        return merchant;
    }
    
    @Override
    public PageResult<Merchant> getMerchants(MerchantQueryDTO queryDTO) {
        Page<Merchant> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        IPage<Merchant> result = merchantMapper.findMerchantsWithDistance(
                page,
                queryDTO.getName(),
                queryDTO.getLatitude(),
                queryDTO.getLongitude());
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                queryDTO.getPage(),
                queryDTO.getSize());
    }
    
    @Override
    public List<Merchant> getActiveMerchants() {
        return merchantMapper.findActiveMerchants();
    }
    
    @Override
    @Transactional
    public void updateMerchantStatus(Long id, Integer status) {
        Merchant merchant = getMerchantById(id);
        merchant.setStatus(status);
        merchantMapper.updateById(merchant);
    }
    
    @Override
    @Transactional
    public void deleteMerchant(Long id) {
        if (merchantMapper.selectById(id) == null) {
            throw new BusinessException("商家不存在");
        }
        merchantMapper.deleteById(id);
    }
}