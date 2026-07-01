-- 电子上香系统数据库设计
USE ai_diviner;

-- 创建上香类型表
DROP TABLE IF EXISTS `incense_type`;
CREATE TABLE `incense_type` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(50) NOT NULL COMMENT '香型名称',
    `description` text NOT NULL COMMENT '香型描述',
    `price` int NOT NULL COMMENT '价格（虚拟币）',
    `duration` int NOT NULL COMMENT '持续时间（分钟）',
    `blessing_type` varchar(50) NOT NULL COMMENT '祈福类型',
    `effect_description` text NOT NULL COMMENT '功效描述',
    `model_path` varchar(255) NOT NULL COMMENT '3D模型路径',
    `color` varchar(20) NOT NULL COMMENT '香火颜色',
    `particle_effect` varchar(50) NOT NULL COMMENT '粒子效果类型',
    `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 插入上香类型数据
INSERT INTO `incense_type` VALUES 
(1, '平安香', '祈求平安顺遂，消除厄运，带来好运气', 20, 30, 'safety', '保平安、化解煞气、增强运势', '/models/incense/safety.glb', '#FFD700', 'golden'),
(2, '财运香', '祈求财源广进，事业顺利，财运亨通', 30, 45, 'wealth', '招财进宝、事业顺利、财运提升', '/models/incense/wealth.glb', '#FF6B35', 'orange'),
(3, '姻缘香', '祈求爱情美满，姻缘和合，桃花运旺', 25, 40, 'love', '促进姻缘、增强桃花运、情感和谐', '/models/incense/love.glb', '#FF69B4', 'pink'),
(4, '学业香', '祈求智慧开启，学业进步，考试顺利', 20, 35, 'study', '开启智慧、学业进步、考运亨通', '/models/incense/study.glb', '#4169E1', 'blue'),
(5, '健康香', '祈求身体健康，疾病远离，精神饱满', 35, 50, 'health', '强身健体、疾病消除、精神焕发', '/models/incense/health.glb', '#32CD32', 'green'),
(6, '化解香', '专门化解算命中的凶煞，转运改命', 50, 60, 'resolve', '化解凶煞、转运改命、逢凶化吉', '/models/incense/resolve.glb', '#8A2BE2', 'purple');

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 添加新工具记录
INSERT INTO `tool` VALUES (6, '电子上香', 'incense', 0) ON DUPLICATE KEY UPDATE id=id;

-- 创建算命结果评级表（用于判断是否需要上香）
DROP TABLE IF EXISTS `divination_rating`;
CREATE TABLE `divination_rating` (
    `id` int NOT NULL AUTO_INCREMENT,
    `record_id` int NOT NULL COMMENT '算命记录ID',
    `rating_score` int NOT NULL COMMENT '评分（1-10，1最差，10最好）',
    `negative_aspects` text COMMENT '负面方面',
    `suggested_incense_types` varchar(100) COMMENT '建议的上香类型',
    `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_record` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

SELECT 'Incense system database created successfully!' as message; 