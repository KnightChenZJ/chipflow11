package com.chipflow.chipflowserver.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ChipView extends Chip {
    private String lotCode;
    private Long workOrderId;
    private String workOrderCode;
    private String productName;
}
