package com.cmq.service.impl;

import com.cmq.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 后台管理服务实现类
 * 
 * @author cmq
 */
@Service
@Slf4j
public class AdminServiceImpl implements AdminService {

    @Override
    public String getSystemStats() {
        log.info("获取系统统计信息");
        return "System is running normally!";
    }
}
