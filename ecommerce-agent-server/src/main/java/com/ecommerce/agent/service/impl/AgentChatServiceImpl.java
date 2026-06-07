package com.ecommerce.agent.service.impl;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.agent.agent.SalesAgent;
import com.ecommerce.agent.dto.response.AgentChatResponse;
import com.ecommerce.agent.entity.*;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.security.UserContextHolder;
import com.ecommerce.agent.service.*;
import com.ecommerce.agent.agent.tools.*;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import com.ecommerce.agent.workflow.dto.WorkflowResult;
import com.ecommerce.agent.workflow.engine.WorkflowEngine;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.service.tool.DefaultToolExecutor;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Agent聊天服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentChatServiceImpl implements AgentChatService {

    private final SalesAgent salesAgent;
    private final AgentMemoryService agentMemoryService;
    private final AgentToolLogService agentToolLogService;
    private final RiskControlService riskControlService;
    private final ProductTool productTool;
    private final OrderTool orderTool;
    private final PaymentTool paymentTool;
    private final LogisticsTool logisticsTool;
    private final AfterSaleTool afterSaleTool;
    private final UserTool userTool;
    private final WorkflowEngine workflowEngine;

    private final ExecutorService executorService = Executors.newFixedThreadPool(10);
    private final Map<Long, List<dev.langchain4j.data.message.ChatMessage>> sessionMessages = new HashMap<>();

    @PostConstruct
    public void init() {
        log.info("AgentChatService initialized");
    }

    @Override
    public AgentChatResponse chat(Long userId, String sessionId, String message) {
        Long sessionLongId = getOrCreateSession(userId, sessionId);

        // 风控检查
        RiskControlService.RiskLevel riskLevel = riskControlService.checkRisk(userId, "CHAT", message);
        if (riskLevel == RiskControlService.RiskLevel.HIGH) {
            AgentChatResponse response = new AgentChatResponse();
            response.setReply("系统检测到异常操作，请稍后再试或联系人工客服。");
            response.setCards(null);
            response.setToolCalls(null);
            return response;
        }

        try {
            // 使用WorkflowEngine执行工作流
            WorkflowResult workflowResult = workflowEngine.execute(message, userId, sessionLongId);

            String reply = workflowResult.getReply();
            if (reply == null || reply.isEmpty()) {
                reply = "抱歉，我现在无法处理您的请求，请稍后再试。";
            }

            // 如果需要确认，添加确认提示
            if (Boolean.TRUE.equals(workflowResult.getNeedConfirm())) {
                reply = reply + "\n\n【请确认】您确认执行此操作吗？回复\"确认\"以继续。";
            }

            // 保存消息
            saveMessage(sessionLongId, userId, "USER", message);
            saveMessage(sessionLongId, userId, "ASSISTANT", reply);

            AgentChatResponse response = new AgentChatResponse();
            response.setSessionId(String.valueOf(sessionLongId));
            response.setReply(reply);
            response.setCards(null);
            response.setToolCalls(null);
            return response;

        } catch (Exception e) {
            log.error("Chat error: ", e);
            AgentChatResponse response = new AgentChatResponse();
            response.setReply("抱歉，我现在无法处理您的请求，请稍后再试。");
            response.setCards(null);
            response.setToolCalls(null);
            return response;
        }
    }

    @Override
    public SseEmitter chatStream(Long userId, String sessionId, String message) {
        Long sessionLongId = getOrCreateSession(userId, sessionId);
        SseEmitter emitter = new SseEmitter(300000L); // 5分钟超时

        // 保存当前线程的UserContext，用于传递给异步线程
        UserContext currentContext = UserContextHolder.get();

        executorService.submit(() -> {
            // 在异步线程中设置UserContext
            UserContextHolder.set(currentContext);
            try {
                executeChatStream(emitter, userId, sessionLongId, message);
            } finally {
                UserContextHolder.clear();
            }
        });

        return emitter;
    }

    /**
     * 执行流式聊天逻辑
     */
    private void executeChatStream(SseEmitter emitter, Long userId, Long sessionLongId, String message) {
        try {
            // 发送thinking事件
            sendEvent(emitter, "thinking", "正在理解您的问题...");

            // 风控检查
            RiskControlService.RiskLevel riskLevel = riskControlService.checkRisk(userId, "CHAT", message);
            if (riskLevel == RiskControlService.RiskLevel.HIGH) {
                sendEvent(emitter, "error", "系统检测到异常操作，请稍后再试或联系人工客服。");
                emitter.complete();
                return;
            }

            // 保存用户消息
            saveMessage(sessionLongId, userId, "USER", message);

            // 检查是否Prompt Injection
            if (riskControlService.checkPromptInjection(message)) {
                RiskEvent riskEvent = new RiskEvent();
                riskEvent.setUserId(userId);
                riskEvent.setEventType("PROMPT_INJECTION");
                riskEvent.setRiskLevel("HIGH");
                riskEvent.setDescription("检测到Prompt Injection尝试");
                riskControlService.recordRiskEvent(riskEvent);
                sendEvent(emitter, "error", "检测到非法输入，操作已被记录。");
                emitter.complete();
                return;
            }

            // 调用模型获取回复
            sendEvent(emitter, "thinking", "正在思考回复...");

            String reply;
            try {
                WorkflowResult workflowResult = workflowEngine.execute(message, userId, sessionLongId);
                reply = workflowResult.getReply();
                if (reply == null || reply.isEmpty()) {
                    reply = generateFallbackReply(message);
                }
                // 如果需要确认，添加确认提示
                if (Boolean.TRUE.equals(workflowResult.getNeedConfirm())) {
                    reply = reply + "\n\n【请确认】您确认执行此操作吗？回复\"确认\"以继续。";
                }
            } catch (Exception e) {
                log.error("Model call failed: ", e);
                // 使用fallback回复
                reply = generateFallbackReply(message);
            }

            // 保存AI回复
            saveMessage(sessionLongId, userId, "ASSISTANT", reply);

            // 发送回复
            sendEvent(emitter, "message", reply);
            sendEvent(emitter, "done", "完成");

            emitter.complete();

        } catch (Exception e) {
            log.error("Stream chat error: ", e);
            try {
                sendEvent(emitter, "error", "处理出错，请稍后再试。");
            } catch (Exception ignored) {}
            emitter.completeWithError(e);
        }
    }

    @Override
    public String createSession(Long userId, String title) {
        return String.valueOf(agentMemoryService.getOrCreateSession(userId, title));
    }

    @Override
    public List<Map<String, Object>> getUserSessions(Long userId) {
        // TODO: 实现会话列表查询
        return List.of();
    }

    @Override
    public List<Map<String, Object>> getSessionMessages(Long userId, String sessionId, int limit) {
        // TODO: 实现会话消息查询
        return List.of();
    }

    @Override
    public void deleteSession(Long userId, String sessionId) {
        // TODO: 实现会话删除
    }

    @Override
    public Object confirmAction(Long userId, String actionType, String actionId) {
        // TODO: 实现用户确认操作
        return Map.of("success", true, "message", "操作已确认");
    }

    // ============ 私有方法 ============

    private Long getOrCreateSession(Long userId, String sessionId) {
        if (sessionId != null && !sessionId.isEmpty()) {
            try {
                return Long.parseLong(sessionId);
            } catch (NumberFormatException e) {
                return agentMemoryService.getOrCreateSession(userId, "新会话");
            }
        }
        return agentMemoryService.getOrCreateSession(userId, "新会话");
    }

    private void saveMessage(Long sessionId, Long userId, String role, String content) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        AgentMessage message = new AgentMessage();
        message.setTenantId(tenantId);
        message.setShopId(shopId);
        message.setSessionId(sessionId);
        message.setUserId(userId);
        message.setRole(role);
        message.setContent(content);
        agentMemoryService.saveMessage(message);
    }

    private void sendEvent(SseEmitter emitter, String event, String data) {
        try {
            emitter.send(SseEmitter.event()
                    .name(event)
                    .data(data));
        } catch (IOException e) {
            log.error("Send SSE event error: ", e);
        }
    }

    private String generateFallbackReply(String message) {
        // 当模型不可用时，使用简单的关键词回复
        String lowerMsg = message.toLowerCase();
        if (lowerMsg.contains("订单") || lowerMsg.contains("下单")) {
            return "我可以帮您创建订单草稿。请先选择商品，然后我会帮您生成订单并计算价格。您确认后，我才会提交正式订单。";
        }
        if (lowerMsg.contains("商品") || lowerMsg.contains("产品")) {
            return "我可以帮您搜索商品、查看商品详情、对比不同商品。请告诉我您想找什么类型的商品？";
        }
        if (lowerMsg.contains("支付") || lowerMsg.contains("付款")) {
            return "在您确认订单后，我会生成支付链接。您需要自行完成支付，我不会自动扣款。";
        }
        if (lowerMsg.contains("物流") || lowerMsg.contains("快递")) {
            return "我可以帮您查询订单的物流信息。请提供订单号，我来帮您查看。";
        }
        if (lowerMsg.contains("退款") || lowerMsg.contains("售后")) {
            return "我可以帮您处理售后申请。请告诉我订单号和退款原因，我来协助您。";
        }
        return "我是您的AI购物助手，可以帮您：\n1. 搜索和推荐商品\n2. 创建和管理订单\n3. 查询物流信息\n4. 处理售后问题\n\n请问有什么可以帮您的吗？";
    }
}
