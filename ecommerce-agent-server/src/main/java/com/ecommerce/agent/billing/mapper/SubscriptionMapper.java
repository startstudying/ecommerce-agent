package com.ecommerce.agent.billing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.billing.entity.Subscription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 订阅 Mapper
 */
@Mapper
public interface SubscriptionMapper extends BaseMapper<Subscription> {

    /**
     * 查询租户当前有效的订阅
     */
    @Select("SELECT * FROM subscription WHERE tenant_id = #{tenantId} AND status = 1 " +
            "AND end_date >= CURDATE() ORDER BY created_at DESC LIMIT 1")
    Subscription selectCurrentByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 取消订阅状态
     */
    @Update("UPDATE subscription SET status = 3, cancelled_at = NOW(), cancel_reason = #{reason} WHERE id = #{id}")
    int cancelSubscription(@Param("id") Long id, @Param("reason") String reason);

    /**
     * 更新下次计费时间
     */
    @Update("UPDATE subscription SET last_billing_at = NOW(), next_billing_at = #{nextBillingAt} WHERE id = #{id}")
    int updateBillingTime(@Param("id") Long id, @Param("nextBillingAt") java.time.LocalDateTime nextBillingAt);
}
