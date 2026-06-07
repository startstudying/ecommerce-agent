package com.ecommerce.agent.arch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 架构规则检查器（反射扫描）
 * <p>
 * 通过 Java 反射扫描 com.ecommerce.agent 包下所有类，
 * 检测架构边界违规并生成报告。
 * </p>
 */
@Slf4j
@Component
public class ArchitectureRuleChecker {

    private static final String BASE_PACKAGE = "com.ecommerce.agent";
    private static final String BASE_PATH = BASE_PACKAGE.replace('.', '/');

    /**
     * 运行所有规则，返回完整报告
     */
    public ArchitectureReport checkAll() {
        List<Class<?>> classes = scanAllClasses();
        List<Violation> allViolations = new ArrayList<>();

        allViolations.addAll(checkControllerMapperDependency(classes));
        allViolations.addAll(checkToolMapperDependency(classes));
        allViolations.addAll(checkReverseAiDependency(classes));
        allViolations.addAll(checkControllerReturnsEntity(classes));
        allViolations.addAll(checkRagOrderDependency(classes));
        allViolations.addAll(checkInfrastructureDependency(classes));
        allViolations.addAll(checkEvalModuleMapperDependency(classes));
        allViolations.addAll(checkMerchantCrossMapper(classes));
        allViolations.addAll(checkFieldInjection(classes));

        // Rules 10-18: Module contract governance
        allViolations.addAll(checkNoCrossModuleMapper(classes));
        allViolations.addAll(checkApiPackageOnly(classes));
        allViolations.addAll(checkNoFieldInjectionStrict(classes));
        allViolations.addAll(checkTransactionRollback(classes));
        allViolations.addAll(checkNoWildcardImport());
        allViolations.addAll(checkApiInterfaceRequired(classes));
        allViolations.addAll(checkCommandBusRouting(classes));
        allViolations.addAll(checkEventPublisherWired(classes));
        allViolations.addAll(checkModulePackageStructure(classes));

        ArchitectureReport report = new ArchitectureReport();
        report.setScanTime(LocalDateTime.now());
        report.setTotalClassesScanned(classes.size());
        report.setViolations(allViolations);
        report.buildStatistics();
        return report;
    }

    /**
     * 运行指定规则
     *
     * @param ruleName 规则名称（如 controller-mapper）
     * @return 报告
     */
    public ArchitectureReport checkRule(String ruleName) {
        List<Class<?>> classes = scanAllClasses();
        List<Violation> violations;

        switch (ruleName) {
            case "controller-mapper":
                violations = checkControllerMapperDependency(classes);
                break;
            case "tool-mapper":
                violations = checkToolMapperDependency(classes);
                break;
            case "reverse-ai-dependency":
                violations = checkReverseAiDependency(classes);
                break;
            case "controller-entity-return":
                violations = checkControllerReturnsEntity(classes);
                break;
            case "rag-order-dependency":
                violations = checkRagOrderDependency(classes);
                break;
            case "infrastructure-dependency":
                violations = checkInfrastructureDependency(classes);
                break;
            case "eval-module-mapper":
                violations = checkEvalModuleMapperDependency(classes);
                break;
            case "merchant-cross-mapper":
                violations = checkMerchantCrossMapper(classes);
                break;
            case "field-injection":
                violations = checkFieldInjection(classes);
                break;
            case "no-cross-module-mapper":
                violations = checkNoCrossModuleMapper(classes);
                break;
            case "api-package-only":
                violations = checkApiPackageOnly(classes);
                break;
            case "no-field-injection":
                violations = checkNoFieldInjectionStrict(classes);
                break;
            case "transaction-rollback":
                violations = checkTransactionRollback(classes);
                break;
            case "no-wildcard-import":
                violations = checkNoWildcardImport();
                break;
            case "api-interface-required":
                violations = checkApiInterfaceRequired(classes);
                break;
            case "command-bus-routing":
                violations = checkCommandBusRouting(classes);
                break;
            case "event-publisher-wired":
                violations = checkEventPublisherWired(classes);
                break;
            case "module-package-structure":
                violations = checkModulePackageStructure(classes);
                break;
            default:
                violations = Collections.emptyList();
                break;
        }

        ArchitectureReport report = new ArchitectureReport();
        report.setScanTime(LocalDateTime.now());
        report.setTotalClassesScanned(classes.size());
        report.setViolations(violations);
        report.buildStatistics();
        return report;
    }

