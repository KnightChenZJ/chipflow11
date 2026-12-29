package com.chipflow.chipflowserver;

import com.chipflow.chipflowserver.dto.ProductionReportRequest;
import com.chipflow.chipflowserver.entity.*;
import com.chipflow.chipflowserver.mapper.*;
import com.chipflow.chipflowserver.service.ProductionReportServiceImpl;
import com.chipflow.chipflowserver.service.ProductionRoundTaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductionTraceTests {
    @Mock ProductionReportMapper reports;
    @Mock OperationTaskMapper tasks;
    @Mock EquipmentMapper equipment;
    @Mock ProductionLotMapper lots;
    @Mock ProductionRoundMapper rounds;
    @Mock WorkOrderMapper orders;
    @Mock ProcessStepMapper steps;
    @Mock ProductionRoundTaskService roundTasks;
    @Mock ChipMapper chips;
    @InjectMocks ProductionReportServiceImpl service;
    OperationTask task;
    ProductionReportRequest request;

    @BeforeEach
    void setup() {
        task = new OperationTask();
        task.setId(1L);
        task.setLotId(2L);
        task.setRoundId(3L);
        task.setProcessStepId(4L);
        task.setEquipmentId(5L);
        task.setSequenceNo(1);
        task.setStatus("IN_PROGRESS");
        ProductionLot lot = new ProductionLot();
        lot.setId(2L);
        lot.setStatus("IN_PROGRESS");
        ProductionRound round = new ProductionRound();
        round.setId(3L);
        round.setLotId(2L);
        round.setStatus("IN_PROGRESS");
        Equipment machine = new Equipment();
        machine.setId(5L);
        machine.setStatus("RUNNING");
        when(tasks.findById(1L)).thenReturn(task);
        when(tasks.findByIdForUpdate(1L)).thenReturn(task);
        when(lots.findByIdForUpdate(2L)).thenReturn(lot);
        when(rounds.findByIdForUpdate(3L)).thenReturn(round);
        lenient().when(equipment.findByIdForUpdate(5L)).thenReturn(machine);
        request = new ProductionReportRequest();
        request.setOperationTaskId(1L);
    }

    @Test
    void firstStepRegistersAndRecordsBothResults() {
        request.setPassChipCodes(List.of("A"));
        request.setFailChipCodes(List.of("B"));
        when(tasks.addReportQuantities(1L, 2, 2, 1, 1)).thenReturn(1);
        when(reports.insert(any())).thenAnswer(inv -> {
            ((ProductionReport) inv.getArgument(0)).setId(10L);
            return 1;
        });
        Chip a = new Chip(); a.setId(11L); a.setLotId(2L);
        Chip b = new Chip(); b.setId(12L); b.setLotId(2L);
        when(chips.findByCode("A")).thenReturn(null, a);
        when(chips.findByCode("B")).thenReturn(null, b);
        when(lots.addInputQuantity(2L, 2)).thenReturn(1);
        when(rounds.updateQuantities(any())).thenReturn(1);
        service.submitReport(request, 9L);
        verify(chips).insert("A", 2L);
        verify(chips).insert("B", 2L);
        verify(chips).updateProgress(11L, "COMPLETED", 4L);
        verify(chips).updateProgress(12L, "FAILED", 4L);
    }

    @Test
    void rejectsDuplicateCodesAcrossResults() {
        request.setPassChipCodes(List.of("A"));
        request.setFailChipCodes(List.of("a"));
        assertThrows(IllegalArgumentException.class, () -> service.submitReport(request, 9L));
        verify(reports, never()).insert(any());
    }
}
