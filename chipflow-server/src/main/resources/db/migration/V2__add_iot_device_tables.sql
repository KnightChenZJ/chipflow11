CREATE TABLE equipment_iot_binding (
                                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                       equipment_id BIGINT NOT NULL,
                                       iot_product_id VARCHAR(128) NOT NULL,
                                       iot_device_id VARCHAR(128) NOT NULL,
                                       iot_node_id VARCHAR(128) NOT NULL,
                                       online_status VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
                                       last_seen_at DATETIME(3),
                                       created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                                           ON UPDATE CURRENT_TIMESTAMP,

                                       UNIQUE KEY uk_iot_equipment (equipment_id),
                                       UNIQUE KEY uk_iot_device (iot_device_id),

                                       CONSTRAINT fk_iot_equipment
                                           FOREIGN KEY (equipment_id)
                                               REFERENCES equipment(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE equipment_telemetry (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     equipment_id BIGINT NOT NULL,
                                     iot_device_id VARCHAR(128) NOT NULL,
                                     service_id VARCHAR(64) NOT NULL,
                                     properties JSON NOT NULL,
                                     event_time DATETIME(3),
                                     received_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),

                                     INDEX idx_telemetry_equipment_time (
        equipment_id,
        event_time
    ),

                                     INDEX idx_telemetry_device_time (
        iot_device_id,
        event_time
    ),

                                     CONSTRAINT fk_telemetry_equipment
                                         FOREIGN KEY (equipment_id)
                                             REFERENCES equipment(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;