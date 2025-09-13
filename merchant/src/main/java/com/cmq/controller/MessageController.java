package com.cmq.controller;

import com.cmq.dto.MessageDTO;
import com.cmq.dto.MessageQueryDTO;
import com.cmq.entity.Message;
import com.cmq.service.MessageService;
import com.cmq.vo.R;
import com.cmq.vo.MessageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器（商家端）
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Slf4j
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {
    
    private final MessageService messageService;
    
    /**
     * 发送消息
     */
    @PostMapping
    public R<Message> sendMessage(@RequestBody MessageDTO messageDTO, HttpServletRequest request) {
        try {
            // 从请求头中获取发送者ID（商家ID）
            String merchantIdStr = request.getHeader("X-Merchant-Id");
            if (merchantIdStr == null || merchantIdStr.isEmpty()) {
                return R.error(401, "未登录");
            }
            
            Long senderId = Long.valueOf(merchantIdStr);
            messageDTO.setSenderId(senderId);
            
            Message message = messageService.sendMessage(messageDTO);
            log.info("发送消息成功，消息ID: {}", message.getId());
            return R.success("发送成功", message);
        } catch (Exception e) {
            log.error("发送消息失败: {}", e.getMessage(), e);
            return R.error(500, "发送消息失败");
        }
    }
    
    /**
     * 查询消息列表
     */
    @GetMapping
    public R<IPage<MessageVO>> queryMessageList(MessageQueryDTO queryDTO, HttpServletRequest request) {
        try {
            // 从请求头中获取商家ID
            String merchantIdStr = request.getHeader("X-Merchant-Id");
            if (merchantIdStr == null || merchantIdStr.isEmpty()) {
                return R.error(401, "未登录");
            }
            
            // 如果没有指定接收者，则默认当前商家为接收者
            if (queryDTO.getReceiverId() == null) {
                queryDTO.setReceiverId(Long.valueOf(merchantIdStr));
            }
            
            IPage<MessageVO> page = messageService.queryMessageList(queryDTO);
            return R.success(page);
        } catch (Exception e) {
            log.error("查询消息列表失败: {}", e.getMessage(), e);
            return R.error(500, "查询消息列表失败");
        }
    }
    
    /**
     * 查询未读消息数量
     */
    @GetMapping("/unread-count")
    public R<Integer> getUnreadCount(HttpServletRequest request) {
        try {
            // 从请求头中获取商家ID
            String merchantIdStr = request.getHeader("X-Merchant-Id");
            if (merchantIdStr == null || merchantIdStr.isEmpty()) {
                return R.error(401, "未登录");
            }
            
            Long receiverId = Long.valueOf(merchantIdStr);
            Integer count = messageService.getUnreadCount(receiverId);
            return R.success(count);
        } catch (Exception e) {
            log.error("查询未读消息数量失败: {}", e.getMessage(), e);
            return R.error(500, "查询未读消息数量失败");
        }
    }
    
    /**
     * 标记消息为已读
     */
    @PutMapping("/{messageId}/read")
    public R<String> markAsRead(@PathVariable Long messageId, HttpServletRequest request) {
        try {
            // 从请求头中获取商家ID
            String merchantIdStr = request.getHeader("X-Merchant-Id");
            if (merchantIdStr == null || merchantIdStr.isEmpty()) {
                return R.error(401, "未登录");
            }
            
            Long receiverId = Long.valueOf(merchantIdStr);
            Boolean result = messageService.markAsRead(messageId, receiverId);
            
            if (result) {
                return R.success("标记已读成功");
            } else {
                return R.error(400, "标记已读失败");
            }
        } catch (Exception e) {
            log.error("标记消息为已读失败: {}", e.getMessage(), e);
            return R.error(500, "标记消息为已读失败");
        }
    }
    
    /**
     * 批量标记消息为已读
     */
    @PutMapping("/batch-read")
    public R<String> markBatchAsRead(@RequestParam Long senderId, HttpServletRequest request) {
        try {
            // 从请求头中获取商家ID
            String merchantIdStr = request.getHeader("X-Merchant-Id");
            if (merchantIdStr == null || merchantIdStr.isEmpty()) {
                return R.error(401, "未登录");
            }
            
            Long receiverId = Long.valueOf(merchantIdStr);
            Boolean result = messageService.markBatchAsRead(receiverId, senderId);
            
            if (result) {
                return R.success("批量标记已读成功");
            } else {
                return R.error(400, "批量标记已读失败");
            }
        } catch (Exception e) {
            log.error("批量标记消息为已读失败: {}", e.getMessage(), e);
            return R.error(500, "批量标记消息为已读失败");
        }
    }
}