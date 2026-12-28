
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.dto.ProductionReportRequest;
import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.entity.ProductionReport;
import com.chipflow.chipflowserver.service.ProductionReportService;
import com.chipflow.chipflowserver.vo.LoginUserVO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.chipflow.chipflowserver.controller.AuthController.LOGIN_USER;

@RestController
@RequestMapping("/api/production-reports")
@RequiredArgsConstructor
public class ProductionReportController {

    private final ProductionReportService productionReportService;

    /**
     * 开始执行工序任务
     */
    @PutMapping("/tasks/{taskId}/start")
    public ApiResponse<Void> startTask(
            @PathVariable Long taskId,
            HttpSession session) {

        LoginUserVO user =
                (LoginUserVO) session.getAttribute(LOGIN_USER);

        if (user == null) {
            throw new IllegalArgumentException("请先登录");
        }

        productionReportService.startTask(taskId, user.getId());

        return ApiResponse.success("工序开工成功", null);
    }

    /**
     * 提交生产报工
     */
    @PostMapping
    public ApiResponse<Void> submitReport(
            @RequestBody ProductionReportRequest request,
            HttpSession session) {

        LoginUserVO user =
                (LoginUserVO) session.getAttribute(LOGIN_USER);

        if (user == null) {
            throw new IllegalArgumentException("请先登录");
        }

        productionReportService.submitReport(
                request,
                user.getId()
        );

        return ApiResponse.success("生产报工提交成功", null);
    }

    /**
     * 确认工序完工
     */
    @PutMapping("/tasks/{taskId}/complete")
    public ApiResponse<Void> completeTask(
            @PathVariable Long taskId,
            HttpSession session) {

        LoginUserVO user =
                (LoginUserVO) session.getAttribute(LOGIN_USER);

        if (user == null) {
            throw new IllegalArgumentException("请先登录");
        }

        productionReportService.completeTask(
                taskId,
                user.getId()
        );

        return ApiResponse.success("工序完工成功", null);
    }

    /**
     * 查询全部生产报工记录
     */
    @GetMapping
    public ApiResponse<List<ProductionReport>> findAll() {
        return ApiResponse.success(
                productionReportService.findAll()
        );
    }

    /**
     * 根据工序任务查询报工记录
     */
    @GetMapping("/tasks/{taskId}")
    public ApiResponse<List<ProductionReport>> findByTaskId(
            @PathVariable Long taskId) {

        return ApiResponse.success(
                productionReportService.findByTaskId(taskId)
        );
    }
}
