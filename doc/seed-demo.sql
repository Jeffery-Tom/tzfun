-- ============================================================
-- TzFun 租车平台 · 演示数据（增量脚本）
-- 在 doc/schema.sql 之后、全新库上执行一次：
--   mysql -u root -p tzfun < doc/schema.sql
--   mysql -u root -p tzfun < doc/seed-demo.sql
-- 说明：全部显式主键 + ON DUPLICATE KEY UPDATE 幂等，可重复执行不报错。
-- 账号：admin/admin123（管理员）、zhangsan/123456（普通租客）
-- ============================================================

-- ---------- 1. 用户（BCrypt 已加密） ----------
INSERT INTO user(username, password, role, name, phone, license_no, idcard_no, avatar, create_time) VALUES
  ('admin', '$2a$10$1uKkrbLYe4bYXCr16TESVuBqiHSV50qcfj4/FchUhU8GhLE3ZmVeC', 'ADMIN', '系统管理员', '13800000000', '3100000000000000', '310101199001011234', NULL, NOW()),
  ('zhangsan', '$2a$10$2KgJdvwuotIjSqjsTkVNmuvXKFi2WOlZrAW3.N89mP3Yd1FtweP1q', 'RENTER', '张三', '13900000001', '3100000000000001', '310101199505056789', NULL, NOW())
ON DUPLICATE KEY UPDATE username = username;