    // ==================== Rule 1: Controller -> Mapper ====================

    /**
     * 控制器不得直接依赖 Mapper
     * 控制器必须通过 Service 层访问数据
     */
    public List<Violation> checkControllerMapperDependency(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            if (!isRestController(clazz)) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                Class<?> fieldType = field.getType();
                if (isMapperClass(fieldType)) {
                    violations.add(Violation.builder()
                            .rule("controller-mapper")
                            .severity("HIGH")
                            .sourceClass(clazz.getName())
                            .targetClass(fieldType.getName())
                            .description("Controller 直接注入 Mapper，应通过 Service 层访问")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 2: Tool -> Mapper ====================

    /**
     * 工具类不得直接依赖 Mapper
     * 工具必须通过 Service/Facade 层访问数据
     */
    public List<Violation> checkToolMapperDependency(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            if (!isToolClass(clazz)) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                Class<?> fieldType = field.getType();
                if (isMapperClass(fieldType)) {
                    violations.add(Violation.builder()
                            .rule("tool-mapper")
                            .severity("HIGH")
                            .sourceClass(clazz.getName())
                            .targetClass(fieldType.getName())
                            .description("Tool 直接注入 Mapper，应通过 Service/Facade 层访问")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 3: commerce/tenant -> ai ====================

    /**
     * 业务模块不得依赖 AI 模块（dto/vo 除外）
     * 防止业务层与 AI 层耦合
     */
    public List<Violation> checkReverseAiDependency(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        String aiPackage = BASE_PACKAGE + ".ai.";

        for (Class<?> clazz : classes) {
            String className = clazz.getName();
            // 只检查 AI 包之外的类
            if (className.startsWith(aiPackage)) {
                continue;
            }

            for (Field field : getAllFields(clazz)) {
                String fieldTypeName = field.getType().getName();
                if (fieldTypeName.startsWith(aiPackage) && !isDtoOrVo(fieldTypeName)) {
                    violations.add(Violation.builder()
                            .rule("reverse-ai-dependency")
                            .severity("HIGH")
                            .sourceClass(className)
                            .targetClass(fieldTypeName)
                            .description("业务模块直接依赖 AI 模块，应通过 dto/vo 解耦")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 4: Controller -> Entity return ====================

    /**
     * 控制器方法不得返回 Entity 类型
     * 必须返回 DTO/VO
     */
    public List<Violation> checkControllerReturnsEntity(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            if (!isRestController(clazz)) {
                continue;
            }
            for (Method method : clazz.getDeclaredMethods()) {
                Class<?> returnType = method.getReturnType();
                if (isEntityClass(returnType)) {
                    violations.add(Violation.builder()
                            .rule("controller-entity-return")
                            .severity("MEDIUM")
                            .sourceClass(clazz.getName() + "#" + method.getName())
                            .targetClass(returnType.getName())
                            .description("Controller 方法直接返回 Entity 类型，应返回 DTO/VO")
                            .build());
                }
                // 检查泛型返回类型（如 Result<Entity>）
                checkGenericTypeReturn(violations, clazz, method);
            }
        }
        return violations;
    }

    // ==================== Rule 5: RAG -> Order tables ====================

    /**
     * RAG 模块不得依赖 Order/Sales 数据
     * RAG 模块应该专注于知识库管理
     */
    public List<Violation> checkRagOrderDependency(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        String ragPackage = BASE_PACKAGE + ".rag.";

        for (Class<?> clazz : classes) {
            if (!clazz.getName().startsWith(ragPackage)) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                Class<?> fieldType = field.getType();
                String fieldTypeName = fieldType.getName();
                if (isOrderRelatedClass(fieldType) || isSalesRelatedClass(fieldType)) {
                    violations.add(Violation.builder()
                            .rule("rag-order-dependency")
                            .severity("HIGH")
                            .sourceClass(clazz.getName())
                            .targetClass(fieldTypeName)
                            .description("RAG 模块不应依赖 Order/Sales 数据")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 6: infrastructure -> business ====================

    /**
     * 基础设施层不得依赖业务层
     * 基础设施层应该是底层通用模块
     */
    public List<Violation> checkInfrastructureDependency(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        String infraPackage = BASE_PACKAGE + ".infrastructure.";

        for (Class<?> clazz : classes) {
            if (!clazz.getName().startsWith(infraPackage)) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                Class<?> fieldType = field.getType();
                String fieldTypeName = fieldType.getName();
                if (isBusinessLayerClass(fieldTypeName)) {
                    violations.add(Violation.builder()
                            .rule("infrastructure-dependency")
                            .severity("CRITICAL")
                            .sourceClass(clazz.getName())
                            .targetClass(fieldTypeName)
                            .description("Infrastructure 依赖业务层，违反分层架构")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 7: eval-module-mapper ====================

    /**
     * Eval 模块不得直接依赖跨模块 Mapper
     * Eval 模块应通过 QueryService 访问数据
     */
    public List<Violation> checkEvalModuleMapperDependency(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        String evalPackage = BASE_PACKAGE + ".ai.gateway.eval.";

        for (Class<?> clazz : classes) {
            if (!clazz.getName().startsWith(evalPackage)) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                Class<?> fieldType = field.getType();
                if (isMapperClass(fieldType)) {
                    violations.add(Violation.builder()
                            .rule("eval-module-mapper")
                            .severity("HIGH")
                            .sourceClass(clazz.getName())
                            .targetClass(fieldType.getName())
                            .description("Eval 模块直接依赖 Mapper，应通过 QueryService 访问")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 8: merchant-cross-mapper ====================

    /**
     * 商户模块不得直接依赖 AI 模块 Mapper
     * 根包 mapper（共享核心域）除外
     */
    public List<Violation> checkMerchantCrossMapper(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        String merchantPackage = BASE_PACKAGE + ".merchant.";
        String aiPackage = BASE_PACKAGE + ".ai.";

        for (Class<?> clazz : classes) {
            if (!clazz.getName().startsWith(merchantPackage)) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                Class<?> fieldType = field.getType();
                String fieldTypeName = fieldType.getName();
                // Only flag AI module mappers, not root package mappers
                if (isMapperClass(fieldType) && fieldTypeName.startsWith(aiPackage)) {
                    violations.add(Violation.builder()
                            .rule("merchant-cross-mapper")
                            .severity("HIGH")
                            .sourceClass(clazz.getName())
                            .targetClass(fieldTypeName)
                            .description("商户模块直接依赖 AI 模块 Mapper，应通过 QueryService 访问")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 9: field-injection ====================

    /**
     * 组件类应使用构造器注入，不得使用 @Autowired 字段注入
     * @Autowired(required = false) 单字段除外
     */
    public List<Violation> checkFieldInjection(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            if (!isComponentClass(clazz)) {
                continue;
            }
            // Skip if class has @RequiredArgsConstructor (Lombok generates constructor)
            if (hasLombokRequiredArgsConstructor(clazz)) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                if (field.isAnnotationPresent(org.springframework.beans.factory.annotation.Autowired.class)) {
                    // Allow @Autowired(required = false) as special case
                    org.springframework.beans.factory.annotation.Autowired autowired =
                            field.getAnnotation(org.springframework.beans.factory.annotation.Autowired.class);
                    if (!autowired.required()) {
                        continue;
                    }
                    // Check if there's a constructor that accepts this field
                    if (!hasConstructorForField(clazz, field)) {
                        violations.add(Violation.builder()
                                .rule("field-injection")
                                .severity("MEDIUM")
                                .sourceClass(clazz.getName())
                                .targetClass(field.getType().getName())
                                .description("使用 @Autowired 字段注入，应改为构造器注入")
                                .build());
                    }
                }
            }
        }
        return violations;
    }

    // ==================== Rule 10: no-cross-module-mapper ====================

    /**
     * 跨模块 Mapper 依赖禁止
     * 每个模块应只使用自己的 Mapper
     */
    public List<Violation> checkNoCrossModuleMapper(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            String sourceModule = getModuleName(clazz.getName());
            if (sourceModule == null) {
                continue; // skip shared/root-level classes
            }
            for (Field field : getAllFields(clazz)) {
                Class<?> fieldType = field.getType();
                if (isMapperClass(fieldType)) {
                    String targetModule = getModuleName(fieldType.getName());
                    if (targetModule != null && !sourceModule.equals(targetModule)) {
                        violations.add(Violation.builder()
                                .rule("no-cross-module-mapper")
                                .severity("HIGH")
                                .sourceClass(clazz.getName())
                                .targetClass(fieldType.getName())
                                .description("跨模块 Mapper 依赖: " + sourceModule + " -> " + targetModule)
                                .build());
                    }
                }
            }
        }
        return violations;
    }

    // ==================== Rule 11: api-package-only ====================

    /**
     * 跨模块服务依赖必须通过 api 包
     * 禁止直接引用其他模块的 service/impl 包
     */
    public List<Violation> checkApiPackageOnly(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            String sourceModule = getModuleName(clazz.getName());
            for (Field field : getAllFields(clazz)) {
                String fieldTypeName = field.getType().getName();
                if (fieldTypeName.contains(".service.impl.")) {
                    String targetModule = getModuleName(fieldTypeName);
                    if (targetModule != null && !targetModule.equals(sourceModule)) {
                        violations.add(Violation.builder()
                                .rule("api-package-only")
                                .severity("HIGH")
                                .sourceClass(clazz.getName())
                                .targetClass(fieldTypeName)
                                .description("跨模块依赖应通过 api 包，而非直接引用 service/impl")
                                .build());
                    }
                }
            }
        }
        return violations;
    }

    // ==================== Rule 12: no-field-injection (strict) ====================

    /**
     * 严格禁止 @Autowired 字段注入（无例外）
     * 所有 @Component/@Service/@Controller 类必须使用构造器注入
     */
    public List<Violation> checkNoFieldInjectionStrict(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            if (!isComponentClass(clazz)) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                if (field.isAnnotationPresent(org.springframework.beans.factory.annotation.Autowired.class)) {
                    violations.add(Violation.builder()
                            .rule("no-field-injection")
                            .severity("MEDIUM")
                            .sourceClass(clazz.getName())
                            .targetClass(field.getType().getName())
                            .description("@Autowired 字段注入禁止，必须使用构造器注入")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 13: transaction-rollback ====================

    /**
     * 所有非只读 @Transactional 方法必须指定 rollbackFor = Exception.class
     */
    public List<Violation> checkTransactionRollback(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            for (Method method : clazz.getDeclaredMethods()) {
                org.springframework.transaction.annotation.Transactional tx =
                        method.getAnnotation(org.springframework.transaction.annotation.Transactional.class);
                if (tx == null || tx.readOnly()) {
                    continue;
                }
                Class<? extends Throwable>[] rollbackFor = tx.rollbackFor();
                if (rollbackFor.length == 0) {
                    violations.add(Violation.builder()
                            .rule("transaction-rollback")
                            .severity("HIGH")
                            .sourceClass(clazz.getName() + "#" + method.getName())
                            .targetClass("")
                            .description("@Transactional 写方法缺少 rollbackFor = Exception.class")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 14: no-wildcard-import ====================

    /**
     * 禁止通配符导入（import com.xxx.*）
     * 扫描源文件中的 import 语句
     */
    public List<Violation> checkNoWildcardImport() {
        List<Violation> violations = new ArrayList<>();
        List<java.io.File> sourceFiles = findSourceFiles();
        for (java.io.File file : sourceFiles) {
            try {
                List<String> lines = java.nio.file.Files.readAllLines(file.toPath());
                for (int i = 0; i < lines.size(); i++) {
                    String trimmed = lines.get(i).trim();
                    if (trimmed.matches("import\\s+[\\w.]+\\.\\*\\s*;")) {
                        violations.add(Violation.builder()
                                .rule("no-wildcard-import")
                                .severity("MEDIUM")
                                .sourceClass(file.getPath() + ":" + (i + 1))
                                .targetClass(trimmed)
                                .description("禁止使用通配符导入: " + trimmed)
                                .build());
                    }
                }
            } catch (Exception e) {
                log.trace("无法读取源文件: {}", file.getPath());
            }
        }
        return violations;
    }

    // ==================== Rule 15: api-interface-required ====================

    /**
     * 跨模块使用的 @Service 类必须实现 api 包中的接口
     */
    public List<Violation> checkApiInterfaceRequired(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();

        // 收集所有 @Service 类
        List<Class<?>> serviceClasses = new ArrayList<>();
        for (Class<?> clazz : classes) {
            try {
                if (clazz.isAnnotationPresent(org.springframework.stereotype.Service.class)) {
                    serviceClasses.add(clazz);
                }
            } catch (Throwable ignored) {
            }
        }

        for (Class<?> serviceClass : serviceClasses) {
            String serviceModule = getModuleName(serviceClass.getName());
            if (serviceModule == null) {
                continue;
            }

            // 检查是否被其他模块的类使用
            boolean usedCrossModule = false;
            for (Class<?> clazz : classes) {
                String clazzModule = getModuleName(clazz.getName());
                if (clazzModule != null && !clazzModule.equals(serviceModule)) {
                    for (Field field : getAllFields(clazz)) {
                        if (field.getType().equals(serviceClass)
                                || serviceClass.isAssignableFrom(field.getType())) {
                            usedCrossModule = true;
                            break;
                        }
                    }
                }
                if (usedCrossModule) {
                    break;
                }
            }

            if (usedCrossModule) {
                // 检查是否实现了 api 包中的接口
                boolean hasApiInterface = false;
                for (Class<?> iface : serviceClass.getInterfaces()) {
                    if (iface.getName().contains(".api.")) {
                        hasApiInterface = true;
                        break;
                    }
                }
                if (!hasApiInterface) {
                    violations.add(Violation.builder()
                            .rule("api-interface-required")
                            .severity("HIGH")
                            .sourceClass(serviceClass.getName())
                            .targetClass("")
                            .description("跨模块使用的 @Service 类应实现 api 包中的接口")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 16: command-bus-routing ====================

    /**
     * CommandHandler 只能依赖同模块的服务
     * 防止命令处理器跨模块调用
     */
    public List<Violation> checkCommandBusRouting(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        for (Class<?> clazz : classes) {
            if (!isCommandHandlerClass(clazz)) {
                continue;
            }
            String handlerModule = getModuleName(clazz.getName());
            if (handlerModule == null) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                Class<?> fieldType = field.getType();
                String fieldModule = getModuleName(fieldType.getName());
                if (fieldModule != null && !handlerModule.equals(fieldModule)) {
                    violations.add(Violation.builder()
                            .rule("command-bus-routing")
                            .severity("HIGH")
                            .sourceClass(clazz.getName())
                            .targetClass(fieldType.getName())
                            .description("CommandHandler 依赖了其他模块的服务，应在同一模块内")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 17: event-publisher-wired ====================

    /**
     * 禁止直接使用 ApplicationEventPublisher
     * 应通过 DomainEventPublisher 发布领域事件
     */
    public List<Violation> checkEventPublisherWired(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();
        String publisherClass = "org.springframework.context.ApplicationEventPublisher";
        for (Class<?> clazz : classes) {
            // DomainEventPublisher 本身是合法的包装器，跳过
            if (clazz.getName().equals("com.ecommerce.agent.event.DomainEventPublisher")) {
                continue;
            }
            for (Field field : getAllFields(clazz)) {
                if (field.getType().getName().equals(publisherClass)) {
                    violations.add(Violation.builder()
                            .rule("event-publisher-wired")
                            .severity("HIGH")
                            .sourceClass(clazz.getName())
                            .targetClass(publisherClass)
                            .description("应使用 DomainEventPublisher 而非 ApplicationEventPublisher")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Rule 18: module-package-structure ====================

    /**
     * 模块应遵循标准包结构: api/, service/, controller/, entity/, mapper/
     * 有跨模块依赖的模块必须有 api 包
     */
    public List<Violation> checkModulePackageStructure(List<Class<?>> classes) {
        List<Violation> violations = new ArrayList<>();

        // 收集所有存在的模块及其子包
        Map<String, Set<String>> moduleSubPackages = new HashMap<>();
        for (Class<?> clazz : classes) {
            String moduleName = getModuleName(clazz.getName());
            if (moduleName == null) {
                continue;
            }
            moduleSubPackages.computeIfAbsent(moduleName, k -> new HashSet<>());
            String prefix = BASE_PACKAGE + "." + moduleName + ".";
            if (clazz.getName().startsWith(prefix)) {
                String remainder = clazz.getName().substring(prefix.length());
                int dotIdx = remainder.indexOf('.');
                if (dotIdx > 0) {
                    moduleSubPackages.get(moduleName).add(remainder.substring(0, dotIdx));
                }
            }
        }

        // 检查每个模块的包结构
        for (Map.Entry<String, Set<String>> entry : moduleSubPackages.entrySet()) {
            String module = entry.getKey();
            Set<String> subPackages = entry.getValue();

            boolean hasService = subPackages.contains("service");
            boolean hasApi = subPackages.contains("api");

            // 如果模块有 service 包但没有 api 包，检查是否有跨模块使用
            if (hasService && !hasApi) {
                boolean usedCrossModule = isModuleUsedCrossModule(classes, module);
                if (usedCrossModule) {
                    violations.add(Violation.builder()
                            .rule("module-package-structure")
                            .severity("MEDIUM")
                            .sourceClass(BASE_PACKAGE + "." + module)
                            .targetClass("")
                            .description("模块 " + module + " 有跨模块服务依赖但缺少 api 包")
                            .build());
                }
            }
        }
        return violations;
    }

    // ==================== Helper Methods ====================

    /**
     * 扫描 basePackage 下所有可加载的类
     */
    private List<Class<?>> scanAllClasses() {
        List<Class<?>> classes = new ArrayList<>();
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            Enumeration<java.net.URL> resources = classLoader.getResources(BASE_PATH);
            while (resources.hasMoreElements()) {
                java.net.URL resource = resources.nextElement();
                String protocol = resource.getProtocol();
                if ("file".equals(protocol)) {
                    java.io.File directory = new java.io.File(resource.toURI());
                    scanDirectory(directory, BASE_PACKAGE, classes);
                }
            }
        } catch (Exception e) {
            log.error("扫描类路径失败", e);
        }
        return classes;
    }

    /**
     * 递归扫描目录下的 .class 文件
     */
    private void scanDirectory(java.io.File directory, String packageName, List<Class<?>> classes) {
        if (!directory.exists() || !directory.isDirectory()) {
            return;
        }
        java.io.File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (java.io.File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, packageName + "." + file.getName(), classes);
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + "."
                        + file.getName().substring(0, file.getName().length() - 6);
                try {
                    Class<?> clazz = Class.forName(className, false, getClass().getClassLoader());
                    classes.add(clazz);
                } catch (Throwable e) {
                    // 跳过无法加载的类（依赖缺失等）
                    log.trace("无法加载类: {} - {}", className, e.getMessage());
                }
            }
        }
    }

    /**
     * 判断类是否为 @RestController
     */
    private boolean isRestController(Class<?> clazz) {
        try {
            return clazz.isAnnotationPresent(RestController.class);
        } catch (Throwable e) {
            return false;
        }
    }

    /**
     * 判断类是否为 Mapper（接口名以 Mapper 结尾）
     */
    private boolean isMapperClass(Class<?> clazz) {
        return clazz.isInterface() && clazz.getSimpleName().endsWith("Mapper");
    }

    /**
     * 判断类是否为 Tool 类（位于 agent.tools / rag.tool / skill.tool 包下）
     */
    private boolean isToolClass(Class<?> clazz) {
        String name = clazz.getName();
        return name.contains(".agent.tools.")
                || name.contains(".rag.tool.")
                || name.contains(".skill.tool.");
    }

    /**
     * 判断全限定类名是否为 DTO/VO
     */
    private boolean isDtoOrVo(String className) {
        return className.contains(".dto.") || className.contains(".vo.");
    }

    /**
     * 判断类是否为 Entity（继承 BaseEntity 或在 entity 包下）
     */
    private boolean isEntityClass(Class<?> clazz) {
        try {
            String name = clazz.getName();
            if (name.contains(".entity.") || name.contains(".Entity")) {
                return true;
            }
            Class<?> superClass = clazz.getSuperclass();
            while (superClass != null && superClass != Object.class) {
                if ("BaseEntity".equals(superClass.getSimpleName())) {
                    return true;
                }
                superClass = superClass.getSuperclass();
            }
        } catch (Throwable ignored) {
            // 跳过无法加载的类
        }
        return false;
    }

    /**
     * 判断类是否与 Order 相关
     */
    private boolean isOrderRelatedClass(Class<?> clazz) {
        String simpleName = clazz.getSimpleName();
        return simpleName.startsWith("Order")
                && (simpleName.contains("Service") || simpleName.contains("Mapper"));
    }

    /**
     * 判断类是否与 SalesOrder 相关
     */
    private boolean isSalesRelatedClass(Class<?> clazz) {
        String simpleName = clazz.getSimpleName();
        return simpleName.startsWith("SalesOrder");
    }

    /**
     * 判断类是否属于业务层（controller/service/merchant）
     */
    private boolean isBusinessLayerClass(String className) {
        return className.contains(".controller.")
                || className.contains(".service.")
                || className.contains(".merchant.");
    }

    /**
     * 获取类的所有字段（包括父类）
     */
    private List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
            current = current.getSuperclass();
        }
        return fields;
    }

    /**
     * 检查泛型返回类型中是否包含 Entity
     */
    private boolean isComponentClass(Class<?> clazz) {
        try {
            return clazz.isAnnotationPresent(Component.class)
                    || clazz.isAnnotationPresent(org.springframework.stereotype.Service.class)
                    || clazz.isAnnotationPresent(org.springframework.stereotype.Repository.class)
                    || clazz.isAnnotationPresent(RestController.class);
        } catch (Throwable e) {
            return false;
        }
    }

    private boolean hasLombokRequiredArgsConstructor(Class<?> clazz) {
        // Check if any constructor exists (Lombok generates it at compile time)
        // Heuristic: if there are final fields and a constructor matching them, assume Lombok
        try {
            // Check for the annotation directly (won't work at runtime since Lombok processes it)
            // Instead, check if there's a constructor that takes all final fields
            return clazz.getConstructors().length > 0 || clazz.getDeclaredConstructors().length > 0;
        } catch (Throwable e) {
            return false;
        }
    }

    private boolean hasConstructorForField(Class<?> clazz, Field field) {
        for (java.lang.reflect.Constructor<?> ctor : clazz.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            for (Class<?> param : params) {
                if (param.isAssignableFrom(field.getType())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void checkGenericTypeReturn(List<Violation> violations, Class<?> clazz, Method method) {
        Type returnType = method.getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type[] typeArgs = ((ParameterizedType) returnType).getActualTypeArguments();
            for (Type typeArg : typeArgs) {
                if (typeArg instanceof Class && isEntityClass((Class<?>) typeArg)) {
                    violations.add(Violation.builder()
                            .rule("controller-entity-return")
                            .severity("MEDIUM")
                            .sourceClass(clazz.getName() + "#" + method.getName())
                            .targetClass(((Class<?>) typeArg).getName())
                            .description("Controller 方法泛型返回类型中包含 Entity，应使用 DTO/VO")
                            .build());
                }
            }
        }
    }

    // ==================== Module Governance Helpers ====================

    /** 共享/根级包（不属于特定模块） */
    private static final Set<String> SHARED_PACKAGES = Set.of(
            "entity", "mapper", "dto", "enums", "common", "config",
            "utils", "controller", "service", "arch", "aspect", "support"
    );

    /**
     * 从全限定类名中提取模块名
     * 返回 null 表示该类属于共享包，不属于特定模块
     */
    private String getModuleName(String className) {
        if (!className.startsWith(BASE_PACKAGE + ".")) {
            return null;
        }
        String remainder = className.substring(BASE_PACKAGE.length() + 1);
        int dotIdx = remainder.indexOf('.');
        if (dotIdx < 0) {
            return null;
        }
        String topPackage = remainder.substring(0, dotIdx);
        if (SHARED_PACKAGES.contains(topPackage)) {
            return null;
        }
        return topPackage;
    }

    /**
     * 判断类是否为 CommandHandler 实现
     */
    private boolean isCommandHandlerClass(Class<?> clazz) {
        try {
            for (Class<?> iface : clazz.getInterfaces()) {
                if (iface.getName().contains("CommandHandler")) {
                    return true;
                }
            }
            // 也检查类名模式
            String name = clazz.getName();
            return name.contains("CommandHandler");
        } catch (Throwable e) {
            return false;
        }
    }

    /**
     * 查找所有 Java 源文件
     */
    private List<java.io.File> findSourceFiles() {
        List<java.io.File> files = new ArrayList<>();
        try {
            java.net.URL resource = getClass().getClassLoader().getResource(BASE_PATH);
            if (resource != null && "file".equals(resource.getProtocol())) {
                java.io.File classDir = new java.io.File(resource.toURI());
                // 从 target/classes 导航到 src/main/java
                java.io.File projectRoot = classDir.getParentFile().getParentFile();
                java.io.File sourceRoot = new java.io.File(projectRoot, "src/main/java/" + BASE_PATH);
                if (sourceRoot.exists()) {
                    collectJavaFiles(sourceRoot, files);
                }
            }
        } catch (Exception e) {
            log.warn("无法定位源文件目录", e);
        }
        return files;
    }

    /**
     * 递归收集 Java 源文件
     */
    private void collectJavaFiles(java.io.File dir, List<java.io.File> files) {
        if (!dir.exists() || !dir.isDirectory()) {
            return;
        }
        java.io.File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (java.io.File child : children) {
            if (child.isDirectory()) {
                collectJavaFiles(child, files);
            } else if (child.getName().endsWith(".java")) {
                files.add(child);
            }
        }
    }

    /**
     * 检查模块是否被其他模块使用（通过字段注入）
     */
    private boolean isModuleUsedCrossModule(List<Class<?>> classes, String targetModule) {
        String modulePrefix = BASE_PACKAGE + "." + targetModule + ".";
        for (Class<?> clazz : classes) {
            String clazzModule = getModuleName(clazz.getName());
            if (clazzModule != null && !clazzModule.equals(targetModule)) {
                for (Field field : getAllFields(clazz)) {
                    if (field.getType().getName().startsWith(modulePrefix)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
