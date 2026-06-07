package com.ecommerce.agent.event.events;

import com.ecommerce.agent.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品批量导入事件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductImportedEvent extends DomainEvent {

    private String batchId;
    private Integer totalCount;
    private Integer successCount;
    private Integer failCount;

    public ProductImportedEvent(String batchId, Integer totalCount, Integer successCount,
                                Integer failCount, Long tenantId, Long shopId) {
        this.setEventType("PRODUCT_IMPORTED");
        this.setAggregateType("Product");
        this.setAggregateId(batchId);
        this.setTenantId(tenantId);
        this.setShopId(shopId);
        this.batchId = batchId;
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.failCount = failCount;
    }

    @Override
    public Object getPayload() {
        return this;
    }
}
