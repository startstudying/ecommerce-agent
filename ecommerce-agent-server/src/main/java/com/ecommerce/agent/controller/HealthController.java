package com.ecommerce.agent.controller;

import com.ecommerce.agent.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.io.File;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查控制器，检查 DB、Redis、磁盘空间等核心依赖状态。
 */
@Slf4j
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private static final String VERSION = "1.2.0";
    private static final long START_TIME = System.currentTimeMillis();
    private static final long DISK_THRESHOLD_BYTES = 100L * 1024 * 1024; // 100 MB

    private final DataSource dataSource;
    private final RedisConnectionFactory redisConnectionFactory;

    /**
     * 综合健康检查：数据库 + Redis + 磁盘空间
     */
    @GetMapping
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("version", VERSION);
        data.put("startTime", START_TIME);
        data.put("uptime", formatUptime(System.currentTimeMillis() - START_TIME));

        Map<String, String> checks = new LinkedHashMap<>();
        boolean allHealthy = true;

        // Database check
        allHealthy &= checkDatabase(checks);

        // Redis check
        allHealthy &= checkRedis(checks);

        // Disk space check
        allHealthy &= checkDiskSpace(checks);

        data.put("checks", checks);
        data.put("status", allHealthy ? "UP" : "DEGRADED");

        return Result.success(data);
    }

    /**
     * 快速存活探针
     */
    @GetMapping("/status")
    public Result<String> status() {
        return Result.success("UP");
    }

    private boolean checkDatabase(Map<String, String> checks) {
        try (Connection connection = dataSource.getConnection()) {
            boolean valid = connection.isValid(3);
            checks.put("database", valid ? "UP" : "DOWN");
            return valid;
        } catch (Exception e) {
            log.warn("Database health check failed: {}", e.getMessage());
            checks.put("database", "DOWN");
            return false;
        }
    }

    private boolean checkRedis(Map<String, String> checks) {
        try {
            redisConnectionFactory.getConnection().ping();
            checks.put("redis", "UP");
            return true;
        } catch (Exception e) {
            log.warn("Redis health check failed: {}", e.getMessage());
            checks.put("redis", "DOWN");
            return false;
        }
    }

    private boolean checkDiskSpace(Map<String, String> checks) {
        try {
            File root = new File("/");
            long freeBytes = root.getFreeSpace();
            boolean ok = freeBytes > DISK_THRESHOLD_BYTES;
            checks.put("diskSpace", ok ? "UP" : "DOWN");
            return ok;
        } catch (Exception e) {
            log.warn("Disk space health check failed: {}", e.getMessage());
            checks.put("diskSpace", "DOWN");
            return false;
        }
    }

    private String formatUptime(long millis) {
        long seconds = millis / 1000;
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        return String.format("%dd %dh %dm %ds", days, hours, minutes, secs);
    }
}
