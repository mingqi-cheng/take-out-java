package com.cmq;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 订单服务启动类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@SpringBootApplication(scanBasePackages = {"com.cmq", "org.apache.rocketmq"})
@EnableDiscoveryClient
@EnableTransactionManagement
@EnableScheduling
@MapperScan("com.cmq.mapper")
@OpenAPIDefinition(
    info = @Info(
        title = "订单服务API",
        version = "1.0",
        description = "提供订单全生命周期管理功能，包括创建订单、支付订单、商家接单、配送管理、订单查询等"
    )
)
public class OrderApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
        System.out.println("==================================");
        System.out.println("订单服务启动成功！");
        System.out.println("==================================");
    }
}