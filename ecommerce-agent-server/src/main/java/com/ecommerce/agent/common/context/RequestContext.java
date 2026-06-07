package com.ecommerce.agent.common.context;

import lombok.Data;
import java.io.Serializable;

@Data
public class RequestContext implements Serializable {
    private Long tenantId;
    private Long shopId;
    private Long userId;
    private String username;
    private String traceId;
    private boolean platformAdmin;

    public boolean isValid() {
        return tenantId != null && userId != null;
    }

    public static RequestContext of(Long tenantId, Long shopId, Long userId) {
        RequestContext ctx = new RequestContext();
        ctx.setTenantId(tenantId);
        ctx.setShopId(shopId);
        ctx.setUserId(userId);
        return ctx;
    }
}
