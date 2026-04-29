package com.cmq.controller;

import com.cmq.feign.ConsumerFeignClient;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户管理控制器
 * 
 * @author cmq
 */
@RestController
@RequestMapping("/api/admin/users")
public class UserController {
    
    @Autowired
    private ConsumerFeignClient consumerFeignClient;
    
    /**
     * 分页查询用户列表
     */
    @GetMapping
    public R<PageResult> getUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        return consumerFeignClient.getUsers(username, phone, status, pageNum, pageSize);
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public R<Map<String, Object>> getUserById(@PathVariable Long id) {
        return consumerFeignClient.getUserById(id);
    }
    
    /**
     * 更新用户状态（禁用/启用）
     */
    @PatchMapping("/{id}/status")
    public R<Void> updateUserStatus(
            @PathVariable Long id, 
            @RequestParam Integer status) {
        return consumerFeignClient.updateUserStatus(id, status);
    }
}
