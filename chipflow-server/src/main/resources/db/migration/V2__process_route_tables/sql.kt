
-- ==========================================
-- ChipFlow V2：工艺路线管理
-- ==========================================

-- 1. 工艺路线
CREATE TABLE process_route (
id BIGINT PRIMARY KEY AUTO_INCREMENT,
route_code VARCHAR(50) NOT NULL UNIQUE,
route_name VARCHAR(100) NOT NULL,
product_id BIGINT NOT NULL,
description VARCHAR(500),
status TINYINT NOT NULL DEFAULT 1
COMMENT '1启用 0停用',
created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
ON UPDATE CURRENT_TIMESTAMP,

CONSTRAINT fk_route_product
FOREIGN KEY (product_id) REFERENCES product(id),

INDEX idx_route_product (product_id)
) COMMENT='工艺路线';

-- 2. 工艺路线版本
CREATE TABLE process_route_version (
id BIGINT PRIMARY KEY AUTO_INCREMENT,
route_id BIGINT NOT NULL,
version_no VARCHAR(20) NOT NULL,
status VARCHAR(20) NOT NULL DEFAULT 'DRAFT'
COMMENT 'DRAFT草稿 RELEASED已发布 OBSOLETE已废弃',
effective_from DATETIME,
effective_to DATETIME,
released_at DATETIME,
description VARCHAR(500),
created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
ON UPDATE CURRENT_TIMESTAMP,

CONSTRAINT fk_route_version_route
FOREIGN KEY (route_id) REFERENCES process_route(id),

UNIQUE KEY uk_route_version (route_id, version_no),
INDEX idx_route_version_status (status)
) COMMENT='工艺路线版本';

-- 3. 工艺工序
CREATE TABLE process_step (
id BIGINT PRIMARY KEY AUTO_INCREMENT,
route_version_id BIGINT NOT NULL,
step_code VARCHAR(50) NOT NULL,
step_name VARCHAR(100) NOT NULL,
sequence_no INT NOT NULL,
description VARCHAR(500),
standard_duration_minutes INT,
required_equipment_type VARCHAR(50),
is_quality_checkpoint TINYINT NOT NULL DEFAULT 0
COMMENT '是否质量检测工序：1是 0否',
created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
ON UPDATE CURRENT_TIMESTAMP,

CONSTRAINT fk_step_route_version
FOREIGN KEY (route_version_id)
REFERENCES process_route_version(id),

UNIQUE KEY uk_version_sequence (route_version_id, sequence_no),
UNIQUE KEY uk_version_step_code (route_version_id, step_code)
) COMMENT='工艺工序';
