package com.pm.frontend.views;

import com.pm.frontend.security.SecurityService;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Home | Social App")
@PermitAll
public class HomeView extends VerticalLayout {

    private final SecurityService securityService;

    public HomeView(SecurityService securityService) {
        this.securityService = securityService;

        setSizeFull();
        setPadding(true);

        var user = securityService.getAuthenticatedUser();
        String username = user != null ? user.getUsername() : "Guest";

        H2 welcome = new H2("Welcome to Social App, " + username + "!");
        Paragraph description = new Paragraph(
                "This is a modern social media application built with Vaadin and Spring Boot. " +
                "Use the navigation menu to explore different features."
        );

        add(welcome, description);
    }
}

