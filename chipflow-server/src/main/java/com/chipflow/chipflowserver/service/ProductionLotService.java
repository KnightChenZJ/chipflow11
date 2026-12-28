package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProductionLotCreateDTO;
import com.chipflow.chipflowserver.dto.ProductionLotUpdateDTO;
import com.chipflow.chipflowserver.entity.ProductionLot;

import java.util.List;

public interface ProductionLotService {

    List<ProductionLot> findAll();

    List<ProductionLot> findByWorkOrderId(Long workOrderId);

    ProductionLot findById(Long id);

    ProductionLot create(ProductionLotCreateDTO dto);

    ProductionLot update(Long id, ProductionLotUpdateDTO dto);

    void startProduction(Long id);

    void hold(Long id);

    void resume(Long id);

    void delete(Long id);
}