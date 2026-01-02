package com.example.socialgraphservice.architecture;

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
 * These tests verify that the codebase follows DDD architectural rules:
 * - Domain layer independence
 * - Application layer orchestration
 * - Infrastructure layer isolation
 * - Presentation layer boundaries
 *
 * Optimized for Java 25 / Spring Boot 4 / Spring 7
 */
@Tag("architecture")
@DisplayName("Social Graph Service Architecture Tests")
class ArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setup() {
        importedClasses = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.example.socialgraphservice");
    }

    @Test
    @DisplayName("Domain layer should not depend on infrastructure or presentation")
    void domainLayerShouldBeIndependent() {
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..presentation..")
            .because("Domain layer should be independent of infrastructure and presentation")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Application layer should not depend on infrastructure or presentation")
    void applicationLayerShouldNotDependOnInfrastructure() {
        noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..presentation..")
            .because("Application layer should only depend on domain layer")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Presentation layer should not depend on infrastructure")
    void presentationLayerShouldNotDependOnInfrastructure() {
        noClasses()
            .that().resideInAPackage("..presentation..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
            .because("Presentation layer should not directly access infrastructure")
            .check(importedClasses);
    }

    @Test
    @DisplayName("DDD layered architecture should be respected")
    void dddLayeredArchitectureShouldBeRespected() {
        layeredArchitecture()
            .consideringAllDependencies()
            .layer("Presentation").definedBy("..presentation..")
            .layer("Application").definedBy("..application..")
            .layer("Domain").definedBy("..domain..")
            .layer("Infrastructure").definedBy("..infrastructure..")
            .whereLayer("Presentation").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Presentation", "Infrastructure")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Presentation", "Application", "Infrastructure")
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
            .check(importedClasses);
    }

    @Test
    @DisplayName("Controllers should be annotated with @RestController")
    void controllersShouldBeAnnotatedWithRestController() {
        classes()
            .that().resideInAPackage("..presentation..")
            .and().haveSimpleNameEndingWith("Controller")
            .should().beAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
            .because("All controllers should be REST controllers")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Use cases should have UseCase suffix")
    void useCasesShouldHaveProperNaming() {
        classes()
            .that().resideInAPackage("..application.usecase..")
            .should().haveSimpleNameEndingWith("UseCase")
            .because("Use cases should follow naming convention")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Domain services should not use Spring annotations")
    void domainServicesShouldNotUseSpringAnnotations() {
        noClasses()
            .that().resideInAPackage("..domain.service..")
            .should().beAnnotatedWith(org.springframework.stereotype.Service.class)
            .because("Domain services should be framework-agnostic")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Repositories should be interfaces in domain layer")
    void repositoriesShouldBeInterfaces() {
        classes()
            .that().resideInAPackage("..domain.repository..")
            .and().haveSimpleNameEndingWith("Repository")
            .should().beInterfaces()
            .because("Repository interfaces should be in domain layer")
            .check(importedClasses);
    }

    @Test
    @DisplayName("Infrastructure implementations should implement domain interfaces")
    void infrastructureImplementationsShouldImplementDomainInterfaces() {
        classes()
            .that().resideInAPackage("..infrastructure.persistence..")
            .and().haveSimpleNameEndingWith("Repository")
            .should().implement(com.example.socialgraphservice.domain.repository.SocialGraphRepository.class)
                .orShould().implement(com.example.socialgraphservice.domain.repository.UserRepository.class)
            .because("Infrastructure repositories should implement domain repository interfaces")
            .check(importedClasses);
    }
}

