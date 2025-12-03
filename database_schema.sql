-- ============================================
-- 猫咪健康管理系统数据库结构
-- MySQL 8.0
-- 创建日期: 2025-01-20
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `cat_health_db` 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE `cat_health_db`;

-- ============================================
-- 1. 用户表
-- ============================================
CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名/邮箱',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密后）',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色：ADMIN/USER',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 2. 品种表
-- ============================================
CREATE TABLE IF NOT EXISTS `breeds` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '品种ID',
  `name_zh` VARCHAR(100) NOT NULL COMMENT '中文名',
  `name_en` VARCHAR(100) NOT NULL COMMENT '英文名',
  `origin` VARCHAR(100) DEFAULT NULL COMMENT '起源',
  `appearance` TEXT DEFAULT NULL COMMENT '外貌特征',
  `personality` TEXT DEFAULT NULL COMMENT '性格特点',
  `difficulty` TINYINT UNSIGNED DEFAULT NULL COMMENT '饲养难度（1-5）',
  `avg_lifespan` VARCHAR(50) DEFAULT NULL COMMENT '平均寿命',
  `image_url` VARCHAR(500) DEFAULT NULL COMMENT '图片URL',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_name_zh` (`name_zh`),
  KEY `idx_name_en` (`name_en`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品种表';

-- ============================================
-- 3. 疾病表
-- ============================================
CREATE TABLE IF NOT EXISTS `diseases` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '疾病ID',
  `name` VARCHAR(100) NOT NULL COMMENT '疾病名称',
  `type` VARCHAR(20) NOT NULL COMMENT '类型：先天性/遗传性/传染性/其他',
  `symptoms` TEXT DEFAULT NULL COMMENT '症状描述',
  `causes` TEXT DEFAULT NULL COMMENT '病因',
  `treatment` TEXT DEFAULT NULL COMMENT '治疗方法',
  `prevention` TEXT DEFAULT NULL COMMENT '预防措施',
  `severity` TINYINT UNSIGNED DEFAULT NULL COMMENT '严重程度（1-5）',
  `reference` TEXT DEFAULT NULL COMMENT '参考资料',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='疾病表';

-- ============================================
-- 4. 品种-疾病关联表（多对多关系）
-- ============================================
CREATE TABLE IF NOT EXISTS `breed_disease` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `breed_id` BIGINT UNSIGNED NOT NULL COMMENT '品种ID',
  `disease_id` BIGINT UNSIGNED NOT NULL COMMENT '疾病ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_breed_disease` (`breed_id`, `disease_id`),
  KEY `idx_breed_id` (`breed_id`),
  KEY `idx_disease_id` (`disease_id`),
  CONSTRAINT `fk_bd_breed` FOREIGN KEY (`breed_id`) REFERENCES `breeds` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_bd_disease` FOREIGN KEY (`disease_id`) REFERENCES `diseases` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品种-疾病关联表';

-- ============================================
-- 5. 猫咪档案表
-- ============================================
CREATE TABLE IF NOT EXISTS `cat_profiles` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '档案ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `name` VARCHAR(50) NOT NULL COMMENT '猫咪姓名',
  `breed_id` BIGINT UNSIGNED NOT NULL COMMENT '品种ID',
  `birth_date` DATE DEFAULT NULL COMMENT '出生日期',
  `gender` VARCHAR(10) NOT NULL COMMENT '性别：公/母',
  `neutered` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否绝育：0-否，1-是',
  `weight` DECIMAL(5,2) DEFAULT NULL COMMENT '体重（kg）',
  `coat_color` VARCHAR(50) DEFAULT NULL COMMENT '毛色',
  `special_marks` VARCHAR(500) DEFAULT NULL COMMENT '特殊标记',
  `model_3d_url` VARCHAR(500) DEFAULT NULL COMMENT '3D模型文件URL',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_breed_id` (`breed_id`),
  KEY `idx_name` (`name`),
  CONSTRAINT `fk_profile_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_profile_breed` FOREIGN KEY (`breed_id`) REFERENCES `breeds` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='猫咪档案表';

