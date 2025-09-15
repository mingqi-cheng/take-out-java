package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.entity.Message;
import com.cmq.vo.MessageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 消息Mapper接口
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {
    
    /**
     * 查询消息列表
     *
     * @param page 分页对象
     * @param senderId 发送者ID
     * @param receiverId 接收者ID
     * @param orderId 订单ID
     * @return 消息列表
     */
    IPage<MessageVO> selectMessageList(Page<MessageVO> page, 
                                      @Param("senderId") Long senderId, 
                                      @Param("receiverId") Long receiverId, 
                                      @Param("orderId") Long orderId);
    
    /**
     * 查询未读消息数量
     *
     * @param receiverId 接收者ID
     * @return 未读消息数量
     */
    Integer selectUnreadCount(@Param("receiverId") Long receiverId);
    
    /**
     * 标记消息为已读
     *
     * @param messageId 消息ID
     * @param receiverId 接收者ID
     * @return 更新记录数
     */
    Integer markAsRead(@Param("messageId") Long messageId, @Param("receiverId") Long receiverId);
    
    /**
     * 批量标记消息为已读
     *
     * @param receiverId 接收者ID
     * @param senderId 发送者ID
     * @return 更新记录数
     */
    Integer markBatchAsRead(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);
    
    /**
     * 查询两个用户之间的聊天记录
     *
     * @param page 分页对象
     * @param userId 用户ID
     * @param contactId 联系人ID
     * @return 聊天记录
     */
    IPage<MessageVO> selectChatHistory(Page<MessageVO> page,
                                      @Param("userId") Long userId,
                                      @Param("contactId") Long contactId);
}