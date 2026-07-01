-- 扭蛋配置表
CREATE TABLE IF NOT EXISTS gacha_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reward_amount INT NOT NULL COMMENT '奖励金额',
    probability DECIMAL(5,2) NOT NULL COMMENT '概率（百分比）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='扭蛋奖励配置表';

-- 扭蛋记录表
CREATE TABLE IF NOT EXISTS gacha_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    reward_amount INT NOT NULL COMMENT '获得的奖励金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_create_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='扭蛋记录表';

-- 插入一些默认的扭蛋配置
INSERT INTO gacha_config (reward_amount, probability) VALUES
(5, 40.00),   -- 40% 概率获得5积分
(10, 30.00),  -- 30% 概率获得10积分
(20, 20.00),  -- 20% 概率获得20积分
(50, 8.00),   -- 8% 概率获得50积分
(100, 2.00);  -- 2% 概率获得100积分 