-- ============================================
-- 6. 猫咪照片表（一对多关系）
-- ============================================
CREATE TABLE IF NOT EXISTS `cat_photos` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '照片ID',
  `profile_id` BIGINT UNSIGNED NOT NULL COMMENT '档案ID',
  `photo_url` VARCHAR(500) NOT NULL COMMENT '照片URL',
  `sort_order` INT UNSIGNED DEFAULT 0 COMMENT '排序顺序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_profile_id` (`profile_id`),
  CONSTRAINT `fk_photo_profile` FOREIGN KEY (`profile_id`) REFERENCES `cat_profiles` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='猫咪照片表';

-- ============================================
-- 7. 健康记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `health_records` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `profile_id` BIGINT UNSIGNED NOT NULL COMMENT '档案ID',
  `record_type` VARCHAR(50) NOT NULL COMMENT '记录类型：体检/疫苗/治疗/其他',
  `record_date` DATE NOT NULL COMMENT '记录日期',
  `content` TEXT DEFAULT NULL COMMENT '详细内容',
  `hospital` VARCHAR(200) DEFAULT NULL COMMENT '医院',
  `doctor` VARCHAR(100) DEFAULT NULL COMMENT '医生',
  `cost` DECIMAL(10,2) DEFAULT NULL COMMENT '费用',
  `next_reminder` DATE DEFAULT NULL COMMENT '下次提醒日期',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_profile_id` (`profile_id`),
  KEY `idx_record_date` (`record_date`),
  KEY `idx_record_type` (`record_type`),
  CONSTRAINT `fk_record_profile` FOREIGN KEY (`profile_id`) REFERENCES `cat_profiles` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康记录表';

-- ============================================
-- 8. 健康记录附件表（一对多关系）
-- ============================================
CREATE TABLE IF NOT EXISTS `health_record_attachments` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '附件ID',
  `record_id` BIGINT UNSIGNED NOT NULL COMMENT '记录ID',
  `attachment_url` VARCHAR(500) NOT NULL COMMENT '附件URL',
  `sort_order` INT UNSIGNED DEFAULT 0 COMMENT '排序顺序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_record_id` (`record_id`),
  CONSTRAINT `fk_attachment_record` FOREIGN KEY (`record_id`) REFERENCES `health_records` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康记录附件表';

