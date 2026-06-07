package com.ecommerce.agent.a2a.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("a2a_task")
public class A2aTask {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskId;
    private Long tenantId;
    private Long shopId;
    private Long userId;
    private String clientName;
    private String skillId;
    private String status;
    private String inputJson;
    private String resultJson;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
