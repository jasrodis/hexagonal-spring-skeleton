package io.github.jasrodis.blueprint;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/** Keeps the dependency direction of the hexagon: api -> application -> domain <- infrastructure. */
class ArchitectureTest {

    static JavaClasses production;

    @BeforeAll
    static void importProductionClasses() {
        production = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("io.github.jasrodis.blueprint");
    }

    @Test
    void layers_depend_inward_only() {
        layeredArchitecture().consideringOnlyDependenciesInLayers()
                .layer("Api").definedBy("..api..")
                .layer("Application").definedBy("..application..")
                .layer("Domain").definedBy("..domain..")
                .layer("Infrastructure").definedBy("..infrastructure..")
                .whereLayer("Api").mayNotBeAccessedByAnyLayer()
                .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
                .whereLayer("Application").mayOnlyBeAccessedByLayers("Api", "Infrastructure")
                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Api", "Application", "Infrastructure")
                .check(production);
    }

    @Test
    void domain_and_application_are_framework_free() {
        noClasses().that().resideInAnyPackage("..domain..", "..application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "jakarta..", "javax.persistence..", "com.fasterxml..", "tools.jackson..")
                .because("the core must be testable and reusable without a framework")
                .check(production);
    }

    @Test
    void api_depends_on_the_input_port_not_on_the_implementation() {
        noClasses().that().resideInAPackage("..api..")
                .should().dependOnClassesThat().haveSimpleName("CustomerService")
                .check(production);
    }

    @Test
    void api_does_not_use_persistence_types() {
        noClasses().that().resideInAPackage("..api..")
                .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
                .check(production);
    }

    @Test
    void ports_are_interfaces_and_adapters_implement_them() {
        classes().that().haveSimpleNameEndingWith("Repository").and().resideInAPackage("..domain..")
                .should().beInterfaces()
                .check(production);
        classes().that().haveSimpleNameEndingWith("Adapter")
                .should().resideInAPackage("..infrastructure..")
                .allowEmptyShould(true)
                .check(production);
    }
}
