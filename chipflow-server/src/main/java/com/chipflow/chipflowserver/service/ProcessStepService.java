
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProcessStepCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessStepUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessStep;

import java.util.List;

public interface ProcessStepService {

    List<ProcessStep> findByRouteVersionId(Long routeVersionId);

    ProcessStep create(
            Long routeVersionId,
            ProcessStepCreateDTO dto);

    ProcessStep update(Long id, ProcessStepUpdateDTO dto);

    void delete(Long id);
}
