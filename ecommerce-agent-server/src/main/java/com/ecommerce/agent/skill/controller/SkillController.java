package com.ecommerce.agent.skill.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.skill.dto.*;
import com.ecommerce.agent.skill.entity.AiSkillFeedback;
import com.ecommerce.agent.skill.entity.AiSkillRunLog;
import com.ecommerce.agent.skill.service.SkillExecutorService;
import com.ecommerce.agent.skill.service.SkillFeedbackService;
import com.ecommerce.agent.skill.service.SkillLogService;
import com.ecommerce.agent.skill.service.SkillRegistryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillRegistryService registryService;
    private final SkillExecutorService executorService;
    private final SkillLogService logService;
    private final SkillFeedbackService feedbackService;

    @GetMapping
    public Result<List<SkillDefinitionResponse>> listSkills(
            @RequestParam(required = false) String category) {
        return Result.ok(registryService.listSkills(category));
    }

    @GetMapping("/all")
    public Result<List<SkillDefinitionResponse>> listAllSkills() {
        return Result.ok(registryService.listAllSkills());
    }

    @GetMapping("/{skillCode}")
    public Result<SkillDefinitionResponse> getSkillDetail(@PathVariable String skillCode) {
        SkillDefinitionResponse detail = registryService.getSkillDetail(skillCode);
        if (detail == null) {
            return Result.error("Skill not found: " + skillCode);
        }
        return Result.ok(detail);
    }

    @PostMapping("/{skillCode}/run")
    public Result<SkillRunResponse> runSkill(@PathVariable String skillCode,
                                             @RequestBody SkillRunRequest request) {
        return Result.ok(executorService.executeSkill(skillCode, request));
    }

    @GetMapping("/logs")
    public Result<List<AiSkillRunLog>> queryLogs(SkillRunLogQuery query) {
        return Result.ok(logService.queryLogs(query));
    }

    @PostMapping("/feedback")
    public Result<Void> submitFeedback(@RequestBody SkillFeedbackRequest request) {
        feedbackService.submitFeedback(request);
        return Result.success();
    }

    @GetMapping("/feedback/{skillCode}")
    public Result<List<AiSkillFeedback>> getFeedbackBySkillCode(@PathVariable String skillCode) {
        return Result.ok(feedbackService.getFeedbackBySkillCode(skillCode));
    }
}