-- ---------- 2. 门店（扩到 4 城市） ----------
INSERT INTO store(id, name, city, address, lng, lat, create_time) VALUES
  (1, '上海人民广场店', '上海', '黄浦区人民大道 1 号', 121.4737000, 31.2304000, NOW()),
  (2, '北京朝阳门店', '北京', '朝阳区朝阳门外大街 1 号', 116.4436000, 39.9219000, NOW()),
  (3, '广州天河店', '广州', '天河区天河路 208 号', 113.3612000, 23.1247000, NOW()),
  (4, '深圳南山店', '深圳', '南山区深南大道 10000 号', 113.9305000, 22.5331000, NOW()),
  (5, '杭州西湖店', '杭州', '西湖区文三路 100 号', 120.1551000, 30.2741000, NOW()),
  (6, '成都春熙路店', '成都', '锦江区红星路三段 1 号', 104.0810000, 30.6570000, NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- ---------- 3. 车型（扩到 8 个，image 为在线图库直链） ----------
INSERT INTO car_type(id, name, brand, seats, transmission, daily_price, image, create_time) VALUES
  (1, '朗逸 1.5L 自动', '大众', 5, '自动', 200.00, 'https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?w=800&q=80', NOW()),
  (2, 'Model 3', '特斯拉', 5, '自动', 500.00, 'https://images.unsplash.com/photo-1552519507-da3b142c6e3d?w=800&q=80', NOW()),
  (3, '途观 L 330TSI', '大众', 5, '自动', 350.00, 'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?w=800&q=80', NOW()),
  (4, '别克 GL8 陆尊', '别克', 7, '自动', 600.00, 'https://images.unsplash.com/photo-1533106418989-88406c7cc8ca?w=800&q=80', NOW()),
  (5, '飞度 1.5L', '本田', 5, '自动', 150.00, 'https://images.unsplash.com/photo-1508974239320-0a029497e820?w=800&q=80', NOW()),
  (6, '汉兰达 双擎', '丰田', 7, '自动', 450.00, 'https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=800&q=80', NOW()),
  (7, '奥迪 A6L', '奥迪', 5, '自动', 800.00, 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=800&q=80', NOW()),
  (8, '比亚迪 海豚', '比亚迪', 5, '自动', 180.00, 'https://images.unsplash.com/photo-1502009285422-74e42ac2fd68?w=800&q=80', NOW()),
  (9, '卡罗拉 1.2T', '丰田', 5, '自动', 220.00, 'https://images.unsplash.com/photo-1511919884226-fd3cad34687c?w=800&q=80', NOW()),
  (10, '宝马 3系', '宝马', 5, '自动', 750.00, 'https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?w=800&q=80', NOW()),
  (11, 'CR-V 1.5T', '本田', 5, '自动', 400.00, 'https://images.unsplash.com/photo-1502877338535-766e1452684a?w=800&q=80', NOW()),
  (12, '奥德赛 锐·混动', '本田', 7, '自动', 650.00, 'https://images.unsplash.com/photo-1494976388531-d1058494cdd8?w=800&q=80', NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name), image = VALUES(image);

-- ---------- 4. 车辆（4 门店 × 车型，覆盖 在库/出租中/维护） ----------
INSERT INTO car(id, store_id, car_type_id, plate_no, status, create_time) VALUES
  (1,  1, 1, '沪A10001', '在库',   NOW()),
  (2,  1, 1, '沪A10002', '在库',   NOW()),
  (3,  1, 1, '沪A10003', '出租中', NOW()),
  (4,  1, 2, '沪A20001', '在库',   NOW()),
  (5,  2, 1, '京A10001', '在库',   NOW()),
  (6,  2, 1, '京A10002', '维护',   NOW()),
  (7,  1, 3, '沪A30001', '在库',   NOW()),
  (8,  1, 3, '沪A30002', '在库',   NOW()),
  (9,  1, 5, '沪A50001', '在库',   NOW()),
  (10, 1, 5, '沪A50002', '维护',   NOW()),
  (11, 2, 2, '京A20001', '在库',   NOW()),
  (12, 2, 2, '京A20002', '在库',   NOW()),
  (13, 2, 4, '京A40001', '在库',   NOW()),
  (14, 2, 6, '京A60001', '在库',   NOW()),
  (15, 2, 6, '京A60002', '出租中', NOW()),
  (16, 3, 1, '粤A10001', '在库',   NOW()),
  (17, 3, 1, '粤A10002', '在库',   NOW()),
  (18, 3, 3, '粤A30001', '在库',   NOW()),
  (19, 3, 5, '粤A50001', '在库',   NOW()),
  (20, 3, 5, '粤A50002', '在库',   NOW()),
  (21, 3, 7, '粤A70001', '在库',   NOW()),
  (22, 4, 2, '粤B20001', '在库',   NOW()),
  (23, 4, 4, '粤B40001', '在库',   NOW()),
  (24, 4, 4, '粤B40002', '维护',   NOW()),
  (25, 4, 6, '粤B60001', '在库',   NOW()),
  (26, 4, 8, '粤B80001', '在库',   NOW()),
  (27, 4, 8, '粤B80002', '在库',   NOW()),
  (28, 5, 9,  '浙A10001', '在库',   NOW()),
  (29, 5, 9,  '浙A10002', '在库',   NOW()),
  (30, 5, 11, '浙A11001', '在库',   NOW()),
  (31, 5, 11, '浙A11002', '出租中', NOW()),
  (32, 5, 1,  '浙A50001', '在库',   NOW()),
  (33, 5, 2,  '浙A20001', '维护',   NOW()),
  (34, 6, 10, '川A10001', '在库',   NOW()),
  (35, 6, 10, '川A10002', '在库',   NOW()),
  (36, 6, 12, '川A12001', '在库',   NOW()),
  (37, 6, 12, '川A12002', '维护',   NOW()),
  (38, 6, 6,  '川A60001', '在库',   NOW()),
  (39, 6, 3,  '川A30001', '在库',   NOW())
ON DUPLICATE KEY UPDATE plate_no = VALUES(plate_no);

-- ---------- 5. 优惠券模板（扩到 8 张，含秒杀） ----------
INSERT INTO coupon_template
  (id, name, type, value, min_spend, max_discount, total_count, claimed_count, per_user_limit,
   claim_start, claim_end, use_start, use_end, seckill, status, create_time)
VALUES
  (1, '满减10元', 'FULL_REDUCTION', 10.00, 100.00, NULL, 2, 0, 1,
   '2026-01-01 00:00:00', '2030-01-01 00:00:00', '2026-01-01 00:00:00', '2030-01-01 00:00:00', 0, 1, NOW()),
  (2, '8折券', 'DISCOUNT', 0.80, 50.00, 20.00, 100, 0, 1,
   '2026-01-01 00:00:00', '2030-01-01 00:00:00', '2026-01-01 00:00:00', '2030-01-01 00:00:00', 0, 1, NOW()),
  (3, '立减5元', 'DIRECT', 5.00, 0.00, NULL, 100, 0, 1,
   '2026-01-01 00:00:00', '2030-01-01 00:00:00', '2026-01-01 00:00:00', '2030-01-01 00:00:00', 0, 1, NOW()),
  (4, '满100减30', 'FULL_REDUCTION', 30.00, 100.00, NULL, 200, 0, 1,
   '2026-01-01 00:00:00', '2030-01-01 00:00:00', '2026-01-01 00:00:00', '2030-01-01 00:00:00', 0, 1, NOW()),
  (5, '满200减80', 'FULL_REDUCTION', 80.00, 200.00, NULL, 100, 0, 1,
   '2026-01-01 00:00:00', '2030-01-01 00:00:00', '2026-01-01 00:00:00', '2030-01-01 00:00:00', 0, 1, NOW()),
  (6, '9折券', 'DISCOUNT', 0.90, 0.00, 50.00, 500, 0, 1,
   '2026-01-01 00:00:00', '2030-01-01 00:00:00', '2026-01-01 00:00:00', '2030-01-01 00:00:00', 0, 1, NOW()),
  (7, '立减20元', 'DIRECT', 20.00, 0.00, NULL, 200, 0, 1,
   '2026-01-01 00:00:00', '2030-01-01 00:00:00', '2026-01-01 00:00:00', '2030-01-01 00:00:00', 0, 1, NOW()),
  (8, '秒杀·满200减100', 'FULL_REDUCTION', 100.00, 200.00, NULL, 10, 0, 1,
   '2026-01-01 00:00:00', '2030-01-01 00:00:00', '2026-01-01 00:00:00', '2030-01-01 00:00:00', 1, 1, NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name), type = VALUES(type), value = VALUES(value),
  min_spend = VALUES(min_spend), max_discount = VALUES(max_discount), total_count = VALUES(total_count),
  claimed_count = VALUES(claimed_count), per_user_limit = VALUES(per_user_limit),
  claim_start = VALUES(claim_start), claim_end = VALUES(claim_end),
  use_start = VALUES(use_start), use_end = VALUES(use_end), seckill = VALUES(seckill), status = VALUES(status);

-- ---------- 6. 示例历史订单（zhangsan 的终态订单，供「我的订单」展示，不占进行中库存） ----------
INSERT INTO orders
  (id, order_no, user_id, store_id, car_type_id, car_id, start_time, end_time, status,
   total_amount, discount_amount, pay_amount, coupon_id, pickup_info, return_info, create_time, update_time)
VALUES
  (1, 'TZ20260901001', 2, 1, 1, 1, '2026-09-01 10:00:00', '2026-09-03 10:00:00', 'SETTLED',
   600.00, 0.00, 600.00, NULL, '车牌:沪A10001 里程:0 油表:满 外观:完好', '里程:180 车损:否 超时费:0.00 额外费:0.00', '2026-09-01 09:50:00', '2026-09-03 11:00:00'),
  (2, 'TZ20260915002', 2, 2, 2, 11, '2026-09-15 09:00:00', '2026-09-16 09:00:00', 'SETTLED',
   500.00, 0.00, 500.00, NULL, '车牌:京A20001 里程:0 油表:满 外观:完好', '里程:120 车损:否 超时费:0.00 额外费:0.00', '2026-09-15 08:50:00', '2026-09-16 10:00:00'),
  (3, 'TZ20261001003', 2, 1, 3, NULL, '2026-10-01 09:00:00', '2026-10-05 09:00:00', 'CANCELLED',
   1400.00, 0.00, 1400.00, NULL, NULL, NULL, '2026-09-30 20:00:00', '2026-09-30 21:00:00'),
  (4, 'TZ20261020004', 2, 3, 5, 19, '2026-10-20 09:00:00', '2026-10-22 09:00:00', 'SETTLED',
   300.00, 10.00, 290.00, NULL, '车牌:粤A50001 里程:0 油表:满 外观:完好', '里程:150 车损:否 超时费:0.00 额外费:0.00', '2026-10-20 08:50:00', '2026-10-22 10:00:00')
ON DUPLICATE KEY UPDATE order_no = VALUES(order_no);

-- ---------- 7. 订单防重唯一索引修复（生成列：仅进行中订单参与唯一约束） ----------
-- 背景：原唯一索引 uk_user_cartype_start(user_id, car_type_id, start_time) 未区分订单状态，
--       导致订单取消后记录仍占用唯一键、用户无法重新下单（报「请勿重复下单」）。
-- 方案：加生成列 active_start —— 进行中订单=PENDING/CONFIRMED/IN_USE 时为 start_time，
--       终态(取消/已结算等)为 NULL（MySQL 唯一索引允许多个 NULL，不参与约束）。
-- 注意：本段 SQL 非幂等，重复执行会因列/索引已存在而报错，可忽略。
ALTER TABLE orders ADD COLUMN active_start DATETIME
  GENERATED ALWAYS AS (CASE WHEN status IN ('PENDING','CONFIRMED','IN_USE') THEN start_time ELSE NULL END) STORED;
ALTER TABLE orders DROP INDEX uk_user_cartype_start;
ALTER TABLE orders ADD UNIQUE KEY uk_user_cartype_start (user_id, car_type_id, active_start);
