
package com.chipflow.chipflowserver.dto;

import lombok.Data;

@Data
public class StartMaintenanceRequest {

    /**
     * 维护类型
     * 例如：日常保养、定期检修、故障检修
     */
    private String maintenanceType;

    /**
     * 维护原因
     */
    private String maintenanceReason;

    /**
     * 维护内容
     */
    private String maintenanceContent;
}
