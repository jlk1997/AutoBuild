-- AI-Diviner 数据库初始化脚本

-- 删除并重新创建数据库，确保使用正确的字符集
DROP DATABASE IF EXISTS `ai_diviner`;
CREATE DATABASE `ai_diviner` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ai_diviner`;

-- 设置正确的字符集
SET NAMES utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;
SET collation_connection = utf8mb4_unicode_ci;

-- 修改数据库字符集
ALTER DATABASE `ai_diviner` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户组表（需要先创建，因为其他表引用它）
DROP TABLE IF EXISTS `user_group`;
CREATE TABLE `user_group` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(255) NOT NULL,
    `check_in_point` int UNSIGNED NOT NULL,
    `price` int UNSIGNED NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` int NOT NULL AUTO_INCREMENT,
    `phone_number` varchar(255) NOT NULL,
    `password` varchar(255) NOT NULL,
    `reward_balance` int UNSIGNED NOT NULL DEFAULT 0,
    `recharge_balance` int UNSIGNED NOT NULL DEFAULT 0,
    `check_in` tinyint(1) NOT NULL DEFAULT 0,
    `group_id` int NOT NULL DEFAULT 1,
    `group_expiration_time` timestamp NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `u_phone_number`(`phone_number`) USING BTREE,
    INDEX `f_group_id`(`group_id`) USING BTREE,
    CONSTRAINT `group_id` FOREIGN KEY (`group_id`) REFERENCES `user_group` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建卡牌表
DROP TABLE IF EXISTS `card`;
CREATE TABLE `card` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(255) NOT NULL,
    `description` text NOT NULL,
    `image_url` varchar(255) NOT NULL,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建卡牌记录表
