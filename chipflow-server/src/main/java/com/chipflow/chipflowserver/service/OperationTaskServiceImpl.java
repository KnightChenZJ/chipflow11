package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.OperationTask;
import com.chipflow.chipflowserver.mapper.OperationTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OperationTaskServiceImpl implements OperationTaskService {

    private final OperationTaskMapper operationTaskMapper;

    @Override
    public List<OperationTask> findByLotId(Long lotId) {

        return operationTaskMapper.findByLotId(lotId);
    }
}