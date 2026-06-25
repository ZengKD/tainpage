USE campus_errand;

INSERT INTO school (school_id, school_name, campus_name, school_address, status) VALUES
(1, 'Sunshine University', 'Main Campus', '100 Sunshine Road, Haidian District, Beijing', 1),
(2, 'Star Academy', 'Headquarters', '50 Star Avenue, Pudong District, Shanghai', 1),
(3, 'Mingde University', 'Guangzhou Campus', '88 Mingde Road, Tianhe District, Guangzhou', 1);

INSERT INTO sys_dict (dict_id, dict_type, dict_code, dict_name, sort, remark) VALUES
(1, 'order_type', '1', 'Food Delivery', 1, ''),
(2, 'order_type', '2', 'Express Pickup', 2, ''),
(3, 'order_type', '3', 'Shopping Service', 3, ''),
(4, 'pay_type', '1', 'WeChat Pay', 1, ''),
(5, 'pay_type', '2', 'Alipay', 2, ''),
(6, 'pay_type', '3', 'Wallet Pay', 3, '');

INSERT INTO user (user_id, username, login_name, password_hash, phone, school_id, role, avatar, credit_score, account_status, register_time, is_deleted) VALUES
(1, 'Zhang San', 'zhangsan', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '13800138001', 1, 1, 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhangsan', 100, 1, NOW(), 0),
(2, 'Li Si', 'lisi', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '13800138002', 1, 1, 'https://api.dicebear.com/7.x/avataaars/svg?seed=lisi', 100, 1, NOW(), 0),
(3, 'Wang Wu', 'wangwu', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '13800138003', 1, 1, 'https://api.dicebear.com/7.x/avataaars/svg?seed=wangwu', 100, 1, NOW(), 0),
(4, 'Zhao Liu', 'zhaoliu', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '13800138004', 2, 1, 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhaoliu', 100, 1, NOW(), 0),
(5, 'Qian Qi', 'qianqi', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '13800138005', 2, 1, 'https://api.dicebear.com/7.x/avataaars/svg?seed=qianqi', 100, 1, NOW(), 0);

INSERT INTO user_wallet (wallet_id, user_id, balance, frozen_amount, total_recharge, total_consume) VALUES
(1, 1, 100.00, 0.00, 100.00, 0.00),
(2, 2, 200.00, 0.00, 200.00, 0.00),
(3, 3, 50.00, 0.00, 50.00, 0.00),
(4, 4, 150.00, 0.00, 150.00, 0.00),
(5, 5, 300.00, 0.00, 300.00, 0.00);

INSERT INTO user_address (address_id, user_id, address_type, `收货地址`, detail_address, contact_phone, is_default, remark) VALUES
(1, 1, 1, 'Sunshine University Dormitory', 'Building 3, Room 502', '13800138001', 1, 'Dormitory'),
(2, 1, 2, 'Sunshine University West Gate', 'Cabinet A-12', '13800138001', 0, 'Pickup Point'),
(3, 2, 1, 'Sunshine University Staff Housing', 'Building 2, Room 301', '13800138002', 1, 'Dormitory'),
(4, 2, 2, 'Sunshine University South Gate', 'Cainiao Station', '13800138002', 0, 'Express'),
(5, 3, 1, 'Sunshine University Graduate Dorm', 'Building 5, Room 101', '13800138003', 1, 'Dormitory'),
(6, 3, 2, 'Sunshine University Canteen', 'Second Canteen', '13800138003', 0, 'Pickup'),
(7, 4, 1, 'Star Academy Dormitory', 'Building 1, Room 203', '13800138004', 1, 'Dormitory'),
(8, 4, 2, 'Star Academy North Gate', 'Express Cabinet', '13800138004', 0, 'Pickup'),
(9, 5, 1, 'Star Academy Teaching Building', 'Building A, Room 305', '13800138005', 1, 'Classroom'),
(10, 5, 2, 'Star Academy Supermarket', 'Entrance', '13800138005', 0, 'Pickup');

INSERT INTO order_info (order_id, order_type, order_status, pay_status, pay_type, reward_amount, tip_amount, service_fee, actual_pay, order_remark, expect_delivery_time, publish_date, version, publisher_id, `收货地址ID`, `跑腿地址ID`) VALUES
(1, 1, 1, 2, 3, 5.00, 1.00, 0.50, 6.50, 'Please help pick up milk tea', DATE_ADD(NOW(), INTERVAL 30 MINUTE), NOW(), 1, 1, 1, 2),
(2, 2, 2, 2, 3, 3.00, 0.00, 0.30, 3.30, 'Pick up express SF1234567890', DATE_ADD(NOW(), INTERVAL 60 MINUTE), NOW(), 1, 2, 3, 4),
(3, 1, 3, 2, 3, 6.00, 2.00, 0.60, 8.60, 'Help pick up fried chicken', DATE_ADD(NOW(), INTERVAL 20 MINUTE), NOW(), 1, 3, 5, 6),
(4, 3, 4, 2, 3, 10.00, 0.00, 1.00, 11.00, 'Buy two bottles of cola', DATE_ADD(NOW(), INTERVAL 15 MINUTE), NOW(), 1, 4, 7, 8),
(5, 1, 5, 2, 3, 4.00, 0.00, 0.40, 4.40, 'Pick up delivery', DATE_ADD(NOW(), INTERVAL -30 MINUTE), NOW(), 1, 5, 9, 10),
(6, 2, 1, 2, 3, 5.00, 0.50, 0.50, 6.00, 'Pick up JD express', DATE_ADD(NOW(), INTERVAL 45 MINUTE), NOW(), 1, 1, 1, 4),
(7, 3, 1, 2, 3, 8.00, 1.00, 0.80, 9.80, 'Help buy breakfast', DATE_ADD(NOW(), INTERVAL 30 MINUTE), NOW(), 1, 2, 3, 6),
(8, 1, 2, 2, 3, 7.00, 1.50, 0.70, 9.20, 'Pick up hot pot', DATE_ADD(NOW(), INTERVAL 40 MINUTE), NOW(), 1, 3, 5, 2);

INSERT INTO order_accept (accept_id, order_id, runner_id, accept_status, is_selected, accept_time, pickup_time, delivery_time) VALUES
(1, 1, 2, 1, 0, NOW(), NULL, NULL),
(2, 1, 3, 1, 0, NOW(), NULL, NULL),
(3, 2, 4, 1, 1, NOW(), NOW(), NULL),
(4, 3, 5, 1, 1, NOW(), NOW(), NULL),
(5, 4, 2, 1, 1, NOW(), NOW(), NOW()),
(6, 5, 3, 1, 1, DATE_SUB(NOW(), INTERVAL 45 MINUTE), DATE_SUB(NOW(), INTERVAL 35 MINUTE), DATE_SUB(NOW(), INTERVAL 25 MINUTE)),
(7, 6, 4, 1, 0, NOW(), NULL, NULL),
(8, 7, 5, 1, 0, NOW(), NULL, NULL),
(9, 8, 2, 1, 1, NOW(), NULL, NULL);

INSERT INTO order_msg (msg_id, msg_type, msg_content, msg_img, is_read, send_time, order_id, sender_id, receiver_id) VALUES
(1, 1, 'Hello, I can help you pick up', NULL, 0, NOW(), 1, 2, 1),
(2, 1, 'OK, please hurry up, thanks', NULL, 0, NOW(), 1, 1, 2),
(3, 1, 'Picked up, delivering now', NULL, 0, NOW(), 2, 4, 2),
(4, 1, 'Picked up, arriving in 5 mins', NULL, 0, NOW(), 3, 5, 3),
(5, 1, 'Delivered to your door', NULL, 0, NOW(), 4, 2, 4);

INSERT INTO order_evaluate (evaluate_id, order_id, commentator_id, runner_id, star_rating, comment_content, evaluate_images, is_anonymous, comment_date, reply_content, reply_time, status) VALUES
(1, 5, 5, 3, 5, 'Runner was on time, good service', NULL, 0, DATE_SUB(NOW(), INTERVAL 20 MINUTE), 'Thanks for your review', DATE_SUB(NOW(), INTERVAL 18 MINUTE), 1),
(2, 4, 4, 2, 4, 'Delivered quickly, food a bit cold', NULL, 0, DATE_SUB(NOW(), INTERVAL 5 MINUTE), 'Will keep warm next time', DATE_SUB(NOW(), INTERVAL 3 MINUTE), 1);

INSERT INTO fund_flow (flow_id, user_id, order_id, flow_type, amount, before_balance, after_balance, remark) VALUES
(1, 1, NULL, 1, 100.00, 0.00, 100.00, 'WeChat recharge'),
(2, 1, 1, 2, -6.50, 100.00, 93.50, 'Pay order reward'),
(3, 1, 6, 2, -6.00, 93.50, 87.50, 'Pay order reward'),
(4, 2, NULL, 1, 200.00, 0.00, 200.00, 'Alipay recharge'),
(5, 2, NULL, 5, 6.50, 200.00, 206.50, 'Runner income'),
(6, 3, NULL, 1, 50.00, 0.00, 50.00, 'WeChat recharge'),
(7, 5, NULL, 5, 4.00, 300.00, 304.00, 'Runner income'),
(8, 4, NULL, 1, 150.00, 0.00, 150.00, 'WeChat recharge'),
(9, 4, 4, 2, -11.00, 150.00, 139.00, 'Pay order reward'),
(10, 5, NULL, 1, 300.00, 0.00, 300.00, 'Alipay recharge');

INSERT INTO sys_notice (notice_id, user_id, notice_type, title, content, is_read, create_time) VALUES
(1, 1, 2, 'New Feature', 'Map navigation is now available', 0, NOW()),
(2, 1, 2, 'Balance Reminder', 'Balance less than 10 yuan', 0, DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(3, 2, 1, 'Order Completed', 'Your order has been completed', 1, DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
(4, 3, 2, 'System Notice', 'Service fee discount this week', 0, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(5, 4, 1, 'New Message', 'You have a new order message', 0, NOW()),
(6, 5, 1, 'Review Alert', 'You received a new review', 0, DATE_SUB(NOW(), INTERVAL 15 MINUTE));

INSERT INTO report (report_id, reporter_id, target_type, target_id, report_reason, handle_status) VALUES
(1, 1, 2, 3, 'Runner bad attitude', 2),
(2, 2, 2, 5, 'Runner delivered late', 1);