package com.ecommerce.agent.skill.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class SkillRunResponse {

    private Boolean success;
    private String skillCode;
    private String requestId;
    private String outputResult;
    private Map<String, Object> resultData;
    private Integer inputTokens;
    private Integer outputTokens;
    private Long costMs;
    private String errorMessage;
    private String riskDisclaimer;

    public static SkillRunResponse success(String skillCode, String requestId, String outputResult,
                                            Map<String, Object> resultData, Integer inputTokens,
                                            Integer outputTokens, Long costMs) {
        return SkillRunResponse.builder()
                .success(true)
                .skillCode(skillCode)
                .requestId(requestId)
                .outputResult(outputResult)
                .resultData(resultData)
                .inputTokens(inputTokens)
                .outputTokens(outputTokens)
                .costMs(costMs)
                .build();
    }

    public static SkillRunResponse error(String skillCode, String requestId, String errorMessage) {
        return SkillRunResponse.builder()
                .success(false)
                .skillCode(skillCode)
                .requestId(requestId)
                .errorMessage(errorMessage)
                .build();
    }
}
