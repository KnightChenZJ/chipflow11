-- ==========================================
-- ChipFlow MES 数据库完整建表 SQL
-- 数据库: chipflow_mes (MySQL 8.0+)
-- ==========================================

CREATE DATABASE IF NOT EXISTS chipflow_mes
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE chipflow_mes;

-- ==========================================
-- 一、系统基础数据表 (V1)
-- ==========================================

-- 1. 系统用户
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- 2. 系统角色
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_code VARCHAR(50) NOT NULL UNIQUE,
    role_name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色';

-- 3. 用户角色关联
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联';

-- 4. 芯片产品
CREATE TABLE IF NOT EXISTS product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_code VARCHAR(50) NOT NULL UNIQUE,
    product_name VARCHAR(100) NOT NULL,
    product_type VARCHAR(50),
    specification VARCHAR(255),
    unit VARCHAR(20) NOT NULL DEFAULT '颗',
    status TINYINT NOT NULL DEFAULT 1,
    description TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='芯片产品';

-- 5. 生产线
CREATE TABLE IF NOT EXISTS production_line (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    line_code VARCHAR(50) NOT NULL UNIQUE,
    line_name VARCHAR(100) NOT NULL,
    workshop VARCHAR(100),
    capacity_per_day INT,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0停用',
    description VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产线';

-- 6. 生产设备
CREATE TABLE IF NOT EXISTS equipment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    equipment_code VARCHAR(50) NOT NULL UNIQUE,
    equipment_name VARCHAR(100) NOT NULL,
    equipment_type VARCHAR(50),
    manufacturer VARCHAR(100),
    model VARCHAR(100),
    production_line_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'IDLE' COMMENT 'IDLE空闲 RUNNING运行 MAINTENANCE维修 FAULT故障',
    last_maintenance_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_equipment_line FOREIGN KEY (production_line_id) REFERENCES production_line(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产设备';


-- ==========================================
-- 二、工艺路线管理表 (V2)
-- ==========================================

-- 7. 工艺路线
CREATE TABLE IF NOT EXISTS process_route (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    route_code VARCHAR(50) NOT NULL UNIQUE,
    route_name VARCHAR(100) NOT NULL,
    product_id BIGINT NOT NULL,
    description VARCHAR(500),
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_route_product FOREIGN KEY (product_id) REFERENCES product(id),
    INDEX idx_route_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工艺路线';

-- 8. 工艺路线版本
CREATE TABLE IF NOT EXISTS process_route_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    route_id BIGINT NOT NULL,
    version_no VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT草稿 RELEASED已发布 OBSOLETE已废弃',
    effective_from DATETIME,
    effective_to DATETIME,
    released_at DATETIME,
    description VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_route_version_route FOREIGN KEY (route_id) REFERENCES process_route(id),
    UNIQUE KEY uk_route_version (route_id, version_no),
    INDEX idx_route_version_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工艺路线版本';

-- 9. 工艺工序
CREATE TABLE IF NOT EXISTS process_step (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    route_version_id BIGINT NOT NULL,
    step_code VARCHAR(50) NOT NULL,
    step_name VARCHAR(100) NOT NULL,
    sequence_no INT NOT NULL,
    description VARCHAR(500),
    standard_duration_minutes INT,
    required_equipment_type VARCHAR(50),
    is_quality_checkpoint TINYINT NOT NULL DEFAULT 0 COMMENT '是否质量检测工序：1是 0否',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_step_route_version FOREIGN KEY (route_version_id) REFERENCES process_route_version(id),
    UNIQUE KEY uk_version_sequence (route_version_id, sequence_no),
    UNIQUE KEY uk_version_step_code (route_version_id, step_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工艺工序';


-- ==========================================
-- 三、生产执行与追溯表
-- ==========================================

-- 10. 生产工单
CREATE TABLE IF NOT EXISTS work_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_code VARCHAR(50) NOT NULL UNIQUE COMMENT '工单编号',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    route_id BIGINT COMMENT '工艺路线ID',
    route_version_id BIGINT NOT NULL COMMENT '工艺路线版本ID',
    production_line_id BIGINT COMMENT '生产线ID',
    planned_qty INT NOT NULL DEFAULT 0 COMMENT '计划数量',
    input_qty INT NOT NULL DEFAULT 0 COMMENT '投入数量',
    completed_qty INT NOT NULL DEFAULT 0 COMMENT '完工数量',
    good_qty INT NOT NULL DEFAULT 0 COMMENT '合格数量',
    defect_qty INT NOT NULL DEFAULT 0 COMMENT '不良数量',
    planned_start_at DATETIME COMMENT '计划开始时间',
    planned_end_at DATETIME COMMENT '计划结束时间',
    actual_start_at DATETIME COMMENT '实际开始时间',
    actual_end_at DATETIME COMMENT '实际结束时间',
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED' COMMENT '工单状态',
    description VARCHAR(500) COMMENT '备注描述',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_wo_product FOREIGN KEY (product_id) REFERENCES product(id),
    CONSTRAINT fk_wo_route FOREIGN KEY (route_id) REFERENCES process_route(id),
    CONSTRAINT fk_wo_route_version FOREIGN KEY (route_version_id) REFERENCES process_route_version(id),
    CONSTRAINT fk_wo_line FOREIGN KEY (production_line_id) REFERENCES production_line(id),
    INDEX idx_wo_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产工单';

-- 11. 生产批次
CREATE TABLE IF NOT EXISTS production_lot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    lot_code VARCHAR(50) NOT NULL UNIQUE COMMENT '生产批次编号',
    work_order_id BIGINT NOT NULL COMMENT '所属生产工单ID',
    planned_qty INT NOT NULL DEFAULT 0 COMMENT '批次计划数量',
    input_qty INT NOT NULL DEFAULT 0 COMMENT '实际投入数量',
    completed_qty INT NOT NULL DEFAULT 0 COMMENT '完工数量',
    good_qty INT NOT NULL DEFAULT 0 COMMENT '合格数量',
    defect_qty INT NOT NULL DEFAULT 0 COMMENT '不良数量',
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED待生产 IN_PROGRESS生产中 COMPLETED已完工 HOLD暂停',
    started_at DATETIME COMMENT '实际开始时间',
    completed_at DATETIME COMMENT '实际完成时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_lot_work_order FOREIGN KEY (work_order_id) REFERENCES work_order(id),
    INDEX idx_lot_work_order (work_order_id),
    INDEX idx_lot_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产批次';

-- 12. 生产轮次
CREATE TABLE IF NOT EXISTS production_round (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    lot_id BIGINT NOT NULL COMMENT '所属生产批次ID',
    round_no INT NOT NULL COMMENT '轮次编号：1、2、3……',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING、IN_PROGRESS、COMPLETED',
    planned_qty INT NOT NULL DEFAULT 0 COMMENT '本轮计划数量',
    input_qty INT NOT NULL DEFAULT 0 COMMENT '本轮首道工序投入数量',
    completed_qty INT NOT NULL DEFAULT 0 COMMENT '本轮末道工序完成数量',
    good_qty INT NOT NULL DEFAULT 0 COMMENT '本轮末道工序合格数量',
    defect_qty INT NOT NULL DEFAULT 0 COMMENT '本轮所有工序不良数量累计',
    started_at DATETIME,
    completed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_round_lot FOREIGN KEY (lot_id) REFERENCES production_lot(id),
    UNIQUE KEY uk_lot_round (lot_id, round_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产轮次';

-- 13. 工序作业任务
CREATE TABLE IF NOT EXISTS operation_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_code VARCHAR(50) NOT NULL UNIQUE COMMENT '任务编号',
    lot_id BIGINT NOT NULL COMMENT '生产批次ID',
    round_id BIGINT COMMENT '生产轮次ID',
    process_step_id BIGINT NOT NULL COMMENT '工艺工序ID',
    sequence_no INT NOT NULL DEFAULT 0 COMMENT '工序顺序',
    equipment_id BIGINT COMMENT '执行设备ID',
    planned_qty INT NOT NULL DEFAULT 0 COMMENT '计划数量',
    input_qty INT NOT NULL DEFAULT 0 COMMENT '投入数量',
    completed_qty INT NOT NULL DEFAULT 0 COMMENT '完工数量',
    good_qty INT NOT NULL DEFAULT 0 COMMENT '合格数量',
    defect_qty INT NOT NULL DEFAULT 0 COMMENT '不良数量',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT '任务状态',
    planned_start_at DATETIME,
    planned_end_at DATETIME,
    actual_start_at DATETIME,
    actual_end_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_lot FOREIGN KEY (lot_id) REFERENCES production_lot(id),
    CONSTRAINT fk_task_round FOREIGN KEY (round_id) REFERENCES production_round(id),
    CONSTRAINT fk_task_step FOREIGN KEY (process_step_id) REFERENCES process_step(id),
    CONSTRAINT fk_task_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    INDEX idx_task_lot (lot_id),
    INDEX idx_task_round (round_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工序作业任务';

-- 14. 生产报工记录
CREATE TABLE IF NOT EXISTS production_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    report_code VARCHAR(50) NOT NULL UNIQUE COMMENT '报工编号',
    operation_task_id BIGINT NOT NULL COMMENT '工序任务ID',
    operator_id BIGINT COMMENT '操作员ID',
    equipment_id BIGINT COMMENT '设备ID',
    input_qty INT NOT NULL DEFAULT 0 COMMENT '投入数量',
    completed_qty INT NOT NULL DEFAULT 0 COMMENT '完工数量',
    good_qty INT NOT NULL DEFAULT 0 COMMENT '合格数量',
    defect_qty INT NOT NULL DEFAULT 0 COMMENT '不良数量',
    shift_code VARCHAR(30) COMMENT '班次编号',
    started_at DATETIME,
    ended_at DATETIME,
    reported_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报工时间',
    remarks VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_report_task FOREIGN KEY (operation_task_id) REFERENCES operation_task(id),
    CONSTRAINT fk_report_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id),
    CONSTRAINT fk_report_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    INDEX idx_report_task (operation_task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产报工记录';

-- 15. 单颗芯片实例
CREATE TABLE IF NOT EXISTS chip (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chip_code VARCHAR(100) NOT NULL UNIQUE COMMENT '芯片唯一编码',
    lot_id BIGINT NOT NULL COMMENT '所属生产批次ID',
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED' COMMENT '芯片状态',
    current_step_id BIGINT COMMENT '当前所在工序ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_chip_lot FOREIGN KEY (lot_id) REFERENCES production_lot(id),
    CONSTRAINT fk_chip_step FOREIGN KEY (current_step_id) REFERENCES process_step(id),
    INDEX idx_chip_lot (lot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='单颗芯片';

-- 16. 芯片加工追溯记录
CREATE TABLE IF NOT EXISTS chip_process (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chip_id BIGINT NOT NULL COMMENT '芯片ID',
    operation_task_id BIGINT NOT NULL COMMENT '工序任务ID',
    production_report_id BIGINT COMMENT '报工记录ID',
    process_step_id BIGINT NOT NULL COMMENT '工艺工序ID',
    equipment_id BIGINT COMMENT '加工设备ID',
    operator_id BIGINT COMMENT '操作员ID',
    result VARCHAR(30) NOT NULL COMMENT '加工结果(PASS/FAIL等)',
    started_at DATETIME,
    completed_at DATETIME,
    processed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    process_parameters JSON COMMENT '工艺参数(JSON)',
    remarks VARCHAR(500) COMMENT '备注',
    CONSTRAINT fk_cp_chip FOREIGN KEY (chip_id) REFERENCES chip(id),
    CONSTRAINT fk_cp_task FOREIGN KEY (operation_task_id) REFERENCES operation_task(id),
    CONSTRAINT fk_cp_report FOREIGN KEY (production_report_id) REFERENCES production_report(id),
    CONSTRAINT fk_cp_step FOREIGN KEY (process_step_id) REFERENCES process_step(id),
    CONSTRAINT fk_cp_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    CONSTRAINT fk_cp_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id),
    INDEX idx_cp_chip (chip_id),
    INDEX idx_cp_task (operation_task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='芯片加工追溯记录';
