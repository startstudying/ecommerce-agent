package com.ecommerce.agent.merchant.dto;

import lombok.Data;

/**
 * 销售线索提交请求
 */
@Data
public class LeadFormRequest {

    /** 公司名称 */
    private String companyName;

    /** 联系人 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 邮箱 */
    private String contactEmail;

    /** 行业 */
    private String industry;

    /** 月订单量 */
    private String monthlyOrders;

    /** 当前方案 */
    private String currentSolution;

    /** 来源 */
    private String source;
}
