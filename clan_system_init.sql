-- 族长系统完整初始化SQL脚本
-- 执行前请备份数据库

USE ai_diviner;

-- 1. 修改用户表，添加族长相关字段
ALTER TABLE user 
ADD COLUMN user_type ENUM('NORMAL', 'CLAN_LEADER') NOT NULL DEFAULT 'NORMAL' COMMENT '用户类型：普通用户/族长',
ADD COLUMN clan_name VARCHAR(50) NULL COMMENT '族长名称',
ADD COLUMN clan_revenue_balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '族长收入余额',
ADD COLUMN alipay_account VARCHAR(100) NULL COMMENT '支付宝账号',
ADD COLUMN alipay_real_name VARCHAR(50) NULL COMMENT '支付宝实名',
ADD COLUMN created_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
ADD COLUMN updated_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 2. 创建族长认证码表
CREATE TABLE clan_auth_codes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    auth_code VARCHAR(20) NOT NULL UNIQUE COMMENT '认证码',
    clan_name VARCHAR(50) NOT NULL COMMENT '族长名称',
    is_used BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已使用',
    used_by_user_id INT NULL COMMENT '使用者用户ID',
    used_time TIMESTAMP NULL COMMENT '使用时间',
    created_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (used_by_user_id) REFERENCES user(id) ON DELETE SET NULL
) COMMENT='族长认证码表';

-- 3. 创建族长活动表
CREATE TABLE clan_activities (
    id INT PRIMARY KEY AUTO_INCREMENT,
    clan_leader_id INT NOT NULL COMMENT '族长ID',
    title VARCHAR(100) NOT NULL COMMENT '活动标题',
    description TEXT NOT NULL COMMENT '活动描述',
    price DECIMAL(10,2) NOT NULL COMMENT '参与价格（元）',
    max_participants INT NOT NULL COMMENT '最大参与人数',
    current_participants INT NOT NULL DEFAULT 0 COMMENT '当前参与人数',
    activity_date DATE NOT NULL COMMENT '活动日期',
    activity_time TIME NOT NULL COMMENT '活动时间',
    status ENUM('ACTIVE', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE' COMMENT '活动状态',
    created_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (clan_leader_id) REFERENCES user(id) ON DELETE CASCADE
) COMMENT='族长活动表';

-- 4. 创建活动参与记录表
CREATE TABLE activity_participations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    activity_id INT NOT NULL COMMENT '活动ID',
    user_id INT NOT NULL COMMENT '参与用户ID',
    payment_amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    payment_method ENUM('ALIPAY', 'BALANCE') NOT NULL COMMENT '支付方式',
    payment_status ENUM('PENDING', 'SUCCESS', 'FAILED') NOT NULL DEFAULT 'PENDING' COMMENT '支付状态',
    order_number VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    participation_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '参与时间',
    FOREIGN KEY (activity_id) REFERENCES clan_activities(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_activity (activity_id, user_id)
) COMMENT='活动参与记录表';

-- 5. 创建族长收入记录表
CREATE TABLE clan_revenue_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    clan_leader_id INT NOT NULL COMMENT '族长ID',
    activity_id INT NOT NULL COMMENT '活动ID',
    participation_id INT NOT NULL COMMENT '参与记录ID',
    revenue_amount DECIMAL(10,2) NOT NULL COMMENT '收入金额（80%）',
    platform_commission DECIMAL(10,2) NOT NULL COMMENT '平台抽成（20%）',
    original_amount DECIMAL(10,2) NOT NULL COMMENT '原始金额',
    created_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (clan_leader_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (activity_id) REFERENCES clan_activities(id) ON DELETE CASCADE,
    FOREIGN KEY (participation_id) REFERENCES activity_participations(id) ON DELETE CASCADE
) COMMENT='族长收入记录表';

-- 6. 创建族长提现记录表
CREATE TABLE clan_withdrawal_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    clan_leader_id INT NOT NULL COMMENT '族长ID',
    withdrawal_amount DECIMAL(10,2) NOT NULL COMMENT '提现金额',
    alipay_account VARCHAR(100) NOT NULL COMMENT '提现支付宝账号',
    alipay_real_name VARCHAR(50) NOT NULL COMMENT '支付宝实名',
    status ENUM('PENDING', 'PROCESSING', 'SUCCESS', 'FAILED') NOT NULL DEFAULT 'PENDING' COMMENT '提现状态',
    admin_notes TEXT NULL COMMENT '管理员备注',
    created_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    processed_time TIMESTAMP NULL COMMENT '处理时间',
    FOREIGN KEY (clan_leader_id) REFERENCES user(id) ON DELETE CASCADE
) COMMENT='族长提现记录表';

-- 7. 插入测试认证码数据
INSERT INTO clan_auth_codes (auth_code, clan_name) VALUES 
('CLAN2024001', '张氏家族'),
('CLAN2024002', '李氏宗亲'),
('CLAN2024003', '王氏族人'),
('CLAN2024004', '刘氏家祠'),
('CLAN2024005', '陈氏宗族');

-- 8. 创建相关索引
CREATE INDEX idx_clan_activities_leader ON clan_activities(clan_leader_id);
CREATE INDEX idx_clan_activities_status ON clan_activities(status);
CREATE INDEX idx_activity_participations_activity ON activity_participations(activity_id);
CREATE INDEX idx_activity_participations_user ON activity_participations(user_id);
CREATE INDEX idx_clan_revenue_records_leader ON clan_revenue_records(clan_leader_id);
CREATE INDEX idx_clan_withdrawal_records_leader ON clan_withdrawal_records(clan_leader_id);
CREATE INDEX idx_clan_withdrawal_records_status ON clan_withdrawal_records(status);

-- 完成初始化
SELECT '族长系统数据库初始化完成！' AS message;
