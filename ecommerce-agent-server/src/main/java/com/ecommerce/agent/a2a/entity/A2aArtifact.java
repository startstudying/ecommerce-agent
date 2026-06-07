package com.ecommerce.agent.a2a.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("a2a_artifact")
public class A2aArtifact {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskId;
    private String artifactType;
    private String title;
    private String content;
    private String contentJson;
    private LocalDateTime createdAt;
}
