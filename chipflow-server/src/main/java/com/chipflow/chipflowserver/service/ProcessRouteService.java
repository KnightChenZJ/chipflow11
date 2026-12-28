package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProcessRouteCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessRouteUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessRoute;

import java.util.List;

public interface ProcessRouteService {

    List<ProcessRoute> findAll();

    ProcessRoute findById(Long id);

    ProcessRoute create(ProcessRouteCreateDTO dto);

    ProcessRoute update(Long id, ProcessRouteUpdateDTO dto);

    void disable(Long id);
}