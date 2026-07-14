-- 测试用户
INSERT INTO users (id, username, password, role, phone, avatar, status, create_time, update_time) VALUES
(1, 'seller1', '123456', 'SELLER', '13800001111', NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'buyer1', '123456', 'BUYER', '13800002222', NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 测试商品 (8个)
INSERT INTO products (id, seller_id, title, description, price, original_price, category, cover_image, status, stock, flash_sale, flash_start_time, flash_end_time, view_count, create_time, update_time) VALUES
(1, 1, 'iPhone 13 Pro 128G 95新', '自用iPhone 13 Pro，128G，远峰蓝，无拆修，电池健康度92%', 4599.00, 7999.00, '手机', NULL, 'ON_SALE', 1, 0, NULL, NULL, 156, '2024-01-10 10:00:00', '2024-01-10 10:00:00'),
(2, 1, 'MacBook Air M2 256G', '2023款MacBook Air M2芯片，星光色，256G，配件齐全', 6800.00, 9499.00, '电脑', NULL, 'ON_SALE', 1, 0, NULL, NULL, 230, '2024-01-12 14:30:00', '2024-01-12 14:30:00'),
(3, 1, '深入理解Java虚拟机 第三版', '技术书籍，9成新，无笔记无标注', 35.00, 99.00, '书籍', NULL, 'ON_SALE', 5, 0, NULL, NULL, 89, '2024-01-15 09:00:00', '2024-01-15 09:00:00'),
(4, 1, '优衣库羽绒服 男款L码', '穿过两次，洗过一次，非常保暖，99新', 299.00, 599.00, '服饰', NULL, 'ON_SALE', 2, 0, NULL, NULL, 67, '2024-01-18 16:00:00', '2024-01-18 16:00:00'),
(5, 1, 'AirPods Pro 2代 已激活', '已使用半年，降噪效果一流，配件齐全', 899.00, 1799.00, '数码', NULL, 'ON_SALE', 1, 1, '2024-02-01 00:00:00', '2024-02-03 23:59:59', 312, '2024-01-20 11:00:00', '2024-01-20 11:00:00'),
(6, 1, '小米扫地机器人 T1 Pro', '用了三个月，功能完好，原装配件都在', 599.00, 1499.00, '家电', NULL, 'ON_SALE', 1, 0, NULL, NULL, 45, '2024-01-22 08:30:00', '2024-01-22 08:30:00'),
(7, 1, 'iPad Air 5 WiFi 64G 紫色', '自用iPad Air 5，紫色64G，贴膜带壳，98新', 2800.00, 4799.00, '数码', NULL, 'OFF_SALE', 1, 1, '2024-02-05 10:00:00', '2024-02-07 22:00:00', 178, '2024-01-25 13:00:00', '2024-01-28 10:00:00'),
(8, 1, '机械键盘 Cherry红轴', 'Cherry红轴87键机械键盘，手感好，办公室转让', 189.00, 399.00, '数码', NULL, 'DELETED', 0, 0, NULL, NULL, 23, '2024-01-08 15:00:00', '2024-01-30 09:00:00');

-- 测试收藏
INSERT INTO favorites (id, user_id, product_id, create_time) VALUES
(1, 2, 1, '2024-01-15 12:00:00'),
(2, 2, 5, '2024-01-21 10:30:00');

-- 测试订单
INSERT INTO orders (id, order_no, buyer_id, product_id, product_title, product_price, quantity, total_amount, status, pay_time, create_time, update_time) VALUES
(1, 'ORD20240120001', 2, 3, '深入理解Java虚拟机 第三版', 35.00, 1, 35.00, 'COMPLETED', '2024-01-20 14:05:00', '2024-01-20 14:00:00', '2024-01-20 14:05:00'),
(2, 'ORD20240125001', 2, 5, 'AirPods Pro 2代 已激活', 899.00, 1, 899.00, 'PAID', '2024-01-25 09:30:00', '2024-01-25 09:25:00', '2024-01-25 09:30:00'),
(3, 'ORD20240128001', 2, 2, 'MacBook Air M2 256G', 6800.00, 1, 6800.00, 'PENDING', NULL, '2024-01-28 20:00:00', '2024-01-28 20:00:00');
