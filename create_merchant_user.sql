-- 创建商家用户
INSERT INTO `users` (`username`, `password`, `phone`, `email`, `nickname`, `role`, `status`) VALUES
('merchant001', '$2a$10$rOz9ON5g9kFCsW054a6C5.lBxDH.2w7OkHjWZ55a8G5zF5.0d4F8O', '13800138888', 'merchant001@example.com', '商家用户001', 2, 1);

-- 创建对应的商家信息
INSERT INTO `merchants` (`user_id`, `name`, `description`, `phone`, `address`, `latitude`, `longitude`, `business_hours`, `delivery_fee`, `min_order_amount`, `avg_delivery_time`, `rating`, `sales_volume`, `status`) VALUES
(LAST_INSERT_ID(), '测试商家', '这是一个测试商家', '13800138888', '测试地址', 28.1234567, 112.9876543, '09:00-22:00', 5.00, 20.00, 30, 4.50, 0, 1);