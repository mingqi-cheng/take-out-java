-- 为购物车表添加商家名字字段
ALTER TABLE `cart_items` 
ADD COLUMN `merchant_name` varchar(100) DEFAULT NULL COMMENT '商家名称' AFTER `merchant_id`;