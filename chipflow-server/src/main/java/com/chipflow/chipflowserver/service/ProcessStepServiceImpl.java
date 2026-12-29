
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProcessStepCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessStepUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessRouteVersion;
import com.chipflow.chipflowserver.entity.ProcessStep;
import com.chipflow.chipflowserver.mapper.ProcessRouteVersionMapper;
import com.chipflow.chipflowserver.mapper.ProcessStepMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProcessStepServiceImpl implements ProcessStepService {

    private final ProcessStepMapper stepMapper;
    private final ProcessRouteVersionMapper versionMapper;

    public ProcessStepServiceImpl(
            ProcessStepMapper stepMapper,
            ProcessRouteVersionMapper versionMapper) {
        this.stepMapper = stepMapper;
        this.versionMapper = versionMapper;
    }

    @Override
    public List<ProcessStep> findByRouteVersionId(Long routeVersionId) {
        ProcessRouteVersion version = findVersion(routeVersionId);
        return stepMapper.findByRouteVersionId(version.getId());
    }

    @Override
    @Transactional
    public ProcessStep create(
            Long routeVersionId,
            ProcessStepCreateDTO dto) {

        ProcessRouteVersion version =
                versionMapper.findByIdForUpdate(routeVersionId);

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        checkDraft(version);
        checkSequenceNo(dto.getSequenceNo());

        String stepCode = dto.getStepCode().trim();

        if (stepMapper.findByVersionIdAndStepCode(
                routeVersionId, stepCode) != null) {
            throw new IllegalArgumentException("当前版本下工序编号已存在");
        }

        if (stepMapper.findByVersionIdAndSequenceNo(
                routeVersionId, dto.getSequenceNo()) != null) {
            throw new IllegalArgumentException("当前版本下工序顺序已存在");
        }

        ProcessStep step = new ProcessStep();
        step.setRouteVersionId(routeVersionId);
        step.setStepCode(stepCode);
        step.setStepName(dto.getStepName().trim());
        step.setSequenceNo(dto.getSequenceNo());
        step.setDescription(dto.getDescription());
        step.setStandardDurationMinutes(dto.getStandardDurationMinutes());
        step.setRequiredEquipmentType(dto.getRequiredEquipmentType());
        step.setIsQualityCheckpoint(dto.getIsQualityCheckpoint());

        stepMapper.insert(step);

        return stepMapper.findById(step.getId());
    }

    @Override
    @Transactional
    public ProcessStep update(Long id, ProcessStepUpdateDTO dto) {

        ProcessStep step = findStep(id);

        ProcessRouteVersion version =
                versionMapper.findByIdForUpdate(step.getRouteVersionId());

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        checkDraft(version);
        checkSequenceNo(dto.getSequenceNo());
        String stepCode = dto.getStepCode().trim();

        ProcessStep sameCode =
                stepMapper.findByVersionIdAndStepCode(
                        step.getRouteVersionId(), stepCode);

        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("工序编号已被使用");
        }

        ProcessStep sameSequence =
                stepMapper.findByVersionIdAndSequenceNo(
                        step.getRouteVersionId(), dto.getSequenceNo());

        if (sameSequence != null && !sameSequence.getId().equals(id)) {
            throw new IllegalArgumentException("工序顺序已被使用");
        }

        step.setStepCode(stepCode);
        step.setStepName(dto.getStepName().trim());
        step.setSequenceNo(dto.getSequenceNo());
        step.setDescription(dto.getDescription());
        step.setStandardDurationMinutes(dto.getStandardDurationMinutes());
        step.setRequiredEquipmentType(dto.getRequiredEquipmentType());
        step.setIsQualityCheckpoint(dto.getIsQualityCheckpoint());

        int rows = stepMapper.update(step);

        if (rows == 0) {
            throw new IllegalArgumentException("工序修改失败");
        }

        return stepMapper.findById(id);
    }

    @Override
    @Transactional
    public void delete(Long id) {

        ProcessStep step = findStep(id);

        ProcessRouteVersion version =
                versionMapper.findByIdForUpdate(step.getRouteVersionId());

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        checkDraft(version);

        int rows = stepMapper.deleteById(id);

        if (rows == 0) {
            throw new IllegalArgumentException("工序删除失败");
        }
    }

    private ProcessStep findStep(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("工序ID不合法");
        }

        ProcessStep step = stepMapper.findById(id);

        if (step == null) {
            throw new IllegalArgumentException("工序不存在");
        }

        return step;
    }

    private ProcessRouteVersion findVersion(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("版本ID不合法");
        }

        ProcessRouteVersion version = versionMapper.findById(id);

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        return version;
    }

    private void checkDraft(ProcessRouteVersion version) {
        if (!"DRAFT".equals(version.getStatus())) {
            throw new IllegalArgumentException(
                    "只有草稿版本才能管理工序");
        }
    }

    private void checkSequenceNo(Integer sequenceNo) {
        if (sequenceNo == null || sequenceNo <= 0) {
            throw new IllegalArgumentException("工序顺序必须为大于 0 的正整数");
        }
    }
}
