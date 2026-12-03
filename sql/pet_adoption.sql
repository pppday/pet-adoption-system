-- =============================================================
-- 宠物领养管理系统 · 建库建表与初始化测试数据脚本
-- 作者：赵岚（202401150336，2024级软件工程3班）
-- 数据库：pet_adoption（兼容作业一表结构，支持重复执行初始化）
-- 字符集：utf8mb4
-- =============================================================

CREATE DATABASE IF NOT EXISTS pet_adoption
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pet_adoption;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS pet_health;
DROP TABLE IF EXISTS adoption_record;
DROP TABLE IF EXISTS pet;
DROP TABLE IF EXISTS adopter;
DROP TABLE IF EXISTS pet_category;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 宠物品类表（与 pet 构成 1:N 一对多关系）
CREATE TABLE pet_category (
  id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '品类编号',
  name        VARCHAR(50) NOT NULL COMMENT '品类名称',
  description VARCHAR(255) COMMENT '品类描述'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物品类表';

-- 2. 宠物表（外键 category_id -> pet_category.id）
CREATE TABLE pet (
  id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '宠物编号',
  name        VARCHAR(50) NOT NULL COMMENT '宠物名字',
  category_id INT NOT NULL COMMENT '所属品类编号',
  breed       VARCHAR(50) COMMENT '品种',
  age         INT COMMENT '年龄(岁)',
  gender      CHAR(2) COMMENT '性别：公/母',
  status      VARCHAR(20) DEFAULT '待领养' COMMENT '状态：待领养/已领养',
  intake_date DATE COMMENT '入园日期',
  CONSTRAINT fk_pet_category FOREIGN KEY (category_id) REFERENCES pet_category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物表';

-- 3. 领养人表（与 pet 通过 adoption_record 构成 M:N 多对多关系）
CREATE TABLE adopter (
  id      INT PRIMARY KEY AUTO_INCREMENT COMMENT '领养人编号',
  name    VARCHAR(50) NOT NULL COMMENT '姓名',
  gender  CHAR(2) COMMENT '性别',
  phone   VARCHAR(20) COMMENT '联系电话',
  address VARCHAR(255) COMMENT '家庭住址',
  id_card VARCHAR(20) COMMENT '身份证号'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='领养人表';

-- 4. 领养记录表（中间表：连接 pet 与 adopter）
CREATE TABLE adoption_record (
  id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '记录编号',
  pet_id     INT NOT NULL COMMENT '宠物编号',
  adopter_id INT NOT NULL COMMENT '领养人编号',
  adopt_date DATE COMMENT '领养日期',
  staff_name VARCHAR(50) COMMENT '经办人',
  remark     VARCHAR(255) COMMENT '备注',
  CONSTRAINT fk_record_pet FOREIGN KEY (pet_id) REFERENCES pet (id),
  CONSTRAINT fk_record_adopter FOREIGN KEY (adopter_id) REFERENCES adopter (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='领养记录表';

-- 5. 宠物健康档案表（与 pet 构成 1:1 一对一关系：pet_id 既是主键又是外键）
CREATE TABLE pet_health (
  pet_id       INT PRIMARY KEY COMMENT '宠物编号',
  vaccine_done TINYINT(1) DEFAULT 0 COMMENT '是否完成疫苗：1是/0否',
  sterilized   TINYINT(1) DEFAULT 0 COMMENT '是否绝育：1是/0否',
  health_note  VARCHAR(255) COMMENT '健康备注',
  check_date   DATE COMMENT '体检日期',
  CONSTRAINT fk_health_pet FOREIGN KEY (pet_id) REFERENCES pet (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物健康档案表';

-- ============ 初始化测试数据 ============

INSERT INTO pet_category (name, description) VALUES
('犬类', '忠诚活泼，喜欢户外运动，适合家庭陪伴与互动'),
('猫类', '独立温顺，安静整洁，适合城市公寓饲养'),
('小型宠物', '仓鼠、垂耳兔、豚鼠等，空间占用小、饲养成本低'),
('鸟类与爬宠', '虎皮鹦鹉、玄凤鹦鹉、陆龟等特色伴侣宠物');

INSERT INTO pet (name, category_id, breed, age, gender, status, intake_date) VALUES
('旺财', 1, '中华田园犬', 2, '公', '待领养', '2026-03-10'),
('豆豆', 1, '金毛巡回犬', 1, '母', '已领养', '2026-02-18'),
('柯基球', 1, '威尔士柯基', 2, '公', '已领养', '2026-04-12'),
('咪咪', 2, '中华橘猫', 3, '母', '待领养', '2026-04-02'),
('雪球', 2, '布偶猫', 1, '公', '待领养', '2026-05-20'),
('墨墨', 2, '英短蓝猫', 2, '公', '已领养', '2026-05-28'),
('小灰', 3, '荷兰垂耳兔', 1, '公', '已领养', '2026-06-11'),
('奶糖', 3, '金丝熊仓鼠', 1, '母', '待领养', '2026-07-01'),
('翠翠', 4, '玄凤鹦鹉', 1, '母', '待领养', '2026-08-05');

INSERT INTO adopter (name, gender, phone, address, id_card) VALUES
('张伟', '男', '13800001111', '长沙市岳麓区枫林路88号', '430100199001011234'),
('李娜', '女', '13900002222', '长沙市天心区芙蓉南路66号', '430100199205125678'),
('王强', '男', '13700003333', '长沙市开福区湘江北路99号', '430100198811309012'),
('周敏', '女', '13600004444', '长沙市雨花区韶山中路120号', '430100199508193456'),
('赵明远', '男', '13500005555', '长沙市芙蓉区五一大道208号', '430100199304227890');

INSERT INTO adoption_record (pet_id, adopter_id, adopt_date, staff_name, remark) VALUES
(2, 1, '2026-08-15', '陈老师', '首次领养，居家有院子，需月度回访'),
(6, 1, '2026-09-05', '陈老师', '老领养人二次领养猫咪陪伴，审核通过'),
(7, 2, '2026-09-02', '陈老师', '领养人有小型宠物饲养经验'),
(2, 3, '2026-09-20', '刘老师', '历史寄养转接登记示例（体现多对多关系）'),
(3, 4, '2026-10-08', '刘老师', '已完成上门家访与养宠协议签署');

INSERT INTO pet_health (pet_id, vaccine_done, sterilized, health_note, check_date) VALUES
(1, 1, 0, '体格健壮，狂犬与四联疫苗及体外驱虫均已完成', '2026-09-10'),
(2, 1, 1, '疫苗齐全，已完成绝育手术，术后恢复极佳', '2026-08-20'),
(3, 1, 1, '关节与心肺检查正常，已绝育并植入芯片', '2026-09-25'),
(4, 1, 0, '轻微泪痕，建议低盐清淡猫粮调理', '2026-09-12'),
(5, 0, 0, '幼猫阶段，已完成首针猫三联，待打加强针', '2026-09-15'),
(6, 1, 1, '毛发顺滑，血常规各项指标正常', '2026-08-30'),
(7, 1, 0, '牙齿磨损正常，肠胃健康活泼', '2026-09-01');
