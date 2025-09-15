package com.cmq.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cmq.dto.MessageDTO;
import com.cmq.dto.MessageQueryDTO;
import com.cmq.entity.ChatMessage;
import com.cmq.entity.Message;
import com.cmq.mapper.MessageMapper;
import com.cmq.service.MessageService;
import com.cmq.vo.MessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 消息服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {
    
    private final MessageMapper messageMapper;
    
    /**
     * 发送消息
     *
     * @param messageDTO 消息DTO
     * @return 消息实体
     */
    @Override
    public Message sendMessage(MessageDTO messageDTO) {
        Message message = new Message();
        message.setSenderId(messageDTO.getSenderId());
        message.setReceiverId(messageDTO.getReceiverId());
        message.setOrderId(messageDTO.getOrderId());
        message.setContent(messageDTO.getContent());
        message.setType(messageDTO.getType());
        message.setIsRead(0); // 默认未读
        
        messageMapper.insert(message);
        log.info("发送消息成功，发送者ID: {}, 接收者ID: {}, 内容: {}", 
                message.getSenderId(), message.getReceiverId(), message.getContent());
        
        return message;
    }
    
    /**
     * 查询消息列表
     *
     * @param queryDTO 查询条件
     * @return 消息列表
     */
    @Override
    public IPage<MessageVO> queryMessageList(MessageQueryDTO queryDTO) {
        Page<MessageVO> page = new Page<>(queryDTO.getPage(), queryDTO.getPageSize());
        return messageMapper.selectMessageList(page, 
                queryDTO.getSenderId(), 
                queryDTO.getReceiverId(), 
                queryDTO.getOrderId());
    }
    
    /**
     * 查询未读消息数量
     *
     * @param receiverId 接收者ID
     * @return 未读消息数量
     */
    @Override
    public Integer getUnreadCount(Long receiverId) {
        return messageMapper.selectUnreadCount(receiverId);
    }
    
    /**
     * 标记消息为已读
     *
     * @param messageId 消息ID
     * @param receiverId 接收者ID
     * @return 是否成功
     */
    @Override
    public Boolean markAsRead(Long messageId, Long receiverId) {
        int result = messageMapper.markAsRead(messageId, receiverId);
        return result > 0;
    }
    
    /**
     * 批量标记消息为已读
     *
     * @param receiverId 接收者ID
     * @param senderId 发送者ID
     * @return 是否成功
     */
    @Override
    public Boolean markBatchAsRead(Long receiverId, Long senderId) {
        int result = messageMapper.markBatchAsRead(receiverId, senderId);
        return result > 0;
    }
    
    /**
     * 获取聊天历史记录
     *
     * @param userId 当前用户ID
     * @param contactId 联系人ID
     * @param queryDTO 查询条件
     * @return 聊天记录
     */
    @Override
    public IPage<MessageVO> getChatHistory(Long userId, Long contactId, MessageQueryDTO queryDTO) {
        Page<MessageVO> page = new Page<>(queryDTO.getPage(), queryDTO.getPageSize());
        return messageMapper.selectChatHistory(page, userId, contactId);
    }
    
    /**
     * 保存聊天消息到数据库
     *
     * @param chatMessage 聊天消息
     * @return 保存的消息实体
     */
    @Override
    public Message saveChatMessage(ChatMessage chatMessage) {
        Message message = new Message();
        message.setSenderId(chatMessage.getSenderId());
        message.setReceiverId(chatMessage.getReceiverId());
        message.setOrderId(chatMessage.getOrderId());
        message.setContent(chatMessage.getContent());
        message.setType(chatMessage.getContentType());
        message.setIsRead(0); // 默认未读
        
        messageMapper.insert(message);
        log.info("保存聊天消息成功，发送者ID: {}, 接收者ID: {}, 内容: {}", 
                message.getSenderId(), message.getReceiverId(), message.getContent());
        
        return message;
    }
}