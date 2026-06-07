package com.ecommerce.agent.tenant;

import com.ecommerce.agent.tenant.context.TenantContext;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class TenantIsolationTest {

    @AfterEach
    void cleanup() {
        TenantContextHolder.clear();
    }

    @Test
    @DisplayName("TenantContext stores and retrieves tenantId")
    void tenantContext_basicOperations() {
        TenantContext ctx = new TenantContext();
        ctx.setTenantId(1L);
        ctx.setShopId(100L);
        ctx.setUserId(1000L);
        TenantContextHolder.setContext(ctx);

        assertThat(TenantContextHolder.getTenantId()).isEqualTo(1L);
        assertThat(TenantContextHolder.getShopId()).isEqualTo(100L);
        assertThat(TenantContextHolder.getUserId()).isEqualTo(1000L);
    }

    @Test
    @DisplayName("TenantContext clear removes all data")
    void tenantContext_clear() {
        TenantContext ctx = new TenantContext();
        ctx.setTenantId(1L);
        TenantContextHolder.setContext(ctx);

        TenantContextHolder.clear();

        assertThat(TenantContextHolder.getTenantId()).isNull();
    }

    @Test
    @DisplayName("Platform admin bypasses tenant check")
    void tenantContext_platformAdmin() {
        TenantContext ctx = new TenantContext();
        ctx.setPlatformAdmin(true);
        TenantContextHolder.setContext(ctx);

        assertThat(TenantContextHolder.isPlatformAdmin()).isTrue();
    }

    @Test
    @DisplayName("isValid returns true when tenantId and shopId present")
    void tenantContext_isValid() {
        TenantContext ctx = new TenantContext();
        ctx.setTenantId(1L);
        ctx.setShopId(100L);

        assertThat(ctx.isValid()).isTrue();
    }

    @Test
    @DisplayName("isValid returns false when tenantId missing")
    void tenantContext_isValid_missingTenant() {
        TenantContext ctx = new TenantContext();
        ctx.setShopId(100L);

        assertThat(ctx.isValid()).isFalse();
    }

    @Test
    @DisplayName("isValid returns false when shopId missing")
    void tenantContext_isValid_missingShop() {
        TenantContext ctx = new TenantContext();
        ctx.setTenantId(1L);

        assertThat(ctx.isValid()).isFalse();
    }

    @Test
    @DisplayName("hasValidContext returns true for platform admin without tenantId")
    void hasValidContext_platformAdmin() {
        TenantContext ctx = TenantContext.platformAdmin(999L);
        TenantContextHolder.setContext(ctx);

        assertThat(TenantContextHolder.hasValidContext()).isTrue();
    }

    @Test
    @DisplayName("hasValidContext returns false when no context set")
    void hasValidContext_noContext() {
        assertThat(TenantContextHolder.hasValidContext()).isFalse();
    }

    @Test
    @DisplayName("hasValidTenantContext returns true for valid tenant context")
    void hasValidTenantContext_validTenant() {
        TenantContext ctx = TenantContext.of(1L, 100L, 1000L);
        TenantContextHolder.setContext(ctx);

        assertThat(TenantContextHolder.hasValidTenantContext()).isTrue();
    }

    @Test
    @DisplayName("hasValidTenantContext returns false for platform admin")
    void hasValidTenantContext_platformAdmin() {
        TenantContext ctx = TenantContext.platformAdmin(999L);
        TenantContextHolder.setContext(ctx);

        assertThat(TenantContextHolder.hasValidTenantContext()).isFalse();
    }

    @Test
    @DisplayName("assertValidContext throws when context is invalid")
    void assertValidContext_throws() {
        assertThatThrownBy(() -> TenantContextHolder.assertValidContext())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("租户上下文");
    }

    @Test
    @DisplayName("TenantContext.of factory creates valid context")
    void tenantContext_of_factory() {
        TenantContext ctx = TenantContext.of(1L, 100L, 1000L);

        assertThat(ctx.getTenantId()).isEqualTo(1L);
        assertThat(ctx.getShopId()).isEqualTo(100L);
        assertThat(ctx.getUserId()).isEqualTo(1000L);
        assertThat(ctx.isPlatformAdmin()).isFalse();
        assertThat(ctx.isValid()).isTrue();
    }

    @Test
    @DisplayName("TenantContext.of with codes stores codes correctly")
    void tenantContext_of_withCodes() {
        TenantContext ctx = TenantContext.of(1L, 100L, "T001", "S001", 1000L);

        assertThat(ctx.getTenantCode()).isEqualTo("T001");
        assertThat(ctx.getShopCode()).isEqualTo("S001");
        assertThat(ctx.isValid()).isTrue();
    }

    @Test
    @DisplayName("Different threads have isolated contexts")
    void threadIsolation() throws Exception {
        TenantContextHolder.setContext(TenantContext.of(1L, 100L, 1000L));

        Thread otherThread = new Thread(() -> {
            // Other thread should not see the first thread's context
            assertThat(TenantContextHolder.getTenantId()).isNull();
            TenantContextHolder.setContext(TenantContext.of(2L, 200L, 2000L));
            assertThat(TenantContextHolder.getTenantId()).isEqualTo(2L);
            TenantContextHolder.clear();
        });
        otherThread.start();
        otherThread.join();

        // Original thread still has its context
        assertThat(TenantContextHolder.getTenantId()).isEqualTo(1L);
    }
}