DROP TABLE IF EXISTS `card_record`;
CREATE TABLE `card_record` (
    `card_id` int NOT NULL,
    `user_id` int NOT NULL,
    PRIMARY KEY (`card_id`, `user_id`) USING BTREE,
    INDEX `f_share_card_record_user_id`(`user_id`) USING BTREE,
    CONSTRAINT `card_id` FOREIGN KEY (`card_id`) REFERENCES `card` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `share_card_record_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建核心配置表
DROP TABLE IF EXISTS `core`;
CREATE TABLE `core` (
    `name` varchar(255) NOT NULL,
    `content` text NOT NULL,
    PRIMARY KEY (`name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建充值记录表
DROP TABLE IF EXISTS `recharge`;
CREATE TABLE `recharge` (
    `id` varchar(255) NOT NULL,
    `user_id` int NOT NULL,
    `amount` int NOT NULL,
    `status` varchar(255) NOT NULL,
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `f_recharge_user_id`(`user_id`) USING BTREE,
    CONSTRAINT `recharge_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建工具表
DROP TABLE IF EXISTS `tool`;
CREATE TABLE `tool` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(255) NOT NULL,
    `alias` varchar(255) NOT NULL,
    `price` int NOT NULL,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建塔罗牌工具表
DROP TABLE IF EXISTS `tool_tarot_card`;
CREATE TABLE `tool_tarot_card` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(255) NOT NULL,
    `name_cn` varchar(255) NOT NULL,
    `image_url` varchar(255) NOT NULL,
    `upright_meaning` text NOT NULL,
    `reversed_meaning` text NOT NULL,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建星座工具表
DROP TABLE IF EXISTS `tool_constellation`;
CREATE TABLE `tool_constellation` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(255) NOT NULL,
    `name_cn` varchar(255) NOT NULL,
    `date_range` varchar(255) NOT NULL,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建塔罗牌阵表
DROP TABLE IF EXISTS `tool_tarot_spread`;
CREATE TABLE `tool_tarot_spread` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(255) NOT NULL,
    `description` text NOT NULL,
    `card_count` int NOT NULL,
    `positions` text NOT NULL,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建上香类型表
DROP TABLE IF EXISTS `incense_type`;
CREATE TABLE `incense_type` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(50) NOT NULL COMMENT '香型名称',
    `description` text NOT NULL COMMENT '香型描述',
    `price` int NOT NULL COMMENT '价格（虚拟币）',
    `duration` int NOT NULL DEFAULT 30 COMMENT '持续时间（分钟）',
    `blessing_type` varchar(50) NOT NULL DEFAULT 'safety' COMMENT '祈福类型',
    `effect_description` text NOT NULL COMMENT '功效描述',
    `model_path` varchar(255) NOT NULL DEFAULT '/models/default.glb' COMMENT '3D模型路径',
    `color` varchar(20) NOT NULL COMMENT '香火颜色',
    `particle_effect` varchar(50) NOT NULL COMMENT '粒子效果类型',
    `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建用户上香记录表
DROP TABLE IF EXISTS `user_incense_record`;
CREATE TABLE `user_incense_record` (
    `id` int NOT NULL AUTO_INCREMENT,
    `user_phone` varchar(20) NOT NULL COMMENT '用户手机号',
    `incense_type_id` int NOT NULL COMMENT '上香类型ID',
    `wish_content` text COMMENT '许愿内容',
    `related_divination_id` int COMMENT '关联的算命记录ID',
    `cost` int NOT NULL COMMENT '消费金额',
    `status` enum('active','expired') DEFAULT 'active' COMMENT '状态',
    `blessing_start_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '祈福开始时间',
    `blessing_end_time` timestamp NOT NULL COMMENT '祈福结束时间',
    `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_phone` (`user_phone`),
    KEY `idx_incense_type` (`incense_type_id`),
    KEY `idx_related_divination` (`related_divination_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建上香效果追踪表
DROP TABLE IF EXISTS `incense_effect_log`;
CREATE TABLE `incense_effect_log` (
    `id` int NOT NULL AUTO_INCREMENT,
    `user_incense_id` int NOT NULL COMMENT '用户上香记录ID',
    `effect_type` varchar(50) NOT NULL COMMENT '效果类型',
    `effect_description` text NOT NULL COMMENT '效果描述',
    `trigger_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '触发时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_incense` (`user_incense_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建算命结果评分表
DROP TABLE IF EXISTS `divination_rating`;
CREATE TABLE `divination_rating` (
    `id` int NOT NULL AUTO_INCREMENT,
    `record_id` int NOT NULL COMMENT '算命记录ID',
    `rating_score` int NOT NULL COMMENT '评分(1-10)',
    `negative_aspects` text COMMENT '负面因素',
    `suggested_incense_types` varchar(255) COMMENT '建议的上香类型',
    `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建扭蛋记录表
DROP TABLE IF EXISTS `gacha_record`;
CREATE TABLE `gacha_record` (
    `id` int NOT NULL AUTO_INCREMENT,
    `user_id` int NOT NULL COMMENT '用户ID',
    `reward_amount` int NOT NULL COMMENT '奖励金额',
    `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_gacha_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='整点扭蛋记录表';

-- 创建扭蛋奖励配置表
DROP TABLE IF EXISTS `gacha_config`;
CREATE TABLE `gacha_config` (
    `id` int NOT NULL AUTO_INCREMENT,
    `reward_amount` int NOT NULL COMMENT '奖励金额',
    `probability` decimal(5,2) NOT NULL COMMENT '概率（百分比）',
    `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='扭蛋奖励配置表';

-- 插入默认扭蛋奖励配置
INSERT INTO `gacha_config` (`reward_amount`, `probability`) VALUES
(5, 40.00),   -- 40%概率获得5积分
(10, 30.00),  -- 30%概率获得10积分
(20, 20.00),  -- 20%概率获得20积分
(50, 8.00),   -- 8%概率获得50积分
(100, 2.00);  -- 2%概率获得100积分

-- 插入基础数据
-- 用户组数据
INSERT INTO `user_group` VALUES (1, '青铜', 20, NULL);
INSERT INTO `user_group` VALUES (2, '白银', 40, 400);
INSERT INTO `user_group` VALUES (3, '黄金', 80, 800);
INSERT INTO `user_group` VALUES (4, '铂金', 120, 1200);
INSERT INTO `user_group` VALUES (5, '钻石', 200, 2000);

-- 核心配置数据
INSERT INTO `core` VALUES ('openTool', '1');
INSERT INTO `core` VALUES ('yiPayId', '');
INSERT INTO `core` VALUES ('yiPayMerchantPrivateKey', '');
INSERT INTO `core` VALUES ('yiPayNoticeUrlPrefix', '');
INSERT INTO `core` VALUES ('yiPayPlatformPublicKey', '');
INSERT INTO `core` VALUES ('yiPayReturnUrl', '');

-- 上香类型数据
INSERT INTO `incense_type` (`id`, `name`, `description`, `price`, `duration`, `blessing_type`, `effect_description`, `model_path`, `color`, `particle_effect`) VALUES 
(1, '平安香', '祈求平安顺遂，消除厄运，带来好运气', 20, 30, 'safety', '保平安、化解煞气、增强运势', '/models/incense/safety.glb', '#FFD700', 'golden'),
(2, '财运香', '祈求财源广进，事业顺利，财运亨通', 30, 45, 'wealth', '招财进宝、事业顺利、财运提升', '/models/incense/wealth.glb', '#FF6B35', 'orange'),
(3, '姻缘香', '祈求爱情美满，姻缘和合，桃花运旺', 25, 40, 'love', '促进姻缘、增强桃花运、情感和谐', '/models/incense/love.glb', '#FF69B4', 'pink'),
(4, '学业香', '祈求智慧开启，学业进步，考试顺利', 20, 35, 'study', '开启智慧、学业进步、考运亨通', '/models/incense/study.glb', '#4169E1', 'blue'),
(5, '健康香', '祈求身体健康，疾病远离，精神饱满', 35, 50, 'health', '强身健体、疾病消除、精神焕发', '/models/incense/health.glb', '#32CD32', 'green'),
(6, '化解香', '专门化解算命中的凶煞，转运改命', 50, 60, 'resolve', '化解凶煞、转运改命、逢凶化吉', '/models/incense/resolve.glb', '#8A2BE2', 'purple');

-- 添加新工具记录
INSERT INTO `tool` VALUES (6, '电子上香', 'incense', 0) ON DUPLICATE KEY UPDATE id=id;

-- 验证数据库创建成功
SHOW TABLES;
SELECT 'Database setup completed successfully!' as status; 