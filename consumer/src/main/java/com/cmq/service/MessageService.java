package com.cmq.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cmq.dto.MessageDTO;
import com.cmq.dto.MessageQueryDTO;
import com.cmq.entity.ChatMessage;
import com.cmq.entity.Message;
import com.cmq.vo.MessageVO;

import java.util.List;

/**
 * 消息服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
public interface MessageService {
    
    /**
     * 发送消息
     *
     * @param messageDTO 消息DTO
     * @return 消息实体
     */
    Message sendMessage(MessageDTO messageDTO);
    
    /**
     * 查询消息列表
     *
     * @param queryDTO 查询条件
     * @return 消息列表
     */
    IPage<MessageVO> queryMessageList(MessageQueryDTO queryDTO);
    
    /**
     * 查询未读消息数量
     *
     * @param receiverId 接收者ID
     * @return 未读消息数量
     */
    Integer getUnreadCount(Long receiverId);
    
    /**
     * 标记消息为已读
     *
     * @param messageId 消息ID
     * @param receiverId 接收者ID
     * @return 是否成功
     */
    Boolean markAsRead(Long messageId, Long receiverId);
    
    /**
     * 批量标记消息为已读
     *
     * @param receiverId 接收者ID
     * @param senderId 发送者ID
     * @return 是否成功
     */
    Boolean markBatchAsRead(Long receiverId, Long senderId);
    
    /**
     * 获取聊天历史记录
     *
     * @param userId 当前用户ID
     * @param contactId 联系人ID
     * @param queryDTO 查询条件
     * @return 聊天记录
     */
    IPage<MessageVO> getChatHistory(Long userId, Long contactId, MessageQueryDTO queryDTO);
    
    /**
     * 保存聊天消息到数据库
     *
     * @param chatMessage 聊天消息
     * @return 保存的消息实体
     */
    Message saveChatMessage(ChatMessage chatMessage);
}