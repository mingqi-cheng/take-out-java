package com.cmq.controller;

import com.cmq.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 库存管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    /**
     * 扣减库存
     */
    @PostMapping("/deduct")
    public void deductInventory(@RequestBody Map<Long, Integer> dishQuantities) {
        log.info("接收到扣减库存请求: {}", dishQuantities);
        inventoryService.deductInventory(dishQuantities);
        log.info("扣减库存处理完成: {}", dishQuantities);
    }
    
    /**
     * 恢复库存
     */
    @PostMapping("/restore")
    public void restoreInventory(@RequestBody Map<Long, Integer> dishQuantities) {
        log.info("接收到恢复库存请求: {}", dishQuantities);
        inventoryService.restoreInventory(dishQuantities);
        log.info("恢复库存处理完成: {}", dishQuantities);
    }
}