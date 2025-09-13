-- ========================================
-- 外卖服务系统数据库表结构 SQL 脚本
-- ========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `take-out` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `take-out`;

-- ========================================
-- 1. 用户表 (users)
-- ========================================
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar_url` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `gender` tinyint DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `role` tinyint NOT NULL DEFAULT 1 COMMENT '角色: 1-顾客 2-商家 3-管理员',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
  `last_login_at` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_role_status` (`role`, `status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ========================================
-- 2. 用户地址表 (user_addresses)
-- ========================================
DROP TABLE IF EXISTS `user_addresses`;
CREATE TABLE `user_addresses` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `name` varchar(50) NOT NULL COMMENT '收货人姓名',
  `phone` varchar(20) NOT NULL COMMENT '联系电话',
  `province` varchar(50) NOT NULL COMMENT '省份',
  `city` varchar(50) NOT NULL COMMENT '城市',
  `district` varchar(50) NOT NULL COMMENT '区县',
  `detail` varchar(255) NOT NULL COMMENT '详细地址',
  `latitude` decimal(10, 7) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10, 7) DEFAULT NULL COMMENT '经度',
  `is_default` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否默认地址: 0-否 1-是',
  `tag` varchar(20) DEFAULT NULL COMMENT '地址标签: 家、公司等',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_user_default` (`user_id`, `is_default`),
  CONSTRAINT `fk_address_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户地址表';

-- ========================================
-- 3. 商家表 (merchants)
-- ========================================
DROP TABLE IF EXISTS `merchants`;
CREATE TABLE `merchants` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商家ID',
  `user_id` bigint DEFAULT NULL COMMENT '关联用户ID',
  `name` varchar(100) NOT NULL COMMENT '商家名称',
  `description` text COMMENT '商家描述',
  `logo_url` varchar(255) DEFAULT NULL COMMENT '商家Logo URL',
  `cover_url` varchar(255) DEFAULT NULL COMMENT '封面图片URL',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) DEFAULT NULL COMMENT '商家地址',
  `latitude` decimal(10, 7) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10, 7) DEFAULT NULL COMMENT '经度',
  `business_hours` varchar(100) DEFAULT NULL COMMENT '营业时间',
  `delivery_fee` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '配送费',
  `min_order_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '起送金额',
  `avg_delivery_time` int DEFAULT 30 COMMENT '平均配送时间(分钟)',
  `rating` decimal(3, 2) NOT NULL DEFAULT 0.00 COMMENT '评分(0.00-5.00)',
  `sales_volume` int NOT NULL DEFAULT 0 COMMENT '销量',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 0-停业 1-营业',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_name` (`name`),
  KEY `idx_status_rating` (`status`, `rating` DESC),
  KEY `idx_location` (`latitude`, `longitude`),
  KEY `idx_created_at` (`created_at`),
  CONSTRAINT `fk_merchant_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家表';

-- ========================================
-- 4. 菜品分类表 (dish_categories)
-- ========================================
DROP TABLE IF EXISTS `dish_categories`;
CREATE TABLE `dish_categories` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `description` varchar(255) DEFAULT NULL COMMENT '分类描述',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序顺序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_name` (`merchant_id`, `name`),
  KEY `idx_merchant_status` (`merchant_id`, `status`),
  KEY `idx_sort_order` (`sort_order`),
  CONSTRAINT `fk_category_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchants` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜品分类表';

-- ========================================
-- 5. 菜品表 (dishes)
-- ========================================
DROP TABLE IF EXISTS `dishes`;
CREATE TABLE `dishes` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜品ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `name` varchar(100) NOT NULL COMMENT '菜品名称',
  `description` text COMMENT '菜品描述',
  `image_url` varchar(255) DEFAULT NULL COMMENT '菜品图片URL',
  `price` decimal(10, 2) NOT NULL COMMENT '价格',
  `original_price` decimal(10, 2) DEFAULT NULL COMMENT '原价',
  `unit` varchar(10) NOT NULL DEFAULT '份' COMMENT '单位',
  `stock` int NOT NULL DEFAULT -1 COMMENT '库存: -1表示无限',
  `sales_count` int NOT NULL DEFAULT 0 COMMENT '销量',
  `rating` decimal(3, 2) NOT NULL DEFAULT 0.00 COMMENT '评分(0.00-5.00)',
  `is_recommended` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否推荐: 0-否 1-是',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 0-下架 1-上架',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序顺序',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_merchant_category` (`merchant_id`, `category_id`),
  KEY `idx_merchant_status` (`merchant_id`, `status`),
  KEY `idx_name` (`name`),
  KEY `idx_price` (`price`),
  KEY `idx_sales_count` (`sales_count` DESC),
  KEY `idx_rating` (`rating` DESC),
  KEY `idx_recommended` (`is_recommended`, `status`),
  KEY `idx_sort_order` (`sort_order`),
  CONSTRAINT `fk_dish_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchants` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_dish_category_id` FOREIGN KEY (`category_id`) REFERENCES `dish_categories` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜品表';

-- ========================================
-- 6. 订单表 (orders)
-- ========================================
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `merchant_name` varchar(100) NOT NULL COMMENT '商家名称',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '订单总金额',
  `delivery_fee` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '配送费',
  `discount_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  `actual_amount` decimal(10, 2) NOT NULL COMMENT '实付金额',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '订单状态: 1-待付款 2-待接单 3-已接单 4-配送中 5-已完成 6-已取消',
  `payment_status` tinyint NOT NULL DEFAULT 0 COMMENT '支付状态: 0-未支付 1-已支付 2-已退款',
  `payment_method` varchar(20) DEFAULT NULL COMMENT '支付方式: ALIPAY-支付宝 WECHAT-微信 BALANCE-余额',
  `delivery_address` varchar(500) NOT NULL COMMENT '配送地址',
  `delivery_phone` varchar(20) NOT NULL COMMENT '收货电话',
  `delivery_name` varchar(50) NOT NULL COMMENT '收货人姓名',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名（下单用户的真实姓名）',
  `remark` varchar(255) DEFAULT NULL COMMENT '订单备注',
  `estimated_delivery_time` datetime DEFAULT NULL COMMENT '预计送达时间',
  `actual_delivery_time` datetime DEFAULT NULL COMMENT '实际送达时间',
  `reject_reason` varchar(255) DEFAULT NULL COMMENT '拒单原因',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '取消原因',
  `paid_at` datetime DEFAULT NULL COMMENT '支付时间',
  `accepted_at` datetime DEFAULT NULL COMMENT '接单时间',
  `delivered_at` datetime DEFAULT NULL COMMENT '开始配送时间',
  `completed_at` datetime DEFAULT NULL COMMENT '完成时间',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_status` (`status`),
  KEY `idx_payment_status` (`payment_status`),
  KEY `idx_user_status` (`user_id`, `status`),
  KEY `idx_merchant_status` (`merchant_id`, `status`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_username` (`username`),
  CONSTRAINT `fk_order_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_order_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchants` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ========================================
-- 7. 订单详情表 (order_items)
-- ========================================
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE `order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单详情ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `dish_name` varchar(100) NOT NULL COMMENT '菜品名称',
  `dish_image` varchar(255) DEFAULT NULL COMMENT '菜品图片URL',
  `price` decimal(10, 2) NOT NULL COMMENT '单价',
  `quantity` int NOT NULL COMMENT '数量',
  `subtotal` decimal(10, 2) NOT NULL COMMENT '小计金额',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_dish_id` (`dish_id`),
  CONSTRAINT `fk_order_item_order_id` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_order_item_dish_id` FOREIGN KEY (`dish_id`) REFERENCES `dishes` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单详情表';

-- ========================================
-- 8. 购物车表 (cart_items)
-- ========================================
DROP TABLE IF EXISTS `cart_items`;
CREATE TABLE `cart_items` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `dish_id` bigint NOT NULL COMMENT '菜品ID',
  `dish_name` varchar(100) NOT NULL COMMENT '菜品名称',
  `dish_image` varchar(255) DEFAULT NULL COMMENT '菜品图片URL',
  `price` decimal(10, 2) NOT NULL COMMENT '单价',
  `quantity` int NOT NULL COMMENT '数量',
  `subtotal` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '小计金额',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_dish_id` (`dish_id`),
  KEY `idx_user_merchant` (`user_id`, `merchant_id`),
  CONSTRAINT `fk_cart_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cart_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchants` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cart_dish_id` FOREIGN KEY (`dish_id`) REFERENCES `dishes` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- ========================================
-- 插入初始数据
-- ========================================

-- 插入系统管理员用户
INSERT INTO `users` (`username`, `password`, `phone`, `email`, `nickname`, `role`, `status`) VALUES
('admin', '123456', '13800000000', 'admin@takeaway.com', '系统管理员', 3, 1);

-- 插入测试用户
INSERT INTO `users` (`username`, `password`, `phone`, `email`, `nickname`, `role`, `status`) VALUES
('testuser', '123456', '13800138001', 'test@example.com', '测试用户', 1, 1),
('merchant1', '123456', '13800138002', 'merchant1@example.com', '商家用户1', 2, 1),
('merchant2', '123456', '13800138003', 'merchant2@example.com', '商家用户2', 2, 1);

-- 插入测试用户地址
INSERT INTO `user_addresses` (`user_id`, `name`, `phone`, `province`, `city`, `district`, `detail`, `latitude`, `longitude`, `is_default`, `tag`) VALUES
(2, '张三', '13800138001', '湖南省', '长沙市', '天心区', '五一广场123号', 28.1234567, 112.9876543, 1, '家'),
(2, '张三', '13800138001', '湖南省', '长沙市', '雨花区', '劳动路456号', 28.1111111, 112.9999999, 0, '公司');

-- 插入测试商家
INSERT INTO `merchants` (`user_id`, `name`, `description`, `phone`, `address`, `latitude`, `longitude`, `business_hours`, `delivery_fee`, `min_order_amount`, `avg_delivery_time`, `rating`, `sales_volume`, `status`) VALUES
(3, '张记小炒', '正宗湘菜馆，味道地道，价格实惠', '0731-12345678', '长沙市天心区解放路100号', 28.1234567, 112.9876543, '09:00-22:00', 5.00, 20.00, 30, 4.50, 1200, 1),
(4, '李氏烧烤', '深夜烧烤，夜宵首选', '0731-87654321', '长沙市芙蓉区韶山路200号', 28.2222222, 112.8888888, '18:00-02:00', 3.00, 15.00, 25, 4.20, 800, 1);

-- 插入菜品分类
INSERT INTO `dish_categories` (`merchant_id`, `name`, `description`, `sort_order`, `status`) VALUES
(1, '热销菜品', '店内最受欢迎的菜品', 1, 1),
(1, '招牌菜', '店家招牌特色菜', 2, 1),
(1, '家常小炒', '经典家常菜', 3, 1),
(1, '汤品', '各种汤品', 4, 1),
(2, '烤肉类', '各种烤肉', 1, 1),
(2, '烤蔬菜', '烤制蔬菜', 2, 1),
(2, '海鲜烧烤', '新鲜海鲜烧烤', 3, 1);

-- 插入菜品
INSERT INTO `dishes` (`merchant_id`, `category_id`, `name`, `description`, `price`, `original_price`, `unit`, `stock`, `sales_count`, `rating`, `is_recommended`, `status`, `sort_order`) VALUES
-- 张记小炒菜品
(1, 1, '宫保鸡丁', '经典川菜，鸡肉嫩滑，花生香脆', 28.00, 32.00, '份', -1, 520, 4.60, 1, 1, 1),
(1, 1, '麻婆豆腐', '四川传统名菜，麻辣鲜香', 18.00, 22.00, '份', -1, 430, 4.40, 1, 1, 2),
(1, 2, '红烧肉', '店家招牌菜，肥而不腻', 38.00, 42.00, '份', -1, 380, 4.70, 1, 1, 1),
(1, 2, '水煮鱼', '鲜嫩鱼肉，麻辣过瘾', 58.00, 68.00, '份', -1, 290, 4.50, 1, 1, 2),
(1, 3, '青椒土豆丝', '清爽家常菜', 12.00, 15.00, '份', -1, 180, 4.20, 0, 1, 1),
(1, 3, '西红柿鸡蛋', '经典搭配', 15.00, 18.00, '份', -1, 220, 4.30, 0, 1, 2),
(1, 4, '紫菜蛋花汤', '清淡汤品', 8.00, 10.00, '份', -1, 150, 4.10, 0, 1, 1),

-- 李氏烧烤菜品
(2, 5, '烤羊肉串', '新疆风味，香嫩可口', 3.00, NULL, '串', -1, 680, 4.70, 1, 1, 1),
(2, 5, '烤牛肉串', '精选牛肉，口感极佳', 4.00, NULL, '串', -1, 520, 4.60, 1, 1, 2),
(2, 5, '烤鸡翅', '外焦内嫩，香气扑鼻', 6.00, NULL, '个', -1, 450, 4.50, 1, 1, 3),
(2, 6, '烤韭菜', '新鲜韭菜，清香美味', 2.00, NULL, '把', -1, 380, 4.20, 0, 1, 1),
(2, 6, '烤茄子', '软糯香甜', 8.00, NULL, '份', -1, 280, 4.30, 0, 1, 2),
(2, 7, '烤扇贝', '新鲜扇贝，蒜蓉烤制', 12.00, NULL, '个', -1, 320, 4.80, 1, 1, 1);

-- ========================================
-- 创建视图和触发器
-- ========================================

-- 创建商家统计视图
CREATE OR REPLACE VIEW `merchant_stats` AS
SELECT 
    m.id,
    m.name,
    m.rating,
    m.sales_volume,
    COUNT(DISTINCT d.id) as dish_count,
    COUNT(DISTINCT o.id) as order_count,
    COALESCE(SUM(CASE WHEN o.status = 5 THEN o.actual_amount ELSE 0 END), 0) as total_revenue
FROM merchants m
LEFT JOIN dishes d ON m.id = d.merchant_id AND d.status = 1
LEFT JOIN orders o ON m.id = o.merchant_id AND o.status IN (2,3,4,5)
WHERE m.status = 1
GROUP BY m.id, m.name, m.rating, m.sales_volume;

-- 创建用户订单统计视图
CREATE OR REPLACE VIEW `user_order_stats` AS
SELECT 
    u.id,
    u.username,
    u.nickname,
    COUNT(o.id) as order_count,
    COALESCE(SUM(CASE WHEN o.status = 5 THEN o.actual_amount ELSE 0 END), 0) as total_spent,
    MAX(o.created_at) as last_order_time
FROM users u
LEFT JOIN orders o ON u.id = o.user_id
WHERE u.status = 1
GROUP BY u.id, u.username, u.nickname;

-- ========================================
-- 数据库表结构完成
-- ========================================

/*
表结构说明：

1. users - 用户表
   - 支持用户名、手机号、邮箱唯一性约束
   - 包含角色和状态管理
   - 记录最后登录时间

2. user_addresses - 用户地址表
   - 支持多地址管理
   - 包含地理位置信息
   - 支持默认地址设置

3. merchants - 商家表
   - 关联用户表（商家也是用户）
   - 包含地理位置和营业信息
   - 支持评分和销量统计

4. dish_categories - 菜品分类表
   - 属于特定商家
   - 支持排序和状态管理

5. dishes - 菜品表
   - 关联商家和分类
   - 包含价格、库存、销量等信息
   - 支持推荐和状态管理

6. orders - 订单表
   - 完整的订单流程状态管理
   - 支付状态和配送信息
   - 包含各种时间节点记录

7. order_items - 订单详情表
   - 订单中的具体菜品信息
   - 保存下单时的价格快照

8. cart_items - 购物车表
   - 用户购物车信息
   - 关联用户、商家和菜品
   - 支持数量和价格管理

索引设计：
- 主键自增ID
- 唯一性约束（用户名、手机号、邮箱、订单号）
- 外键约束保证数据完整性
- 查询性能优化索引（状态、时间、地理位置等）

初始数据：
- 系统管理员账号
- 测试用户和商家账号
- 示例地址、商家、分类和菜品数据

视图：
- merchant_stats: 商家统计信息
- user_order_stats: 用户订单统计信息
*/