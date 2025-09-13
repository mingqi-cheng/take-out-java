-- 消息表
CREATE TABLE IF NOT EXISTS `messages` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
    `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '订单ID',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `type` TINYINT NOT NULL DEFAULT '1' COMMENT '消息类型（1: 文本消息, 2: 图片消息, 3: 文件消息）',
    `is_read` TINYINT NOT NULL DEFAULT '0' COMMENT '是否已读（0: 未读, 1: 已读）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_receiver_id` (`receiver_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';