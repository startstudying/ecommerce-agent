package com.ecommerce.agent.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.ai.gateway.AiGatewayService;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.dto.response.AgentChatResponse;
import com.ecommerce.agent.service.AgentChatService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;

/**
 * Agent聊天控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentChatController {

    private final AgentChatService agentChatService;
    private final AiGatewayService aiGatewayService;

    /**
     * 同步聊天接口
     */
    @PostMapping("/chat")
    public Result<AgentChatResponse> chat(@RequestBody Map<String, String> request) {
        Long userId = StpUtil.getLoginIdAsLong();
        String sessionId = request.get("sessionId");
        String message = request.get("message");

        log.info("User {} send message to session {}", userId, sessionId);

        AgentChatResponse response = aiGatewayService.chat(userId, sessionId, message);
        return Result.ok(response);
    }

    /**
     * SSE流式聊天接口
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestBody Map<String, String> request) {
        Long userId = StpUtil.getLoginIdAsLong();
        String sessionId = request.get("sessionId");
        String message = request.get("message");

        log.info("User {} start stream chat to session {}", userId, sessionId);

        return aiGatewayService.chatStream(userId, sessionId, message);
    }

    /**
     * 创建新会话
     */
    @PostMapping("/sessions")
    public Result<String> createSession(@RequestBody Map<String, String> request) {
        Long userId = StpUtil.getLoginIdAsLong();
        String title = request.getOrDefault("title", "新会话");

        String sessionId = agentChatService.createSession(userId, title);
        return Result.ok(sessionId);
    }

    /**
     * 获取会话列表
     */
    @GetMapping("/sessions")
    public Result<?> getSessions() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.ok(agentChatService.getUserSessions(userId));
    }

    /**
     * 获取会话历史消息
     */
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<?> getSessionMessages(@PathVariable String sessionId,
                                          @RequestParam(defaultValue = "50") int limit) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.ok(agentChatService.getSessionMessages(userId, sessionId, limit));
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> deleteSession(@PathVariable String sessionId) {
        Long userId = StpUtil.getLoginIdAsLong();
        agentChatService.deleteSession(userId, sessionId);
        return Result.ok();
    }

    /**
     * 确认高风险操作（如确认订单）
     */
    @PostMapping("/confirm")
    public Result<?> confirmAction(@RequestBody Map<String, String> request) {
        Long userId = StpUtil.getLoginIdAsLong();
        String actionType = request.get("actionType");
        String actionId = request.get("actionId");

        Object result = agentChatService.confirmAction(userId, actionType, actionId);
        return Result.ok(result);
    }
}
