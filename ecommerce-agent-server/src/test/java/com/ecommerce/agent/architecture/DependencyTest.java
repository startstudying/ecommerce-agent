package com.ecommerce.agent.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * 架构依赖规则测试
 * 强制 AI 模块与业务模块之间的边界
 */
class DependencyTest {

    @Test
    void commerce_should_not_depend_on_ai() {
        var classes = new ClassFileImporter().importPackages("com.ecommerce.agent");

        ArchRule rule = noClasses()
                .that().resideInAPackage("..commerce..")
                .should().dependOnClassesThat()
                .resideInAPackage("..ai..");

        rule.check(classes);
    }

    @Test
    void tenant_should_not_depend_on_ai() {
        var classes = new ClassFileImporter().importPackages("com.ecommerce.agent");

        ArchRule rule = noClasses()
                .that().resideInAPackage("..tenant..")
                .should().dependOnClassesThat()
                .resideInAPackage("..ai..");

        rule.check(classes);
    }
}
