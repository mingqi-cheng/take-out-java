package com.cmq.feign;

import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 消费者服务 Feign 客户端
 *
 * @author cmq
 */
@FeignClient(name = "consumer-service",path = "/api")
public interface ConsumerFeignClient {

    /**
     * 分页查询用户列表
     */
    @GetMapping("/users")
    R<PageResult> getUsers(
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "pageNum") Integer pageNum,
            @RequestParam(value = "pageSize") Integer pageSize
    );

    /**
     * 获取用户详情
     */
    @GetMapping("/users/{id}")
    R<Map<String, Object>> getUserById(@PathVariable("id") Long id);

    /**
     * 更新用户状态
     */
    @PatchMapping("/users/{id}/status")
    R<Void> updateUserStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") Integer status
    );
    
    /**
     * 获取用户统计数据
     */
    @GetMapping("/users/admin/statistics")
    R<Map<String, Object>> getUserStatistics();
}