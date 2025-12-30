package com.pm.authservice.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * Architecture Tests using ArchUnit
 *
 * These tests verify that the codebase follows the defined architectural rules:
 * - Layer dependencies (Controller -> Service -> Repository)
 * - Package structure
 * - Naming conventions
 * - Spring Boot 4 / Spring 7 best practices
 */
@Tag("architecture")
@DisplayName("Architecture Tests")
class ArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setup() {
        importedClasses = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.pm.authservice");
    }

    @Test
    @DisplayName("Controllers should not access Repositories directly")
    void controllersShouldNotAccessRepositories() {
        noClasses()
            .that().resideInAPackage("..controller..")
            .should().dependOnClassesThat().resideInAPackage("..repository..")
            .because("Controllers should use Services, not Repositories directly")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Services should not depend on Controllers")
    void servicesShouldNotDependOnControllers() {
        noClasses()
            .that().resideInAPackage("..service..")
            .should().dependOnClassesThat().resideInAPackage("..controller..")
            .because("Services should not know about Controllers")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Repositories should not depend on Services or Controllers")
    void repositoriesShouldNotDependOnServicesOrControllers() {
        noClasses()
            .that().resideInAPackage("..repository..")
            .should().dependOnClassesThat().resideInAnyPackage("..service..", "..controller..")
            .because("Repositories should be independent of higher layers")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Layered architecture should be respected")
    void layeredArchitectureShouldBeRespected() {
        layeredArchitecture()
            .consideringAllDependencies()
            .layer("Controller").definedBy("..controller..")
            .layer("Service").definedBy("..service..")
            .layer("Repository").definedBy("..repository..")
            .layer("Model").definedBy("..model..", "..entity..", "..dto..")
            .whereLayer("Controller").mayNotBeAccessedByAnyLayer()
            .whereLayer("Service").mayOnlyBeAccessedByLayers("Controller", "Service")
            .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Controllers should be annotated with @RestController")
    void controllersShouldBeAnnotatedWithRestController() {
        classes()
            .that().resideInAPackage("..controller..")
            .and().haveSimpleNameEndingWith("Controller")
            .should().beAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
            .because("All controllers should be REST controllers")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Services should be annotated with @Service")
    void servicesShouldBeAnnotatedWithService() {
        classes()
            .that().resideInAPackage("..service..")
            .and().haveSimpleNameEndingWith("ServiceImpl")
            .should().beAnnotatedWith(org.springframework.stereotype.Service.class)
            .because("Service implementations should be annotated with @Service")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Repositories should be interfaces extending JpaRepository")
    void repositoriesShouldBeInterfaces() {
        classes()
            .that().resideInAPackage("..repository..")
            .and().haveSimpleNameEndingWith("Repository")
            .should().beInterfaces()
            .because("Repositories should be interfaces")
            .check(importedClasses);
    }

    @Test
    @DisplayName("DTOs should not have setters (immutable)")
    void dtosShouldBeImmutable() {
        classes()
            .that().resideInAPackage("..dto..")
            .and().haveSimpleNameEndingWith("DTO")
            .should().haveOnlyFinalFields()
            .because("DTOs should be immutable (use records in Java 25)")
            .check(importedClasses);
    }

    @Test
    @DisplayName("No classes should use System.out or System.err")
    void noClassesShouldUseSystemOutOrErr() {
        noClasses()
            .should().accessClassesThat().belongToAnyOf(System.class)
            .because("Use proper logging instead of System.out/err")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Exception classes should end with 'Exception'")
    void exceptionClassesShouldEndWithException() {
        classes()
            .that().areAssignableTo(Exception.class)
            .should().haveSimpleNameEndingWith("Exception")
            .because("Exception naming convention")
            .check(importedClasses);
    }
}

