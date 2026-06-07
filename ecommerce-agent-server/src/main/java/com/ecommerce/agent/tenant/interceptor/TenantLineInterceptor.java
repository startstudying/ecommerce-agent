package com.ecommerce.agent.tenant.interceptor;

import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.ecommerce.agent.tenant.annotation.IgnoreTenant;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * 多租户 SQL 拦截器
 * 自动为查询添加 tenant_id 过滤条件
 */
@Slf4j
public class TenantLineInterceptor implements InnerInterceptor {

    // 不需要添加租户过滤的表
    private static final List<String> IGNORE_TABLES = Arrays.asList(
        "tenant",           // 租户表本身
        "package_plan",     // 套餐表是平台级
        "platform_notice",  // 平台公告
        "system_config",    // 系统配置
        "user",             // 用户表特殊处理
        "role",             // 角色表
        "permission",       // 权限表
        "user_role",        // 用户角色关联
        "role_permission",  // 角色权限关联
        "knowledge_category", // 知识库分类（已在Service层处理）
        "knowledge_item",   // 知识库条目（已在Service层处理）
        "operation_log",    // 操作日志
        "admin_operation_log", // 管理员操作日志
        "tenant_operation_log" // 租户操作日志
    );

    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter,
                          RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) throws SQLException {

        // 1. 检查是否为平台管理员
        if (TenantContextHolder.isPlatformAdmin()) {
            log.debug("Platform admin query, skip tenant filter: {}", ms.getId());
            return;
        }

        // 2. 检查方法是否标记了 @IgnoreTenant
        if (isIgnoreTenantMethod(ms)) {
            log.debug("Method annotated with @IgnoreTenant, skip tenant filter: {}", ms.getId());
            return;
        }

        // 3. 获取租户ID
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        if (tenantId == null || shopId == null) {
            log.warn("Tenant context not set for query: {}", ms.getId());
            // 可以选择抛出异常或允许执行（根据安全策略）
            return;
        }

        // 4. 修改 SQL 添加租户过滤
        String originalSql = boundSql.getSql();
        try {
            String modifiedSql = addTenantCondition(originalSql, tenantId, shopId);
            // 使用反射修改 boundSql 的 sql 字段
            if (!originalSql.equals(modifiedSql)) {
                setFieldValue(boundSql, "sql", modifiedSql);
                log.debug("Modified SQL with tenant filter: {}", modifiedSql);
            }
        } catch (Exception e) {
            log.error("Failed to add tenant condition to SQL: {}", originalSql, e);
        }
    }

    /**
     * 检查方法是否标记了 @IgnoreTenant
     */
    private boolean isIgnoreTenantMethod(MappedStatement ms) {
        try {
            String statementId = ms.getId();
            String className = statementId.substring(0, statementId.lastIndexOf("."));
            String methodName = statementId.substring(statementId.lastIndexOf(".") + 1);

            Class<?> clazz = Class.forName(className);
            return Arrays.stream(clazz.getMethods())
                .filter(m -> m.getName().equals(methodName))
                .anyMatch(m -> m.isAnnotationPresent(IgnoreTenant.class));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 为 SQL 添加租户过滤条件
     */
    private String addTenantCondition(String sql, Long tenantId, Long shopId) throws Exception {
        // 解析 SQL
        Select select = (Select) CCJSqlParserUtil.parse(sql);
        PlainSelect plainSelect = (PlainSelect) select.getSelectBody();

        // 获取表名
        String tableName = plainSelect.getFromItem().toString().toLowerCase();

        // 检查是否为忽略的表
        for (String ignoreTable : IGNORE_TABLES) {
            if (tableName.contains(ignoreTable.toLowerCase())) {
                log.debug("Ignore table: {}", tableName);
                return sql;
            }
        }

        // 构建租户条件: tenant_id = ? AND shop_id = ?
        Expression tenantCondition = buildTenantCondition(tenantId, shopId);

        // 获取原有 WHERE 条件
        Expression where = plainSelect.getWhere();

        if (where == null) {
            // 没有 WHERE 条件，直接设置
            plainSelect.setWhere(tenantCondition);
        } else {
            // 已有 WHERE 条件，使用 AND 连接
            AndExpression andExpression = new AndExpression(where, tenantCondition);
            plainSelect.setWhere(andExpression);
        }

        return select.toString();
    }

    /**
     * 构建租户条件表达式
     */
    private Expression buildTenantCondition(Long tenantId, Long shopId) {
        // tenant_id = ?
        EqualsTo tenantEquals = new EqualsTo();
        tenantEquals.setLeftExpression(new Column("tenant_id"));
        tenantEquals.setRightExpression(new LongValue(tenantId));

        // shop_id = ?
        EqualsTo shopEquals = new EqualsTo();
        shopEquals.setLeftExpression(new Column("shop_id"));
        shopEquals.setRightExpression(new LongValue(shopId));

        // (tenant_id = ? AND shop_id = ?)
        AndExpression condition = new AndExpression(tenantEquals, shopEquals);
        return condition;
    }

    /**
     * 使用反射设置字段值
     */
    private void setFieldValue(Object obj, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = BoundSql.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }
}
