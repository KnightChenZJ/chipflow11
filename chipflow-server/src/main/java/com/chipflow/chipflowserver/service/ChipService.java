package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ChipRegisterRequest;
import com.chipflow.chipflowserver.entity.ChipView;
import com.chipflow.chipflowserver.mapper.ChipMapper;
import com.chipflow.chipflowserver.mapper.ProductionLotMapper;
import com.chipflow.chipflowserver.mapper.WorkOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChipService {
    private final ChipMapper chipMapper;
    private final ProductionLotMapper lotMapper;
    private final WorkOrderMapper workOrderMapper;

    public Map<String, Object> search(String keyword, int page, int size) {
        if (page < 1 || size < 1 || size > 100) {
            throw new IllegalArgumentException("分页参数不合法");
        }
        String query = keyword == null ? "" : keyword.trim();
        return Map.of("items", chipMapper.search(query, size, ((long) page - 1) * size),
                "total", chipMapper.count(query));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> detail(Long id) {
        ChipView chip = chipMapper.findById(id);
        if (chip == null) throw new IllegalArgumentException("芯片档案不存在");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("chip", chip);
        var lot = lotMapper.findById(chip.getLotId());
        result.put("lot", lot);
        result.put("workOrder", workOrderMapper.findById(lot.getWorkOrderId()));
        result.put("lotReports", chipMapper.findLotReports(chip.getLotId()));
        result.put("chipProcesses", chipMapper.findChipProcesses(id));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public int register(ChipRegisterRequest request) {
        var lot = lotMapper.findByIdForUpdate(request.getLotId());
        if (lot == null) {
            throw new IllegalArgumentException("生产批次不存在");
        }
        int input = lot.getInputQty() == null ? 0 : lot.getInputQty();
        int registered = chipMapper.countByLot(lot.getId());
        if ((long) registered + request.getChipCodes().size() > input) {
            throw new IllegalArgumentException("累计登记数量不能超过批次实际投入数量，当前可登记：" + Math.max(0, input - registered));
        }
        Set<String> seen = new HashSet<>();
        List<String> codes = new ArrayList<>();
        for (String raw : request.getChipCodes()) {
            String code = raw.trim();
            if (!seen.add(code.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("本次输入存在重复编码：" + code);
            }
            codes.add(code);
        }
        for (String code : codes) chipMapper.insert(code, request.getLotId());
        return codes.size();
    }
}
