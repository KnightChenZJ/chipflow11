
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProcessRouteVersionCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessRouteVersionUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessRoute;
import com.chipflow.chipflowserver.entity.ProcessRouteVersion;
import com.chipflow.chipflowserver.mapper.ProcessRouteMapper;
import com.chipflow.chipflowserver.mapper.ProcessRouteVersionMapper;
import com.chipflow.chipflowserver.mapper.ProcessStepMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
@Service
public class ProcessRouteVersionServiceImpl
        implements ProcessRouteVersionService {

    private final ProcessRouteVersionMapper versionMapper;
    private final ProcessRouteMapper routeMapper;
    private final ProcessStepMapper stepMapper;

    public ProcessRouteVersionServiceImpl(
            ProcessRouteVersionMapper versionMapper,
            ProcessRouteMapper routeMapper,
            ProcessStepMapper stepMapper) {
        this.versionMapper = versionMapper;
        this.routeMapper = routeMapper;
        this.stepMapper = stepMapper;
    }

    @Override
    public List<ProcessRouteVersion> findByRouteId(Long routeId) {
        checkRouteId(routeId);

        if (routeMapper.findById(routeId) == null) {
            throw new IllegalArgumentException("工艺路线不存在");
        }

        return versionMapper.findByRouteId(routeId);
    }

    @Override
    public ProcessRouteVersion findById(Long id) {
        checkId(id);

        ProcessRouteVersion version = versionMapper.findById(id);

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        return version;
    }

    @Override
    @Transactional
    public ProcessRouteVersion create(
            Long routeId,
            ProcessRouteVersionCreateDTO dto) {

        checkRouteId(routeId);

        ProcessRoute route = routeMapper.findById(routeId);

        if (route == null) {
            throw new IllegalArgumentException("工艺路线不存在");
        }

        if (route.getStatus() == null || route.getStatus() != 1) {
            throw new IllegalArgumentException("不能为已停用的工艺路线创建版本");
        }

        String versionNo = dto.getVersionNo().trim();

        if (versionMapper.findByRouteIdAndVersionNo(
                routeId, versionNo) != null) {
            throw new IllegalArgumentException("该版本号已经存在");
        }

        checkEffectiveTime(dto.getEffectiveFrom(), dto.getEffectiveTo());

        ProcessRouteVersion version = new ProcessRouteVersion();
        version.setRouteId(routeId);
        version.setVersionNo(versionNo);
        version.setStatus("DRAFT");
        version.setEffectiveFrom(dto.getEffectiveFrom());
        version.setEffectiveTo(dto.getEffectiveTo());
        version.setDescription(dto.getDescription());

        versionMapper.insert(version);

        return versionMapper.findById(version.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessRouteVersion update(
            Long id,
            ProcessRouteVersionUpdateDTO dto) {

        // 1. 查询并锁定版本
        ProcessRouteVersion version =
                versionMapper.findByIdForUpdate(id);

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        // 2. 只有草稿版本才能修改
        if (!"DRAFT".equals(version.getStatus())) {
            throw new IllegalArgumentException("只有草稿版本才能修改");
        }

        // 3. 处理版本号
        String versionNo = dto.getVersionNo();

        if (versionNo == null || versionNo.trim().isEmpty()) {
            versionNo = version.getVersionNo();
        } else {
            versionNo = versionNo.trim();
        }

        // 4. 检查版本号是否重复
        ProcessRouteVersion existing =
                versionMapper.findByRouteIdAndVersionNo(
                        version.getRouteId(),
                        versionNo
                );

        if (existing != null && !existing.getId().equals(id)) {
            throw new IllegalArgumentException("该版本号已经被使用");
        }

        // 5. 更新生效时间
        if (dto.getEffectiveFrom() != null) {
            version.setEffectiveFrom(dto.getEffectiveFrom());
        }

        if (dto.getEffectiveTo() != null) {
            version.setEffectiveTo(dto.getEffectiveTo());
        }

        // 6. 检查时间是否合法
        checkEffectiveTime(
                version.getEffectiveFrom(),
                version.getEffectiveTo()
        );

        // 7. 更新版本号和描述
        version.setVersionNo(versionNo);

        if (dto.getDescription() != null) {
            version.setDescription(dto.getDescription());
        }

        // 8. 执行修改
        versionMapper.updateDraft(version);

        // 9. 重新查询
        ProcessRouteVersion updated = versionMapper.findById(id);

        if (updated == null || !"DRAFT".equals(updated.getStatus())) {
            throw new IllegalArgumentException("版本修改失败");
        }

        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void release(Long id) {

        // 1. 查询版本
        ProcessRouteVersion version = findById(id);

        // 2. 锁定所属工艺路线，避免并发发布造成时间重叠
        Long lockedRouteId = versionMapper.lockRouteForUpdate(version.getRouteId());

        if (lockedRouteId == null) {
            throw new IllegalArgumentException("所属工艺路线不存在");
        }

        // 3. 锁定版本记录
        version = versionMapper.findByIdForUpdate(id);

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        if (!"DRAFT".equals(version.getStatus())) {
            throw new IllegalArgumentException("只有草稿版本才能发布");
        }

        // 4. 检查是否存在工序
        int stepCount = stepMapper.countByRouteVersionId(id);

        if (stepCount <= 0) {
            throw new IllegalArgumentException("当前版本还没有工序，不能发布");
        }

        // 5. 确定生效开始时间
        LocalDateTime effectiveFrom = version.getEffectiveFrom();

        if (effectiveFrom == null) {
            effectiveFrom = LocalDateTime.now();
        }

        LocalDateTime effectiveTo = version.getEffectiveTo();

        // 6. 检查生效时间是否合法
        checkEffectiveTime(effectiveFrom, effectiveTo);

        // 7. 检查是否与其他已发布版本时间重叠
        int overlappingCount = versionMapper.countOverlappingReleasedVersions(
                version.getRouteId(),
                effectiveFrom,
                effectiveTo,
                id
        );

        if (overlappingCount > 0) {
            throw new IllegalArgumentException(
                    "当前版本的生效时间与其他已发布版本重叠，不能发布"
            );
        }

        // 8. 发布版本
        int rows = versionMapper.release(id, effectiveFrom);

        if (rows != 1) {
            throw new IllegalArgumentException(
                    "版本发布失败，版本状态可能已经发生变化"
            );
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void obsolete(Long id) {

        // 1. 查询版本
        ProcessRouteVersion version = findById(id);

        // 2. 锁定所属工艺路线
        Long lockedRouteId = versionMapper.lockRouteForUpdate(
                version.getRouteId()
        );

        if (lockedRouteId == null) {
            throw new IllegalArgumentException("所属工艺路线不存在");
        }

        // 3. 锁定版本记录
        version = versionMapper.findByIdForUpdate(id);

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        // 4. 检查版本状态
        if (!"RELEASED".equals(version.getStatus())) {
            throw new IllegalArgumentException("只有已发布版本才能废弃");
        }

        // 5. 检查生效开始时间
        LocalDateTime now = LocalDateTime.now();

        LocalDateTime effectiveFrom = version.getEffectiveFrom();

        if (effectiveFrom == null) {
            throw new IllegalArgumentException("已发布版本缺少生效开始时间");
        }

        if (!now.isAfter(effectiveFrom)) {
            throw new IllegalArgumentException(
                    "版本尚未生效，不能直接废弃"
            );
        }

        // 6. 废弃版本
        int rows = versionMapper.obsolete(id);

        if (rows != 1) {
            throw new IllegalArgumentException("版本废弃失败");
        }
    }
    private void checkId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("版本ID不合法");
        }
    }

    private void checkRouteId(Long routeId) {
        if (routeId == null || routeId <= 0) {
            throw new IllegalArgumentException("工艺路线ID不合法");
        }
    }

    private void checkEffectiveTime(
            java.time.LocalDateTime from,
            java.time.LocalDateTime to) {

        if (from != null && to != null && to.isBefore(from)) {
            throw new IllegalArgumentException(
                    "生效结束时间不能早于生效开始时间");
        }
    }
}
