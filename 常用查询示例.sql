-- ============================================
-- 猫咪健康管理系统 - 常用查询示例
-- ============================================

USE `cat_health_db`;

-- ============================================
-- 1. 品种相关查询
-- ============================================

-- 1.1 获取所有品种（带关联疾病数量）
SELECT 
  b.id,
  b.name_zh,
  b.name_en,
  b.origin,
  b.difficulty,
  b.avg_lifespan,
  b.image_url,
  COUNT(DISTINCT bd.disease_id) AS disease_count
FROM breeds b
LEFT JOIN breed_disease bd ON b.id = bd.breed_id
GROUP BY b.id
ORDER BY b.name_zh;

-- 1.2 搜索品种（按名称）
SELECT * FROM breeds 
WHERE name_zh LIKE '%波斯%' 
   OR name_en LIKE '%Persian%'
   OR origin LIKE '%伊朗%';

-- 1.3 获取品种详情及关联疾病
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
FROM breeds b
LEFT JOIN breed_disease bd ON b.id = bd.breed_id
LEFT JOIN diseases d ON bd.disease_id = d.id
WHERE b.id = 1
GROUP BY b.id;

-- 1.4 获取品种的关联疾病列表
SELECT d.*
FROM diseases d
JOIN breed_disease bd ON d.id = bd.disease_id
WHERE bd.breed_id = 1
ORDER BY d.severity DESC;

-- ============================================
-- 2. 疾病相关查询
-- ============================================

-- 2.1 获取所有疾病（带高发品种数量）
SELECT 
  d.id,
  d.name,
  d.type,
  d.severity,
  COUNT(DISTINCT bd.breed_id) AS high_risk_breed_count
FROM diseases d
LEFT JOIN breed_disease bd ON d.id = bd.disease_id
GROUP BY d.id
ORDER BY d.severity DESC, d.name;

-- 2.2 按类型筛选疾病
SELECT * FROM diseases 
WHERE type = '遗传性'
ORDER BY severity DESC;

-- 2.3 搜索疾病（按名称或症状）
SELECT * FROM diseases 
WHERE name LIKE '%肾病%' 
   OR symptoms LIKE '%肾功能%'
ORDER BY severity DESC;

-- 2.4 获取疾病的高发品种
SELECT b.*
FROM breeds b
JOIN breed_disease bd ON b.id = bd.breed_id
WHERE bd.disease_id = 1
ORDER BY b.name_zh;

-- ============================================
-- 3. 猫咪档案相关查询
-- ============================================

-- 3.1 获取用户的所有猫咪档案
SELECT 
  cp.*,
  b.name_zh AS breed_name_zh,
  b.name_en AS breed_name_en,
  b.image_url AS breed_image,
  (SELECT COUNT(*) FROM cat_photos WHERE profile_id = cp.id) AS photo_count
FROM cat_profiles cp
JOIN breeds b ON cp.breed_id = b.id
WHERE cp.user_id = 1
ORDER BY cp.created_at DESC;

-- 3.2 获取猫咪档案详情（包含所有信息）
SELECT 
  cp.*,
  b.name_zh AS breed_name_zh,
  b.name_en AS breed_name_en,
  b.origin AS breed_origin,
  b.appearance AS breed_appearance,
  b.personality AS breed_personality,
  u.nickname AS owner_name,
  u.avatar AS owner_avatar
FROM cat_profiles cp
JOIN breeds b ON cp.breed_id = b.id
JOIN users u ON cp.user_id = u.id
WHERE cp.id = 1;

-- 3.3 搜索猫咪档案（按名称）
SELECT 
  cp.*,
  b.name_zh AS breed_name
FROM cat_profiles cp
JOIN breeds b ON cp.breed_id = b.id
WHERE cp.name LIKE '%小花%'
   OR cp.special_marks LIKE '%缺口%'
ORDER BY cp.name;

-- 3.4 获取猫咪的照片列表
SELECT * FROM cat_photos 
WHERE profile_id = 1 
ORDER BY sort_order, created_at;

-- 3.5 统计用户的猫咪数量
SELECT 
  u.id,
  u.nickname,
  COUNT(cp.id) AS cat_count
FROM users u
LEFT JOIN cat_profiles cp ON u.id = cp.user_id
GROUP BY u.id, u.nickname;

-- ============================================
-- 4. 健康记录相关查询
-- ============================================

-- 4.1 获取猫咪的所有健康记录
SELECT 
  hr.*,
  COUNT(hra.id) AS attachment_count
FROM health_records hr
LEFT JOIN health_record_attachments hra ON hr.id = hra.record_id
WHERE hr.profile_id = 1
GROUP BY hr.id
ORDER BY hr.record_date DESC;

-- 4.2 按类型筛选健康记录
SELECT * FROM health_records 
WHERE profile_id = 1 
  AND record_type = '疫苗'
ORDER BY record_date DESC;

-- 4.3 获取即将到期的提醒
SELECT 
  hr.*,
  cp.name AS cat_name,
  u.nickname AS owner_name
