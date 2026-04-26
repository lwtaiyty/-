-- ============================================
-- 云南省企业就业失业数据采集系统 - 数据库初始化脚本
-- 数据库名: employment_db
-- 创建日期: 2026-04-26
-- 团队: 软工第六组
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS employment_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE employment_db;

-- ============================================
-- 1. 地区编码表
-- ============================================
DROP TABLE IF EXISTS region;
CREATE TABLE region (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    region_code VARCHAR(20) NOT NULL UNIQUE COMMENT '地区编码',
    region_name VARCHAR(50) NOT NULL COMMENT '地区名称',
    parent_code VARCHAR(20) DEFAULT NULL COMMENT '父级编码',
    region_level TINYINT NOT NULL COMMENT '层级(1-地市,2-市县,3-区域)',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地区编码表';

-- 插入云南省地区数据
INSERT INTO region (region_code, region_name, parent_code, region_level, sort_order) VALUES
('530000', '云南省', NULL, 1, 1),
('530100', '昆明市', '530000', 1, 1),
('530300', '曲靖市', '530000', 1, 2),
('530400', '玉溪市', '530000', 1, 3),
('530500', '保山市', '530000', 1, 4),
('530600', '昭通市', '530000', 1, 5),
('530700', '丽江市', '530000', 1, 6),
('530800', '普洱市', '530000', 1, 7),
('530900', '临沧市', '530000', 1, 8),
('532300', '楚雄彝族自治州', '530000', 1, 9),
('532500', '红河哈尼族彝族自治州', '530000', 1, 10),
('532600', '文山壮族苗族自治州', '530000', 1, 11),
('532700', '西双版纳傣族自治州', '530000', 1, 12),
('532800', '大理白族自治州', '530000', 1, 13),
('532900', '德宏傣族景颇族自治州', '530000', 1, 14),
('533100', '怒江傈僳族自治州', '530000', 1, 15),
('533300', '迪庆藏族自治州', '530000', 1, 16);

-- ============================================
-- 2. 用户表
-- ============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    password VARCHAR(200) NOT NULL COMMENT '登录密码(MD5加密)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    user_type VARCHAR(20) NOT NULL COMMENT '用户类型(ENTERPRISE-企业,CITY-市,PROVINCE-省)',
    region_code VARCHAR(20) DEFAULT NULL COMMENT '所属地区编码',
    enterprise_id BIGINT DEFAULT NULL COMMENT '关联企业ID(企业用户)',
    status TINYINT DEFAULT 1 COMMENT '状态(0-禁用,1-正常)',
    error_count INT DEFAULT 0 COMMENT '连续错误次数',
    locked_until TIMESTAMP NULL COMMENT '锁定截止时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
    INDEX idx_user_type (user_type),
    INDEX idx_region (region_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 插入默认用户(密码均为: Admin123)
INSERT INTO sys_user (username, password, real_name, user_type, region_code, status) VALUES
('admin', 'E10ADC3949BA59ABBE56E057F20F883E', '系统管理员', 'PROVINCE', '530000', 1),
('kunming_admin', 'E10ADC3949BA59ABBE56E057F20F883E', '昆明市管理员', 'CITY', '530100', 1),
('qujing_admin', 'E10ADC3949BA59ABBE56E057F20F883E', '曲靖市管理员', 'CITY', '530300', 1),
('enterprise001', 'E10ADC3949BA59ABBE56E057F20F883E', '昆明制药厂', 'ENTERPRISE', '530100', 1),
('enterprise002', 'E10ADC3949BA59ABBE56E057F20F883E', '曲靖矿业公司', 'ENTERPRISE', '530300', 1);

-- ============================================
-- 3. 企业备案信息表
-- ============================================
DROP TABLE IF EXISTS enterprise;
CREATE TABLE enterprise (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '关联用户ID',
    org_code VARCHAR(20) NOT NULL UNIQUE COMMENT '组织机构代码',
    enterprise_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    enterprise_nature VARCHAR(50) COMMENT '企业性质',
    industry VARCHAR(50) COMMENT '所属行业',
    main_business TEXT COMMENT '主要经营业务',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_address VARCHAR(200) COMMENT '联系地址',
    postal_code VARCHAR(10) COMMENT '邮政编码',
    phone VARCHAR(30) COMMENT '联系电话',
    fax VARCHAR(30) COMMENT '传真',
    email VARCHAR(100) COMMENT '电子邮箱',
    region_code VARCHAR(20) NOT NULL COMMENT '所属地区编码',
    archive_period VARCHAR(20) COMMENT '建档期',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '备案状态(PENDING-待审核,APPROVED-已通过,REJECTED-已退回)',
    reject_reason TEXT COMMENT '退回原因',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    audit_time TIMESTAMP NULL COMMENT '审核时间',
    audit_user_id BIGINT NULL COMMENT '审核人ID',
    INDEX idx_user (user_id),
    INDEX idx_org_code (org_code),
    INDEX idx_status (status),
    INDEX idx_region (region_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业备案信息表';

-- 插入测试企业数据
INSERT INTO enterprise (user_id, org_code, enterprise_name, enterprise_nature, industry, main_business, contact_person, region_code, status) VALUES
(4, '91530112MA6K5L1T2J', '昆明制药厂', '国有企业', '医药制造业', '药品生产与销售', '张经理', '530100', 'APPROVED'),
(5, '91530300MA6K8M2R3P', '曲靖矿业公司', '民营企业', '采矿业', '煤炭开采与加工', '李经理', '530300', 'APPROVED');

-- ============================================
-- 4. 调查期表
-- ============================================
DROP TABLE IF EXISTS survey_period;
CREATE TABLE survey_period (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    period_name VARCHAR(50) NOT NULL COMMENT '调查期名称',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态(ACTIVE-进行中,ENDED-已结束,UPCOMING-未开始)',
    create_user_id BIGINT NOT NULL COMMENT '创建人ID',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调查期表';

-- 插入测试调查期
INSERT INTO survey_period (period_name, start_time, end_time, status, create_user_id) VALUES
('2026年4月', '2026-04-01 00:00:00', '2026-04-30 23:59:59', 'ACTIVE', 1),
('2026年3月', '2026-03-01 00:00:00', '2026-03-31 23:59:59', 'ENDED', 1),
('2026年5月', '2026-05-01 00:00:00', '2026-05-31 23:59:59', 'UPCOMING', 1);

-- ============================================
-- 5. 就业失业数据填报表
-- ============================================
DROP TABLE IF EXISTS data_report;
CREATE TABLE data_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    enterprise_id BIGINT NOT NULL COMMENT '企业ID',
    survey_period_id BIGINT NOT NULL COMMENT '调查期ID',
    archive_employment INT NOT NULL COMMENT '建档期就业人数',
    survey_employment INT NOT NULL COMMENT '调查期就业人数',
    other_reason TEXT COMMENT '其他原因说明',
    main_reason VARCHAR(100) COMMENT '主要原因',
    main_reason_desc TEXT COMMENT '主要原因说明',
    second_reason VARCHAR(100) COMMENT '次要原因',
    second_reason_desc TEXT COMMENT '次要原因说明',
    third_reason VARCHAR(100) COMMENT '第三原因',
    third_reason_desc TEXT COMMENT '第三原因说明',
    data_status VARCHAR(20) DEFAULT 'UNSUBMITTED' COMMENT '数据状态(UNSUBMITTED-未上报,REVIEWING-审核中,CITY_APPROVED-市已审核,PROVINCE_APPROVED-省已终审,REJECTED-已退回)',
    city_audit_time TIMESTAMP NULL COMMENT '市审核时间',
    city_audit_user_id BIGINT NULL COMMENT '市审核人',
    city_reject_reason TEXT COMMENT '市退回原因',
    province_audit_time TIMESTAMP NULL COMMENT '省审核时间',
    province_audit_user_id BIGINT NULL COMMENT '省审核人',
    province_reject_reason TEXT COMMENT '省退回原因',
    submit_time TIMESTAMP NULL COMMENT '提交时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_enterprise_period (enterprise_id, survey_period_id),
    INDEX idx_survey_period (survey_period_id),
    INDEX idx_data_status (data_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就业失业数据填报表';

-- 插入测试填报数据
INSERT INTO data_report (enterprise_id, survey_period_id, archive_employment, survey_employment, data_status, submit_time) VALUES
(1, 2, 500, 480, 'PROVINCE_APPROVED', '2026-03-15 10:30:00'),
(2, 2, 300, 280, 'PROVINCE_APPROVED', '2026-03-16 14:20:00');

-- ============================================
-- 6. 就业人数减少类型表(多选关联表)
-- ============================================
DROP TABLE IF EXISTS reduction_type;
CREATE TABLE reduction_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    report_id BIGINT NOT NULL COMMENT '填报记录ID',
    reduction_type VARCHAR(50) NOT NULL COMMENT '减少类型',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_report (report_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就业人数减少类型表';

-- 减少类型字典
DROP TABLE IF EXISTS reduction_type_dict;
CREATE TABLE reduction_type_dict (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type_code VARCHAR(50) NOT NULL UNIQUE COMMENT '类型代码',
    type_name VARCHAR(100) NOT NULL COMMENT '类型名称',
    sort_order INT DEFAULT 0 COMMENT '排序'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='减少类型字典表';

INSERT INTO reduction_type_dict (type_code, type_name, sort_order) VALUES
('CLOSURE', '关闭破产', 1),
('SUSPENSION', '停业整顿', 2),
('LAYOFF', '经济性裁员', 3),
('BUSINESS_TRANSFER', '业务转移', 4),
('NATURAL_DECREASE', '自然减员', 5),
('CONTRACT_TERMINATION', '正常解除或终止劳动合同', 6),
('INTERNATIONAL_FACTOR', '国际因素变化影响', 7),
('NATURAL_DISASTER', '自然灾害', 8),
('MAJOR_EVENT', '重大事件影响', 9),
('OTHER', '其他', 10);

-- ============================================
-- 7. 通知公告表
-- ============================================
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(100) NOT NULL COMMENT '通知标题',
    content TEXT NOT NULL COMMENT '通知内容',
    publish_user_id BIGINT NOT NULL COMMENT '发布人ID',
    publish_user_name VARCHAR(50) COMMENT '发布人姓名',
    publish_user_type VARCHAR(20) COMMENT '发布人类型',
    region_code VARCHAR(20) COMMENT '发布单位所属地区(省为空,市为地市编码)',
    notice_level VARCHAR(20) DEFAULT 'PROVINCE' COMMENT '通知级别(PROVINCE-省级,CITY-市级)',
    status VARCHAR(20) DEFAULT 'PUBLISHED' COMMENT '状态(PUBLISHED-已发布,DRAFT-草稿,DELETED-已删除)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_publish_user (publish_user_id),
    INDEX idx_region (region_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

-- 插入测试通知
INSERT INTO notice (title, content, publish_user_id, publish_user_name, publish_user_type, notice_level) VALUES
('关于开展2026年4月就业失业数据上报工作的通知', '各相关企业：根据工作安排，现启动2026年4月就业失业数据上报工作，请各企业于4月1日至4月30日期间完成数据填报上报。', 1, '系统管理员', 'PROVINCE', 'PROVINCE'),
('昆明市关于数据审核的补充说明', '昆明市各企业：近期数据审核中发现部分数据填写不规范，请严格按照要求填报。', 2, '昆明市管理员', 'CITY', 'CITY');

-- ============================================
-- 8. 操作日志表
-- ============================================
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '操作用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    user_type VARCHAR(20) NOT NULL COMMENT '用户类型',
    operation_module VARCHAR(50) COMMENT '操作模块',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_desc TEXT COMMENT '操作描述',
    operation_result VARCHAR(20) DEFAULT 'SUCCESS' COMMENT '操作结果(SUCCESS-成功,FAIL-失败)',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    request_params TEXT COMMENT '请求参数',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================
-- 9. 登录日志表
-- ============================================
DROP TABLE IF EXISTS login_log;
CREATE TABLE login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    login_status VARCHAR(20) NOT NULL COMMENT '登录状态(SUCCESS-成功,FAIL-失败,LOCKED-锁定)',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent TEXT COMMENT '浏览器信息',
    error_message VARCHAR(200) COMMENT '错误信息',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- ============================================
-- 10. 就业失业原因分类表
-- ============================================
DROP TABLE IF EXISTS reason_category;
CREATE TABLE reason_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    reason_code VARCHAR(50) NOT NULL UNIQUE COMMENT '原因代码',
    reason_name VARCHAR(100) NOT NULL COMMENT '原因名称',
    super_reason VARCHAR(100) DEFAULT '无' COMMENT '上级原因',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就业失业原因分类表';

INSERT INTO reason_category (reason_code, reason_name, super_reason, sort_order) VALUES
('INDUSTRY_ADJUST', '产业结构调整', '无', 1),
('TECH_REFORM', '重大技术改革', '无', 2),
('ELIMINATE_BACKWARD', '节能减排、淘汰落后产能', '无', 3),
('ORDER_SHORTAGE', '订单不足', '无', 4),
('MATERIAL_PRICE', '原材料涨价', '无', 5),
('COST_RISING', '工资、社保等用工成本上升', '无', 6),
('FUND_DIFFICULTY', '经营资金困难', '无', 7),
('TAX_POLICY', '税收政策变化', '无', 8),
('SEASONAL_EMPLOYMENT', '季节性用工', '无', 9),
('OTHER', '其他', '无', 10),
('VOLUNTARY_LEAVE', '自行离职', '其他', 11),
('TRANSFER', '工作调动、企业内部调剂', '其他', 12),
('LABOR_TRANSFER', '劳动关系转移、劳务派遣', '其他', 13),
('RETIRE', '退休', '自然减员', 14),
('RESIGN', '退职', '自然减员', 15),
('DEATH', '死亡', '自然减员', 16),
('NATURAL_DECREASE', '自然减员', '无', 17),
('INTERNATIONAL', '国际因素变化', '无', 18),
('RECRUIT_DIFFICULTY', '招不上人来', '其他', 19);

-- ============================================
-- 11. 数据修改记录表
-- ============================================
DROP TABLE IF EXISTS data_modify_log;
CREATE TABLE data_modify_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    report_id BIGINT NOT NULL COMMENT '填报记录ID',
    modify_user_id BIGINT NOT NULL COMMENT '修改人ID',
    modify_user_name VARCHAR(50) NOT NULL COMMENT '修改人姓名',
    modify_reason TEXT NOT NULL COMMENT '修改原因',
    old_data TEXT COMMENT '修改前数据(JSON)',
    new_data TEXT COMMENT '修改后数据(JSON)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_report (report_id),
    INDEX idx_modify_user (modify_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据修改记录表';

-- ============================================
-- 12. 部级上报记录表
-- ============================================
DROP TABLE IF EXISTS ministry_report_log;
CREATE TABLE ministry_report_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    survey_period_id BIGINT NOT NULL COMMENT '调查期ID',
    report_user_id BIGINT NOT NULL COMMENT '上报人ID',
    report_count INT DEFAULT 0 COMMENT '上报数据条数',
    report_status VARCHAR(20) DEFAULT 'SUCCESS' COMMENT '上报状态(SUCCESS-成功,FAIL-失败)',
    response_message TEXT COMMENT '响应消息',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_survey_period (survey_period_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部级上报记录表';

-- ============================================
-- 完成提示
-- ============================================
SELECT '数据库初始化完成!' AS result;
