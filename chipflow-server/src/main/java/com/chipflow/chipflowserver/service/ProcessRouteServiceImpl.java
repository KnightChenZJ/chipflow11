package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProcessRouteCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessRouteUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessRoute;
import com.chipflow.chipflowserver.entity.Product;
import com.chipflow.chipflowserver.mapper.ProcessRouteMapper;
import com.chipflow.chipflowserver.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProcessRouteServiceImpl implements ProcessRouteService {

    private final ProcessRouteMapper processRouteMapper;
    private final ProductMapper productMapper;

    public ProcessRouteServiceImpl(
            ProcessRouteMapper processRouteMapper,
            ProductMapper productMapper) {
        this.processRouteMapper = processRouteMapper;
        this.productMapper = productMapper;
    }

    @Override
    public List<ProcessRoute> findAll() {
        return processRouteMapper.findAll();
    }

    @Override
    public ProcessRoute findById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("工艺路线ID不合法");
        }

        ProcessRoute route = processRouteMapper.findById(id);

        if (route == null) {
            throw new IllegalArgumentException("工艺路线不存在");
        }

        return route;
    }

    @Override
    @Transactional
    public ProcessRoute create(ProcessRouteCreateDTO dto) {

        String routeCode = dto.getRouteCode().trim();

        // 检查产品是否存在
        Product product = productMapper.findById(dto.getProductId());

        if (product == null) {
            throw new IllegalArgumentException("关联产品不存在");
        }

        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new IllegalArgumentException("不能关联已停用的产品");
        }

        // 检查路线编号是否重复
        if (processRouteMapper.findByRouteCode(routeCode) != null) {
            throw new IllegalArgumentException("工艺路线编号已经存在");
        }

        ProcessRoute route = new ProcessRoute();

        route.setRouteCode(routeCode);
        route.setRouteName(dto.getRouteName().trim());
        route.setProductId(dto.getProductId());
        route.setDescription(dto.getDescription());

        processRouteMapper.insert(route);

        return processRouteMapper.findById(route.getId());
    }

    @Override
    @Transactional
    public ProcessRoute update(Long id, ProcessRouteUpdateDTO dto) {

        ProcessRoute route = findById(id);

        if (route.getStatus() == 0) {
            throw new IllegalArgumentException("已停用的工艺路线不能修改");
        }

        // 检查产品
        Product product = productMapper.findById(dto.getProductId());

        if (product == null) {
            throw new IllegalArgumentException("关联产品不存在");
        }

        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new IllegalArgumentException("不能关联已停用的产品");
        }

        String routeCode = dto.getRouteCode().trim();

        // 检查编号是否被其他路线使用
        ProcessRoute existing =
                processRouteMapper.findByRouteCode(routeCode);

        if (existing != null && !existing.getId().equals(id)) {
            throw new IllegalArgumentException("工艺路线编号已被其他路线使用");
        }

        route.setRouteCode(routeCode);
        route.setRouteName(dto.getRouteName().trim());
        route.setProductId(dto.getProductId());
        route.setDescription(dto.getDescription());
        route.setStatus(dto.getStatus());

        processRouteMapper.update(route);

        return processRouteMapper.findById(id);
    }

    @Override
    @Transactional
    public void disable(Long id) {

        ProcessRoute route = findById(id);

        if (route.getStatus() == 0) {
            throw new IllegalArgumentException("工艺路线已经停用");
        }

        processRouteMapper.disableById(id);
    }
}