FROM health_records hr
JOIN cat_profiles cp ON hr.profile_id = cp.id
JOIN users u ON cp.user_id = u.id
WHERE hr.next_reminder IS NOT NULL
  AND hr.next_reminder BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)
ORDER BY hr.next_reminder;

-- 4.4 统计健康记录费用
SELECT 
  cp.id AS profile_id,
  cp.name AS cat_name,
  COUNT(hr.id) AS record_count,
  SUM(hr.cost) AS total_cost,
  AVG(hr.cost) AS avg_cost
FROM cat_profiles cp
LEFT JOIN health_records hr ON cp.id = hr.profile_id
WHERE cp.user_id = 1
GROUP BY cp.id, cp.name;

-- 4.5 获取健康记录的附件
SELECT * FROM health_record_attachments 
WHERE record_id = 1 
ORDER BY sort_order, created_at;

-- ============================================
-- 5. 统计分析查询
-- ============================================

-- 5.1 品种统计
SELECT 
  b.name_zh,
  COUNT(cp.id) AS cat_count
FROM breeds b
LEFT JOIN cat_profiles cp ON b.id = cp.breed_id
GROUP BY b.id, b.name_zh
ORDER BY cat_count DESC;

-- 5.2 疾病统计（按类型）
SELECT 
  type,
  COUNT(*) AS disease_count,
  AVG(severity) AS avg_severity
FROM diseases
GROUP BY type
ORDER BY disease_count DESC;

-- 5.3 用户活跃度统计
SELECT 
  u.id,
  u.nickname,
  COUNT(DISTINCT cp.id) AS cat_count,
  COUNT(DISTINCT hr.id) AS record_count
FROM users u
LEFT JOIN cat_profiles cp ON u.id = cp.user_id
LEFT JOIN health_records hr ON cp.id = hr.profile_id
GROUP BY u.id, u.nickname
ORDER BY record_count DESC;

-- 5.4 最近创建的档案
SELECT 
  cp.*,
  b.name_zh AS breed_name,
  u.nickname AS owner_name
FROM cat_profiles cp
JOIN breeds b ON cp.breed_id = b.id
JOIN users u ON cp.user_id = u.id
ORDER BY cp.created_at DESC
LIMIT 10;

-- ============================================
-- 6. 数据维护查询
-- ============================================

-- 6.1 清理孤立的照片记录（没有对应档案）
-- 注意：此操作会删除数据，请谨慎使用
-- DELETE FROM cat_photos 
-- WHERE profile_id NOT IN (SELECT id FROM cat_profiles);

-- 6.2 清理孤立的健康记录附件
-- DELETE FROM health_record_attachments 
-- WHERE record_id NOT IN (SELECT id FROM health_records);

-- 6.3 更新品种关联疾病
-- 添加关联
-- INSERT INTO breed_disease (breed_id, disease_id) VALUES (1, 1);

-- 删除关联
-- DELETE FROM breed_disease WHERE breed_id = 1 AND disease_id = 1;

-- 6.4 批量更新数据
-- 更新所有猫咪的更新时间
-- UPDATE cat_profiles SET updated_at = NOW() WHERE user_id = 1;

-- ============================================
-- 7. 视图使用示例
-- ============================================

-- 7.1 使用品种详情视图
SELECT * FROM v_breed_detail WHERE id = 1;

-- 7.2 使用档案详情视图
SELECT * FROM v_cat_profile_detail WHERE user_id = 1;

-- ============================================
-- 8. 存储过程使用示例
-- ============================================

-- 8.1 调用获取品种及疾病的存储过程
CALL sp_get_breed_with_diseases(1);

-- ============================================
-- 9. 性能优化查询
-- ============================================

-- 9.1 查看表大小
SELECT 
  table_name AS '表名',
  ROUND(((data_length + index_length) / 1024 / 1024), 2) AS '大小(MB)'
FROM information_schema.TABLES
WHERE table_schema = 'cat_health_db'
ORDER BY (data_length + index_length) DESC;

-- 9.2 查看索引使用情况
SHOW INDEX FROM cat_profiles;

-- 9.3 分析查询执行计划
EXPLAIN SELECT * FROM cat_profiles WHERE user_id = 1;

-- ============================================
-- 10. 数据导出示例
-- ============================================

-- 10.1 导出品种数据为CSV格式（需要在命令行执行）
-- SELECT * FROM breeds 
-- INTO OUTFILE '/tmp/breeds.csv'
-- FIELDS TERMINATED BY ',' 
-- ENCLOSED BY '"'
-- LINES TERMINATED BY '\n';

-- 10.2 导出用户的所有猫咪档案
-- SELECT 
--   cp.name AS '猫咪名称',
--   b.name_zh AS '品种',
--   cp.birth_date AS '出生日期',
--   cp.gender AS '性别',
--   cp.weight AS '体重(kg)'
-- FROM cat_profiles cp
-- JOIN breeds b ON cp.breed_id = b.id
-- WHERE cp.user_id = 1;