-- ============================================
-- 9. 身体部位表（用于3D模型）
-- ============================================
CREATE TABLE IF NOT EXISTS `body_parts` (
  `id` VARCHAR(50) NOT NULL COMMENT '部位ID',
  `name` VARCHAR(100) NOT NULL COMMENT '部位名称',
  `position_x` DECIMAL(10,6) DEFAULT NULL COMMENT 'X坐标',
  `position_y` DECIMAL(10,6) DEFAULT NULL COMMENT 'Y坐标',
  `position_z` DECIMAL(10,6) DEFAULT NULL COMMENT 'Z坐标',
  `description` TEXT DEFAULT NULL COMMENT '描述',
  `care_tips` TEXT DEFAULT NULL COMMENT '护理建议',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='身体部位表';

-- ============================================
-- 10. 身体部位常见疾病关联表
-- ============================================
CREATE TABLE IF NOT EXISTS `body_part_diseases` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `body_part_id` VARCHAR(50) NOT NULL COMMENT '部位ID',
  `disease_name` VARCHAR(100) NOT NULL COMMENT '疾病名称',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_body_part_id` (`body_part_id`),
  CONSTRAINT `fk_bpd_body_part` FOREIGN KEY (`body_part_id`) REFERENCES `body_parts` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='身体部位常见疾病关联表';

-- ============================================
-- 11. 身体部位健康指标表
-- ============================================
CREATE TABLE IF NOT EXISTS `body_part_health_indicators` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '指标ID',
  `body_part_id` VARCHAR(50) NOT NULL COMMENT '部位ID',
  `indicator` VARCHAR(200) NOT NULL COMMENT '健康指标',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_body_part_id` (`body_part_id`),
  CONSTRAINT `fk_bphi_body_part` FOREIGN KEY (`body_part_id`) REFERENCES `body_parts` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='身体部位健康指标表';

-- ============================================
-- 初始化数据示例
-- ============================================

-- 插入默认管理员用户（密码：admin123，实际使用时需要加密）
-- 注意：实际部署时请修改默认密码
INSERT INTO `users` (`username`, `password`, `nickname`, `role`) VALUES
('admin@cathealth.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pQ5O', '系统管理员', 'ADMIN'),
('user@cathealth.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pQ5O', '普通用户', 'USER')
ON DUPLICATE KEY UPDATE `username`=`username`;

-- 插入示例品种数据
INSERT INTO `breeds` (`name_zh`, `name_en`, `origin`, `appearance`, `personality`, `difficulty`, `avg_lifespan`, `image_url`) VALUES
('波斯猫', 'Persian', '伊朗', '长毛、圆脸、短鼻、大眼睛', '温顺、安静、优雅、喜欢独处', 3, '12-17年', '/images/breeds/persian.jpg'),
('英国短毛猫', 'British Shorthair', '英国', '圆脸、短毛、健壮、大眼睛', '温和、友好、独立、安静', 2, '12-20年', '/images/breeds/british-shorthair.jpg'),
('美国短毛猫', 'American Shorthair', '美国', '中等体型、短毛、肌肉发达', '友好、温和、适应性强', 2, '15-20年', '/images/breeds/american-shorthair.jpg')
ON DUPLICATE KEY UPDATE `name_zh`=`name_zh`;

-- 插入示例疾病数据
INSERT INTO `diseases` (`name`, `type`, `symptoms`, `causes`, `treatment`, `prevention`, `severity`) VALUES
('多囊肾病', '遗传性', '肾功能衰竭、多饮多尿、食欲不振、体重下降', '遗传因素导致肾脏出现多个囊肿', '支持性治疗、透析、肾移植', '定期体检、基因检测、避免近亲繁殖', 4),
('肥厚性心肌病', '遗传性', '呼吸困难、咳嗽、运动不耐受、昏厥', '遗传性心脏疾病', '药物治疗、限制运动、定期监测', '定期体检、基因检测、避免繁育', 5),
('猫传染性腹膜炎', '传染性', '发热、食欲不振、腹水、呼吸困难', '冠状病毒变异引起', '支持性治疗、抗病毒药物', '保持环境卫生、避免应激', 5)
ON DUPLICATE KEY UPDATE `name`=`name`;

-- ============================================
-- 视图定义（可选，方便查询）
-- ============================================

-- 品种详情视图（包含关联疾病数量）
CREATE OR REPLACE VIEW `v_breed_detail` AS
SELECT 
  b.*,
  COUNT(DISTINCT bd.disease_id) AS disease_count
FROM `breeds` b
LEFT JOIN `breed_disease` bd ON b.id = bd.breed_id
GROUP BY b.id;

-- 猫咪档案详情视图（包含品种信息）
CREATE OR REPLACE VIEW `v_cat_profile_detail` AS
SELECT 
  cp.*,
  b.name_zh AS breed_name_zh,
  b.name_en AS breed_name_en,
  u.nickname AS user_nickname
FROM `cat_profiles` cp
LEFT JOIN `breeds` b ON cp.breed_id = b.id
LEFT JOIN `users` u ON cp.user_id = u.id;

-- ============================================
-- 存储过程示例（可选）
-- ============================================

-- 获取品种及其关联疾病
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS `sp_get_breed_with_diseases`(IN breed_id BIGINT UNSIGNED)
BEGIN
  SELECT 
    b.*,
    JSON_ARRAYAGG(
      JSON_OBJECT(
        'id', d.id,
        'name', d.name,
        'type', d.type,
        'severity', d.severity
      )
    ) AS diseases
  FROM `breeds` b
  LEFT JOIN `breed_disease` bd ON b.id = bd.breed_id
  LEFT JOIN `diseases` d ON bd.disease_id = d.id
  WHERE b.id = breed_id
  GROUP BY b.id;
END //
DELIMITER ;

-- ============================================
-- 索引优化建议
-- ============================================

-- 如果需要全文搜索功能，可以添加全文索引
-- ALTER TABLE `breeds` ADD FULLTEXT INDEX `ft_name` (`name_zh`, `name_en`, `origin`);
-- ALTER TABLE `diseases` ADD FULLTEXT INDEX `ft_name_symptoms` (`name`, `symptoms`);
-- ALTER TABLE `cat_profiles` ADD FULLTEXT INDEX `ft_name` (`name`);

-- ============================================
-- 完成
-- ============================================

