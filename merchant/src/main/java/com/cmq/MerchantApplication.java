package com.cmq;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 商家服务启动类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@SpringBootApplication(scanBasePackages = {"com.cmq", "org.apache.rocketmq"})
@EnableDiscoveryClient
@EnableTransactionManagement
@EnableScheduling
@EnableFeignClients
@MapperScan("com.cmq.mapper")
public class MerchantApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MerchantApplication.class, args);
        System.out.println("==================================");
        System.out.println("商家服务启动成功！");
        System.out.println("==================================");
    }
}