package com.ecommerce.agent.common.context;

import com.ecommerce.agent.tenant.context.TenantContext;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.UUID;

@Component("tenantRequestContextFilter")
@Order(1)
public class RequestContextFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Generate traceId
        String traceId = httpRequest.getHeader("X-Trace-Id");
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }

        // Build RequestContext from TenantContext (already set by TenantLineInterceptor)
        TenantContext tenantCtx = TenantContextHolder.getContext();
        RequestContext reqCtx = new RequestContext();
        reqCtx.setTraceId(traceId);

        if (tenantCtx != null) {
            reqCtx.setTenantId(tenantCtx.getTenantId());
            reqCtx.setShopId(tenantCtx.getShopId());
            reqCtx.setUserId(tenantCtx.getUserId());
            reqCtx.setPlatformAdmin(tenantCtx.isPlatformAdmin());
        }

        RequestContextHolder.set(reqCtx);
        try {
            chain.doFilter(request, response);
        } finally {
            RequestContextHolder.clear();
        }
    }
}
