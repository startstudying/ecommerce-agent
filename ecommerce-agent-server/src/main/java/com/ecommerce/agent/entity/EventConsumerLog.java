package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 事件消费审计日志实体
 * 映射 event_consumer_log 表
 */
@Data
@TableName("event_consumer_log")
public class EventConsumerLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("event_id")
    private Long eventId;

    @TableField("event_type")
    private String eventType;

    @TableField("handler_name")
    private String handlerName;

    @TableField("success")
    private Integer success;

    @TableField("error_message")
    private String errorMessage;

    @TableField("latency_ms")
    private Integer latencyMs;

    @TableField("consumed_at")
    private LocalDateTime consumedAt;
}
