package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.ai.AiDatabaseTools;
import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.vo.LoginUserVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private static final String PRIVACY_RULES = """
            【严格隐私与权限规则】：
            1. 绝不查询、输出或猜测任何用户的账号、密码、手机号、邮箱等个人隐私信息。
            2. 仅依据当前角色被授权的工具返回的脱敏业务数据作答；如果未查到相关数据请如实说明。
            3. 如果用户询问超出其当前角色权限范围的问题，请礼貌拒绝并说明原因。
            """;

    private final ChatClient.Builder chatClientBuilder;
    private final AiDatabaseTools aiDatabaseTools;

    public AiChatController(ChatClient.Builder chatClientBuilder, AiDatabaseTools aiDatabaseTools) {
        this.chatClientBuilder = chatClientBuilder;
        this.aiDatabaseTools = aiDatabaseTools;
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<Map<String, String>>> chat(
            @RequestBody Map<String, String> request,
            HttpSession session
    ) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute(AuthController.LOGIN_USER);
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("请先登录后再使用 AI 助手"));
        }

        String message = request != null ? request.get("message") : null;
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("请输入您的问题"));
        }

        List<String> roles = loginUser.getRoleCodes() != null ? loginUser.getRoleCodes() : List.of();
        RoleScope scope = resolveRoleScope(roles);

        try {
            String reply = chatClientBuilder.build()
                    .prompt()
                    .system(scope.systemPrompt() + "\n" + PRIVACY_RULES)
                    .tools(scope.tools())
                    .user(message.trim())
                    .call()
                    .content();

            return ResponseEntity.ok(ApiResponse.success(Map.of("reply", reply != null ? reply : "暂无回复")));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("AI 服务调用失败，请检查 DeepSeek API Key 与模型配置：" + e.getMessage()));
        }
    }

    private RoleScope resolveRoleScope(List<String> roles) {
        if (roles.contains("ADMIN")) {
            return new RoleScope(
                    "你是 ChipFlow 智能芯片制造运营管理平台的 AI 助手。当前用户是【系统管理员】，你可以查询生产概览、工单、生产批次、设备状态和芯片追溯等全部脱敏业务数据。",
                    new Object[]{aiDatabaseTools}
            );
        }
        if (roles.contains("ENGINEER")) {
            return new RoleScope(
                    "你是 ChipFlow AI 助手。当前用户是【工程师】，仅允许回答与产品、工艺路线、生产工单相关的问题。禁止回答生产报工、芯片质量不良追溯、设备维修等其他岗位的问题。",
                    new Object[]{new EngineerTools(aiDatabaseTools)}
            );
        }
        if (roles.contains("PRODUCTION")) {
            return new RoleScope(
                    "你是 ChipFlow AI 助手。当前用户是【生产人员】，仅允许回答与生产批次、工序任务、生产报工相关的问题。禁止回答芯片质量不良追溯、设备台账维修、全局运营数据等其他岗位的问题。",
                    new Object[]{new ProductionTools(aiDatabaseTools)}
            );
        }
        if (roles.contains("QUALITY")) {
            return new RoleScope(
                    "你是 ChipFlow AI 助手。当前用户是【质量人员】，仅允许回答与芯片编码追溯、加工记录、不良工序分析相关的问题。禁止回答生产工单、设备维修、全局运营数据等其他岗位的问题。",
                    new Object[]{new QualityTools(aiDatabaseTools)}
            );
        }
        if (roles.contains("EQUIPMENT")) {
            return new RoleScope(
                    "你是 ChipFlow AI 助手。当前用户是【设备人员】，仅允许回答与设备台账、设备运行状态、故障与维护相关的问题。禁止回答生产工单、生产批次、芯片质量追溯等其他岗位的问题。",
                    new Object[]{new EquipmentTools(aiDatabaseTools)}
            );
        }
        return new RoleScope(
                "你是 ChipFlow AI 助手。当前用户暂无任何业务数据查询权限，请礼貌提示其联系管理员分配角色。",
                new Object[]{}
        );
    }

    private record RoleScope(String systemPrompt, Object[] tools) {}

    public static class EngineerTools {
        private final AiDatabaseTools delegate;

        public EngineerTools(AiDatabaseTools delegate) {
            this.delegate = delegate;
        }

        @Tool(description = "查询生产工单列表，可按状态筛选（如 CREATED, IN_PROGRESS, COMPLETED, CANCELLED），不传则返回最近10条")
        public List<Map<String, Object>> queryWorkOrders(
                @ToolParam(description = "工单状态，可选值：CREATED, IN_PROGRESS, COMPLETED, CANCELLED，可为空", required = false) String status
        ) {
            return delegate.queryWorkOrders(status);
        }
    }

    public static class ProductionTools {
        private final AiDatabaseTools delegate;

        public ProductionTools(AiDatabaseTools delegate) {
            this.delegate = delegate;
        }

        @Tool(description = "查询生产批次列表，可按状态筛选（如 CREATED, IN_PROGRESS, COMPLETED），不传则返回最近10条")
        public List<Map<String, Object>> queryProductionLots(
                @ToolParam(description = "批次状态，可选值：CREATED, IN_PROGRESS, COMPLETED，可为空", required = false) String status
        ) {
            return delegate.queryProductionLots(status);
        }
    }

    public static class QualityTools {
        private final AiDatabaseTools delegate;

        public QualityTools(AiDatabaseTools delegate) {
            this.delegate = delegate;
        }

        @Tool(description = "根据芯片编码查询芯片的加工记录和不良工序情况")
        public List<Map<String, Object>> queryChipTrace(
                @ToolParam(description = "芯片编码，例如 CHIP-xxx") String chipCode
        ) {
            return delegate.queryChipTrace(chipCode);
        }
    }

    public static class EquipmentTools {
        private final AiDatabaseTools delegate;

        public EquipmentTools(AiDatabaseTools delegate) {
            this.delegate = delegate;
        }

        @Tool(description = "查询设备台账与运行状态，可按状态筛选（如 IDLE, RUNNING, MAINTENANCE, FAULT），不传则返回最近15台设备")
        public List<Map<String, Object>> queryEquipments(
                @ToolParam(description = "设备状态，可选值：IDLE, RUNNING, MAINTENANCE, FAULT，可为空", required = false) String status
        ) {
            return delegate.queryEquipments(status);
        }
    }
}
