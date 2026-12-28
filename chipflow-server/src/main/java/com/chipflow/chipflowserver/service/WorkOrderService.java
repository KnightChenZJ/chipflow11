
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.WorkOrderCreateDTO;
import com.chipflow.chipflowserver.dto.WorkOrderUpdateDTO;
import com.chipflow.chipflowserver.entity.WorkOrder;

import java.util.List;

public interface WorkOrderService {

    List<WorkOrder> findAll();

    WorkOrder findById(Long id);

    WorkOrder create(WorkOrderCreateDTO dto);

    WorkOrder update(Long id, WorkOrderUpdateDTO dto);

    void startProduction(Long id);

    void cancel(Long id);
}
