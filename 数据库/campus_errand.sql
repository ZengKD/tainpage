-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_errand DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE campus_errand;


-- 1. 数据字典表（统一管理系统枚举状态）
DROP TABLE IF EXISTS sys_dict;
CREATE TABLE sys_dict (
    dict_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '字典主键',
    dict_type VARCHAR(50) NOT NULL COMMENT '字典类型(订单状态/支付状态等)',
    dict_code VARCHAR(50) NOT NULL COMMENT '字典编码',
    dict_name VARCHAR(100) NOT NULL COMMENT '字典名称',
    sort INT DEFAULT 0 COMMENT '排序号',
    remark VARCHAR(255) DEFAULT '' COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    UNIQUE KEY uk_type_code (dict_type, dict_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统数据字典表';

-- 2. 学校表
DROP TABLE IF EXISTS school;
CREATE TABLE school (
    school_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学校ID',
    school_name VARCHAR(100) NOT NULL COMMENT '学校名称',
    campus_name VARCHAR(100) DEFAULT '' COMMENT '校区名称',
    school_address VARCHAR(255) NOT NULL COMMENT '学校地址',
    status TINYINT DEFAULT 1 COMMENT '1启用 2禁用',
    admin_id BIGINT DEFAULT NULL COMMENT '校园管理员ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    KEY idx_admin (admin_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学校校区表';

-- 3. 用户表
DROP TABLE IF EXISTS user;
CREATE TABLE user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户昵称',
    login_name VARCHAR(50) NOT NULL COMMENT '登录账号',
    password_hash VARCHAR(128) NOT NULL COMMENT '加密密码，禁止明文',
    wechat_openid VARCHAR(100) DEFAULT '' COMMENT '微信OpenID',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    avatar VARCHAR(255) DEFAULT '' COMMENT '头像地址',
    credit_score INT DEFAULT 100 COMMENT '诚信积分(初始100)',
    role TINYINT NOT NULL DEFAULT 1 COMMENT '1普通用户 2跑腿骑手 3校园代理 4管理员',
    account_status TINYINT DEFAULT 1 COMMENT '1正常 2封禁 3冻结',
    school_id BIGINT NOT NULL COMMENT '所属学校ID',
    register_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    UNIQUE KEY uk_login (login_name),
    UNIQUE KEY uk_phone (phone),
    KEY idx_school (school_id),
    CONSTRAINT fk_user_school FOREIGN KEY (school_id) REFERENCES school(school_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 4. 用户地址表
DROP TABLE IF EXISTS user_address;
CREATE TABLE user_address (
    address_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    address_type TINYINT NOT NULL COMMENT '1收货地址 2取餐地址',
   收货地址 VARCHAR(255) NOT NULL COMMENT '基础地址',
    detail_address VARCHAR(255) DEFAULT '' COMMENT '楼栋宿舍/商铺详细地址',
    contact_phone VARCHAR(20) DEFAULT '' COMMENT '联系电话(可选)',
    is_default TINYINT DEFAULT 0 COMMENT '0否 1默认地址',
    remark VARCHAR(200) DEFAULT '' COMMENT '地址备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    KEY idx_user (user_id),
    CONSTRAINT fk_addr_user FOREIGN KEY (user_id) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- 5. 用户钱包表
DROP TABLE IF EXISTS user_wallet;
CREATE TABLE user_wallet (
    wallet_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '钱包ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '可用余额',
    frozen_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '冻结金额',
    total_recharge DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计充值',
    total_consume DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计消费',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    UNIQUE KEY uk_user (user_id),
    CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户钱包表';

-- 6. 订单主表（核心业务表）
DROP TABLE IF EXISTS order_info;
CREATE TABLE order_info (
    order_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_type TINYINT NOT NULL COMMENT '1外卖取送 2代取快递 3代买商品',
    order_status TINYINT NOT NULL DEFAULT 1 COMMENT '1待接单 2已接单 3已取餐 4已送达 5已完成 6已取消 7已退款',
    pay_status TINYINT NOT NULL DEFAULT 1 COMMENT '1未付款 2已付款 3已退款 4付款失败',
    pay_type TINYINT DEFAULT 3 COMMENT '1微信 2支付宝 3账户余额',
    reward_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '跑腿基础赏金',
    tip_amount DECIMAL(10,2) DEFAULT 0 COMMENT '打赏金额',
    service_fee DECIMAL(10,2) DEFAULT 0 COMMENT '平台服务费',
    actual_pay DECIMAL(10,2) DEFAULT 0 COMMENT '用户实付总额',
    order_remark VARCHAR(500) DEFAULT '' COMMENT '订单需求备注',
    expect_delivery_time DATETIME NOT NULL COMMENT '期望送达时间',
    publish_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '订单发布时间',
    accept_time DATETIME DEFAULT NULL COMMENT '接单时间',
    pickup_time DATETIME DEFAULT NULL COMMENT '取餐/取件时间',
    delivery_time DATETIME DEFAULT NULL COMMENT '送达时间',
    complete_time DATETIME DEFAULT NULL COMMENT '订单完成时间',
    cancel_time DATETIME DEFAULT NULL COMMENT '取消时间',
    cancel_reason VARCHAR(500) DEFAULT '' COMMENT '取消原因',
    refund_time DATETIME DEFAULT NULL COMMENT '退款时间',
    refund_reason VARCHAR(500) DEFAULT '' COMMENT '退款原因',
    abnormal_flag TINYINT DEFAULT 0 COMMENT '0正常 1异常订单',
    version INT DEFAULT 1 COMMENT '乐观锁版本号(抢单并发控制)',
    publisher_id BIGINT NOT NULL COMMENT '发单人用户ID',
   收货地址ID BIGINT NOT NULL COMMENT '收货地址ID',
    跑腿地址ID BIGINT NOT NULL COMMENT '取餐/取件地址ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    KEY idx_publisher (publisher_id),
    KEY idx_status_time (order_status, publish_date),
    CONSTRAINT fk_order_publisher FOREIGN KEY (publisher_id) REFERENCES user(user_id),
    CONSTRAINT fk_order_recv_addr FOREIGN KEY (`收货地址ID`) REFERENCES user_address(address_id),
    CONSTRAINT fk_order_run_addr FOREIGN KEY (`跑腿地址ID`) REFERENCES user_address(address_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跑腿订单主表';

-- 7. 接单抢单表（支持多人抢单）
DROP TABLE IF EXISTS order_accept;
CREATE TABLE order_accept (
    accept_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '接单ID',
    order_id BIGINT NOT NULL COMMENT '关联订单ID',
    runner_id BIGINT NOT NULL COMMENT '骑手接单人ID',
    accept_status TINYINT DEFAULT 1 COMMENT '1待取件 2已取件 3已送达 4接单取消',
    is_selected TINYINT DEFAULT 0 COMMENT '0抢单未选中 1最终接单骑手',
    accept_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '抢单/接单时间',
    pickup_time DATETIME DEFAULT NULL COMMENT '实际取件时间',
    delivery_time DATETIME DEFAULT NULL COMMENT '实际送达时间',
    cancel_reason VARCHAR(500) DEFAULT '' COMMENT '接单取消原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    KEY idx_order (order_id),
    KEY idx_runner (runner_id),
    CONSTRAINT fk_accept_order FOREIGN KEY (order_id) REFERENCES order_info(order_id),
    CONSTRAINT fk_accept_runner FOREIGN KEY (runner_id) REFERENCES user(user_id),
    UNIQUE KEY uk_order_runner (order_id, runner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单抢单接单表';

-- 8. 订单消息沟通表（原交流表）
DROP TABLE IF EXISTS order_msg;
CREATE TABLE order_msg (
    msg_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    msg_type TINYINT NOT NULL COMMENT '1文本 2图片',
    msg_content VARCHAR(1000) DEFAULT '' COMMENT '消息文字内容',
    msg_img VARCHAR(1000) DEFAULT '' COMMENT '送达/参考图片',
    is_read TINYINT DEFAULT 0 COMMENT '0未读 1已读',
    send_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    order_id BIGINT NOT NULL COMMENT '关联订单ID',
    sender_id BIGINT NOT NULL COMMENT '发送人ID',
    receiver_id BIGINT NOT NULL COMMENT '接收人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    KEY idx_order (order_id),
    KEY idx_sender (sender_id),
    KEY idx_receiver (receiver_id),
    CONSTRAINT fk_msg_order FOREIGN KEY (order_id) REFERENCES order_info(order_id),
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES user(user_id),
    CONSTRAINT fk_msg_receiver FOREIGN KEY (receiver_id) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单沟通消息表';

-- 9. 订单评价表
DROP TABLE IF EXISTS order_evaluate;
CREATE TABLE order_evaluate (
    evaluate_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '关联订单ID',
    commentator_id BIGINT NOT NULL COMMENT '评价人ID(发单人)',
    runner_id BIGINT NOT NULL COMMENT '被评价骑手ID',
    star_rating TINYINT NOT NULL COMMENT '星级1-5星',
    comment_content VARCHAR(500) DEFAULT '' COMMENT '评价文字',
    evaluate_images VARCHAR(1000) DEFAULT '' COMMENT '评价图片',
    comment_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    is_anonymous TINYINT DEFAULT 0 COMMENT '0实名 1匿名',
    reply_content VARCHAR(500) DEFAULT '' COMMENT '骑手回复内容',
    reply_time DATETIME DEFAULT NULL COMMENT '骑手回复时间',
    status TINYINT DEFAULT 1 COMMENT '1正常展示 2隐藏 3待审核',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    UNIQUE KEY uk_order (order_id),
    KEY idx_runner (runner_id),
    CONSTRAINT fk_eva_order FOREIGN KEY (order_id) REFERENCES order_info(order_id),
    CONSTRAINT fk_eva_comment FOREIGN KEY (commentator_id) REFERENCES user(user_id),
    CONSTRAINT fk_eva_runner FOREIGN KEY (runner_id) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- 10. 资金流水表
DROP TABLE IF EXISTS fund_flow;
CREATE TABLE fund_flow (
    flow_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '流水ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    order_id BIGINT DEFAULT NULL COMMENT '关联订单ID',
    flow_type TINYINT NOT NULL COMMENT '1充值 2支付赏金 3打赏扣款 4退款 5骑手结算收入 6提现',
    amount DECIMAL(10,2) NOT NULL COMMENT '变动金额',
    before_balance DECIMAL(10,2) NOT NULL COMMENT '变动前余额',
    after_balance DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
    remark VARCHAR(255) DEFAULT '' COMMENT '流水备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    KEY idx_user (user_id),
    KEY idx_order (order_id),
    CONSTRAINT fk_flow_user FOREIGN KEY (user_id) REFERENCES user(user_id),
    CONSTRAINT fk_flow_order FOREIGN KEY (order_id) REFERENCES order_info(order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资金流水记录表';

-- 11. 系统通知表
DROP TABLE IF EXISTS sys_notice;
CREATE TABLE sys_notice (
    notice_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    notice_type TINYINT NOT NULL COMMENT '1订单通知 2系统公告 3违规提醒',
    title VARCHAR(100) NOT NULL COMMENT '通知标题',
    content VARCHAR(500) NOT NULL COMMENT '通知内容',
    is_read TINYINT DEFAULT 0 COMMENT '0未读 1已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    KEY idx_user (user_id),
    CONSTRAINT fk_notice_user FOREIGN KEY (user_id) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统站内通知表';

-- 12. 举报投诉表
DROP TABLE IF EXISTS report;
CREATE TABLE report (
    report_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '举报ID',
    reporter_id BIGINT NOT NULL COMMENT '举报人ID',
    target_type TINYINT NOT NULL COMMENT '1订单 2用户骑手 3评价',
    target_id BIGINT NOT NULL COMMENT '被举报对象ID',
    report_reason VARCHAR(500) NOT NULL COMMENT '举报原因',
    handle_status TINYINT DEFAULT 1 COMMENT '1待处理 2已处理 3驳回',
    handle_result VARCHAR(500) DEFAULT '' COMMENT '平台处理结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    KEY idx_reporter (reporter_id),
    CONSTRAINT fk_report_user FOREIGN KEY (reporter_id) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规举报表';

-- 13. 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    role_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_desc VARCHAR(200) DEFAULT '' COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '1启用 2禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- 14. 权限表
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    perm_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    perm_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    perm_code VARCHAR(100) NOT NULL COMMENT '权限标识',
    perm_type TINYINT NOT NULL COMMENT '1菜单 2按钮 3接口',
    url VARCHAR(255) DEFAULT '' COMMENT '访问地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限表';

-- 15. 角色权限关联表
DROP TABLE IF EXISTS sys_role_perm;
CREATE TABLE sys_role_perm (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    perm_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '0未删除 1已删除',
    UNIQUE KEY uk_role_perm (role_id, perm_id),
    CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role(role_id),
    CONSTRAINT fk_rp_perm FOREIGN KEY (perm_id) REFERENCES sys_permission(perm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';