package com.chipflow.chipflowserver;

import com.chipflow.chipflowserver.mapper.ChipMapper;
import com.chipflow.chipflowserver.mapper.DashboardMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional(readOnly = true)
class ChipMapperTests {
    @Autowired
    private ChipMapper chips;
    @Autowired
    private DashboardMapper dashboard;

    @Test
    void dashboardQueriesReturnExpectedFields() {
        assertTrue(dashboard.summary().containsKey("orderCount"));
        assertTrue(dashboard.summary().containsKey("passedCount"));
        assertNotNull(dashboard.lotStatuses());
        assertNotNull(dashboard.equipmentStatuses());
        assertNotNull(dashboard.recentLots());
        assertNotNull(dashboard.recentOrders());
        assertNotNull(dashboard.equipmentList());
        assertNotNull(dashboard.recentFailures());
        assertNotNull(dashboard.recentReports());
        assertNotNull(dashboard.failureSteps());
        org.junit.jupiter.api.Assertions.assertEquals(7, dashboard.dailyReports().size());
    }

    @Test
    void traceQueriesCanRun() {
        assertNotNull(chips.search("", 1, 0));
        chips.count("");
        assertNotNull(chips.findLotReports(-1L));
        assertNotNull(chips.findChipProcesses(-1L));
        assertNull(chips.findById(-1L));
    }
}
