USE ai_diviner;

-- 修复activity_participations表结构，使其与实体类匹配
ALTER TABLE activity_participations 
ADD COLUMN order_id VARCHAR(50) NULL COMMENT '订单号',
ADD COLUMN payment_time TIMESTAMP NULL COMMENT '支付时间',
ADD COLUMN alipay_trade_no VARCHAR(100) NULL COMMENT '支付宝交易号',
ADD COLUMN certificate_url TEXT NULL COMMENT '证书URL',
ADD COLUMN blessing_content TEXT NULL COMMENT '祝福内容',
ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 将order_number的数据复制到order_id
UPDATE activity_participations SET order_id = order_number WHERE order_id IS NULL;

-- 将participation_time的数据复制到created_at
UPDATE activity_participations SET created_at = participation_time WHERE created_at = CURRENT_TIMESTAMP;

-- 删除旧字段
ALTER TABLE activity_participations 
DROP COLUMN order_number,
DROP COLUMN participation_time;

-- 修改payment_method字段，允许更多值
ALTER TABLE activity_participations 
MODIFY COLUMN payment_method VARCHAR(20) NOT NULL COMMENT '支付方式';

-- 修改payment_status字段，允许更多值
ALTER TABLE activity_participations 
MODIFY COLUMN payment_status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '支付状态';

SELECT 'activity_participations表结构修复完成！' AS message; 