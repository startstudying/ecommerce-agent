package com.ecommerce.agent.module;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 模块注册中心
 * <p>
 * 启动时从 DB 加载模块定义到内存缓存，提供快速查询。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ModuleRegistry {

    private final ModuleDefinitionMapper moduleDefinitionMapper;

    /**
     * 内存缓存: moduleCode -> ModuleDefinition
     */
    private final Map<String, ModuleDefinition> moduleCache = new ConcurrentHashMap<>();

    /**
     * 启动时从数据库加载所有模块定义
     */
    @PostConstruct
    public void init() {
        List<ModuleDefinition> modules = moduleDefinitionMapper.selectList(
                new LambdaQueryWrapper<ModuleDefinition>().orderByAsc(ModuleDefinition::getId)
        );
        for (ModuleDefinition m : modules) {
            moduleCache.put(m.getModuleCode(), m);
        }
        log.info("ModuleRegistry initialized with {} modules", modules.size());
    }

    /**
     * 判断模块是否启用
     */
    public boolean isModuleEnabled(String moduleCode) {
        ModuleDefinition def = moduleCache.get(moduleCode);
        return def != null && "ENABLED".equals(def.getStatus());
    }

    /**
     * 获取模块状态字符串
     */
    public String getModuleStatus(String moduleCode) {
        ModuleDefinition def = moduleCache.get(moduleCode);
        return def != null ? def.getStatus() : null;
    }

    /**
     * 列出所有模块
     */
    public List<ModuleDefinition> listModules() {
        return List.copyOf(moduleCache.values());
    }

    /**
     * 更新模块状态（同步刷新缓存）
     */
    public void updateModuleStatus(String moduleCode, String newStatus) {
        ModuleDefinition def = moduleCache.get(moduleCode);
        if (def == null) {
            throw new IllegalArgumentException("模块不存在: " + moduleCode);
        }
        def.setStatus(newStatus);
        moduleDefinitionMapper.updateById(def);
        log.info("Module {} status updated to {}", moduleCode, newStatus);
    }

    /**
     * 刷新缓存（可手动调用）
     */
    public void refresh() {
        moduleCache.clear();
        init();
    }
}
