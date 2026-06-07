package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品评价表实体类
 */
@Data
@TableName("product_review")
public class ProductReview {

    /**
     * 评价ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 订单项ID
     */
    @TableField("order_item_id")
    private Long orderItemId;

    /**
     * 评分（1-5星）
     */
    @TableField("rating")
    private Integer rating;

    /**
     * 评价内容
     */
    @TableField("content")
    private String content;

    /**
     * 评价图片（JSON数组）
     */
    @TableField("images")
    private String images;

    /**
     * 是否匿名：0-否，1-是
     */
    @TableField("is_anonymous")
    private Integer isAnonymous;

    /**
     * 有用数（点赞数）
     */
    @TableField("helpful_count")
    private Integer helpfulCount;

    /**
     * 状态：0-待审核，1-已通过，2-已拒绝
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
