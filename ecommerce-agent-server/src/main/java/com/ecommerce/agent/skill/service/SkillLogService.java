package com.ecommerce.agent.skill.service;

import com.ecommerce.agent.skill.dto.SkillRunLogQuery;
import com.ecommerce.agent.skill.entity.AiSkillRunLog;

import java.util.List;

public interface SkillLogService {

    void saveLog(AiSkillRunLog log);

    List<AiSkillRunLog> queryLogs(SkillRunLogQuery query);

    AiSkillRunLog getLogByRequestId(String requestId);
}
