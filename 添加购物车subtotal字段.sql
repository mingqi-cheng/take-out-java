-- 为购物车表添加subtotal字段
ALTER TABLE cart_items 
ADD COLUMN subtotal DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '小计金额' AFTER quantity;