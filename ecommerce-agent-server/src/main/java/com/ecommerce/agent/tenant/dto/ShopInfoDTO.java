package com.ecommerce.agent.tenant.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 店铺信息 DTO
 */
@Data
public class ShopInfoDTO {

    private Long id;
    private String shopCode;
    private String shopName;
    private Integer shopType;
    private String logoUrl;
    private String bannerUrl;
    private String description;
    private String contactPhone;
    private String contactEmail;
    private String businessHours;
    private String address;
    private Integer status;
    private Integer isMain;
    private LocalDateTime createdAt;
}
