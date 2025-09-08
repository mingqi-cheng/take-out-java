-- 为orders表添加username字段
ALTER TABLE orders 
ADD COLUMN username VARCHAR(50) DEFAULT NULL COMMENT '用户名（下单用户的真实姓名）' AFTER delivery_name;

-- 添加索引以提高查询性能
ALTER TABLE orders 
ADD INDEX idx_username (username);