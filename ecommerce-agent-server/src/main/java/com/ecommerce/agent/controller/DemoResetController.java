package com.ecommerce.agent.controller;

import com.ecommerce.agent.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;
import java.nio.charset.StandardCharsets;

/**
 * 演示数据重置 Controller
 * 用于一键重置演示环境数据
 */
@Slf4j
@RestController
@RequestMapping("/admin/demo")
@RequiredArgsConstructor
public class DemoResetController {

    private final JdbcTemplate jdbcTemplate;

    /**
     * 重置演示数据
     */
    @PostMapping("/reset")
    public Result<String> resetDemo() {
        try {
            ClassPathResource resource = new ClassPathResource("db/phase21-demo-data.sql");
            String sql = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            for (String statement : sql.split(";")) {
                if (!statement.trim().isEmpty()) {
                    jdbcTemplate.execute(statement.trim());
                }
            }
            return Result.ok("Demo data reset successfully");
        } catch (Exception e) {
            log.error("Failed to reset demo data", e);
            return Result.error(500, "Reset failed: " + e.getMessage());
        }
    }
}
