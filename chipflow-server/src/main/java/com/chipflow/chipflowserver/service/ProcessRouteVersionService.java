
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProcessRouteVersionCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessRouteVersionUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessRouteVersion;

import java.util.List;

public interface ProcessRouteVersionService {

    List<ProcessRouteVersion> findByRouteId(Long routeId);

    ProcessRouteVersion findById(Long id);

    ProcessRouteVersion create(
            Long routeId,
            ProcessRouteVersionCreateDTO dto);

    ProcessRouteVersion update(
            Long id,
            ProcessRouteVersionUpdateDTO dto);

    void release(Long id);

    void obsolete(Long id);
}
