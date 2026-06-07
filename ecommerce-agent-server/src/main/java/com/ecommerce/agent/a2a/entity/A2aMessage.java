package com.ecommerce.agent.a2a.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("a2a_message")
public class A2aMessage {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskId;
    private String role;
    private String content;
    private String metadata;
    private LocalDateTime createdAt;
}
