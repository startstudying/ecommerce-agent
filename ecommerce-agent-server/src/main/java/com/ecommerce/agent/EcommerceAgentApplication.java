package com.ecommerce.agent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 电商Agent服务启动类
 */
@SpringBootApplication
@MapperScan({"com.ecommerce.agent.mapper", "com.ecommerce.agent.rag.mapper", "com.ecommerce.agent.billing.mapper", "com.ecommerce.agent.tenant.mapper", "com.ecommerce.agent.skill.mapper", "com.ecommerce.agent.workflow.mapper", "com.ecommerce.agent.module", "com.ecommerce.agent.retention", "com.ecommerce.agent.ai.gateway.model.mapper", "com.ecommerce.agent.ai.gateway.prompt.mapper", "com.ecommerce.agent.ai.gateway.tool.mapper", "com.ecommerce.agent.ai.gateway.guardrail.mapper", "com.ecommerce.agent.ai.gateway.eval.mapper", "com.ecommerce.agent.ai.gateway.feedback.mapper", "com.ecommerce.agent.ai.gateway.metrics.mapper", "com.ecommerce.agent.ai.gateway.summary.mapper", "com.ecommerce.agent.a2a.mapper"})
public class EcommerceAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceAgentApplication.class, args);
    }
}
