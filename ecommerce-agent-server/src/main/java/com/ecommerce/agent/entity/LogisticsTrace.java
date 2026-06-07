package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流轨迹表实体
 */
@Data
@TableName("logistics_trace")
public class LogisticsTrace {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 物流ID
     */
    @TableField("logistics_id")
    private Long logisticsId;

    /**
     * 轨迹时间
     */
    @TableField("trace_time")
    private LocalDateTime traceTime;

    /**
     * 轨迹内容
     */
    @TableField("trace_content")
    private String traceContent;

    /**
     * 当前地点
     */
    @TableField("location")
    private String location;

    /**
     * 操作人编码
     */
    @TableField("operator_code")
    private String operatorCode;

    /**
     * 操作人姓名
     */
    @TableField("operator_name")
    private String operatorName;

    /**
     * 联系电话
     */
    @TableField("phone")
    private String phone;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
