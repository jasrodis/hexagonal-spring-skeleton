package io.github.jasrodis.blueprint;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.library.dependencies.SliceAssignment;
import com.tngtech.archunit.library.dependencies.SliceIdentifier;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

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
                .layer("Config").definedBy("..config..")
                .layer("Api").definedBy("..api..")
                .layer("Application").definedBy("..application..")
                .layer("Domain").definedBy("..domain..")
                .layer("Infrastructure").definedBy("..infrastructure..")
                .whereLayer("Config").mayNotBeAccessedByAnyLayer()
                .whereLayer("Api").mayOnlyBeAccessedByLayers("Config")
                .whereLayer("Infrastructure").mayOnlyBeAccessedByLayers("Config")
                .whereLayer("Application").mayOnlyBeAccessedByLayers("Api", "Infrastructure", "Config")
                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Api", "Application", "Infrastructure", "Config")
                .check(production);
    }

    @Test
    void features_do_not_depend_on_each_other() {
        slices().assignedFrom(new SliceAssignment() {
            @Override
            public SliceIdentifier getIdentifierOf(JavaClass javaClass) {
                String name = javaClass.getPackageName();
                for (String feature : new String[]{"customer", "product"}) {
                    if (name.startsWith("io.github.jasrodis.blueprint." + feature)) {
                        return SliceIdentifier.of(feature);
                    }
                }
                return SliceIdentifier.ignore();
            }

            @Override
            public String getDescription() {
                return "feature";
            }
        }).should().notDependOnEachOther().check(production);
    }

    @Test
    void the_query_side_does_not_use_the_aggregate_or_its_repository() {
        noClasses().that().resideInAPackage("..product.application.query..")
                .should().dependOnClassesThat().haveSimpleName("ProductRepository")
                .orShould().dependOnClassesThat().haveSimpleName("Product")
                .because("queries read the read model and never load the aggregate")
                .check(production);
    }

    @Test
    void the_command_side_does_not_use_the_read_model() {
        noClasses().that().resideInAPackage("..product.application.command..")
                .should().dependOnClassesThat().resideInAPackage("..product.application.query..")
                .check(production);
    }

    @Test
    void api_flavors_are_independent_of_each_other() {
        slices().matching("..customer.api.(*)..").should().notDependOnEachOther().check(production);
    }

    @Test
    void persistence_flavors_are_independent_of_each_other() {
        slices().matching("..customer.infrastructure.persistence.(*)..").should().notDependOnEachOther().check(production);
    }

    @Test
    void only_application_scans_for_components() {
        classes().that().areAnnotatedWith(SpringBootApplication.class).or().areAnnotatedWith(ComponentScan.class)
                .should().haveSimpleName("Application")
                .check(production);
    }

    @Test
    void configuration_classes_live_in_config_packages() {
        classes().that().areAnnotatedWith(Configuration.class)
                .should().resideInAPackage("..config..")
                .check(production);
    }

    @Test
    void beans_are_declared_in_configuration_not_with_stereotypes() {
        noClasses()
                .should().beAnnotatedWith(Component.class)
                .orShould().beAnnotatedWith(Service.class)
                .orShould().beAnnotatedWith(Repository.class)
                .because("stereotypes rely on scanning, and beans are declared programmatically in config packages")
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
