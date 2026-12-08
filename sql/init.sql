CREATE DATABASE IF NOT EXISTS smart_eldercare
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE smart_eldercare;

-- 1. 长者档案表（对应介护系统「利用者基本情报」）
DROP TABLE IF EXISTS service_booking;
DROP TABLE IF EXISTS care_record;
DROP TABLE IF EXISTS elder_profile;

CREATE TABLE elder_profile (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键自增ID',
    elder_name      VARCHAR(50)  NOT NULL COMMENT '老人姓名',
    birth_date      DATE         NOT NULL COMMENT '出生日期（演示 @JsonFormat 日期格式化）',
    care_level      TINYINT      NOT NULL DEFAULT 1 COMMENT '护理等级：1-自理，2-半失能，3-全失能',
    emergency_phone VARCHAR(20)  NOT NULL COMMENT '家属紧急联系电话',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '在院/居家状态：1-正常照护，0-已退住',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建档时间',
    PRIMARY KEY (id),
    INDEX idx_elder_name_care_level (elder_name, care_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='长者档案表';

-- 2. 护理服务记录表（对应介护系统「介护实绩记录」与民政监管「服务留痕」）
CREATE TABLE care_record (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键自增ID',
    elder_id     BIGINT       NOT NULL COMMENT '关联老人ID',
    nurse_name   VARCHAR(50)  NOT NULL COMMENT '执行护理员姓名',
    service_item VARCHAR(100) NOT NULL COMMENT '护理项目（如：助浴、测血压、翻身护理、送餐）',
    service_time DATETIME     NOT NULL COMMENT '服务执行时间',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '护理观察备注（异常体征留痕）',
    PRIMARY KEY (id),
    INDEX idx_care_record_elder_time (elder_id, service_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='护理服务记录表';

-- 3. 养老服务预约表（居家上门护理/配餐/康复预约）
CREATE TABLE service_booking (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键自增ID',
    elder_id    BIGINT      NOT NULL COMMENT '关联老人ID',
    book_type   TINYINT     NOT NULL COMMENT '预约类型：1-上门助医，2-营养配餐，3-康复理疗',
    book_date   DATE        NOT NULL COMMENT '预约日期',
    time_slot   VARCHAR(30) NOT NULL COMMENT '预约时段（如 09:00-10:00）',
    book_status TINYINT     NOT NULL DEFAULT 0 COMMENT '状态：0-待确认，1-已完成，2-已取消',
    PRIMARY KEY (id),
    INDEX idx_booking_elder_date (elder_id, book_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='养老服务预约表';

-- 初始化演示数据
INSERT INTO elder_profile (elder_name, birth_date, care_level, emergency_phone, status) VALUES
('张建国', '1945-03-18', 2, '13853101234', 1),
('李秀兰', '1939-11-05', 3, '13953105678', 1),
('王德发', '1950-07-22', 1, '13753109012', 1);

INSERT INTO care_record (elder_id, nurse_name, service_item, service_time, remark) VALUES
(1, '刘护士', '测血压', '2026-12-04 09:15:00', '血压 132/82 mmHg，精神状态良好'),
(1, '刘护士', '助浴',   '2026-12-05 10:30:00', '水温适中，皮肤无红肿异常'),
(2, '陈护理员', '翻身护理', '2026-12-05 14:00:00', '每两小时翻身一次，无压疮风险');

INSERT INTO service_booking (elder_id, book_type, book_date, time_slot, book_status) VALUES
(1, 1, '2026-12-06', '09:00-10:00', 0),
(2, 3, '2026-12-06', '14:00-15:00', 0);
