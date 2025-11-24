package com.pm.frontend.views;

import com.pm.frontend.security.SecurityService;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profile | Social App")
@PermitAll
public class ProfileView extends VerticalLayout {

    private final SecurityService securityService;

    public ProfileView(SecurityService securityService) {
        this.securityService = securityService;

        setSizeFull();
        setPadding(true);

        var user = securityService.getAuthenticatedUser();
        String username = user != null ? user.getUsername() : "Guest";

        H2 title = new H2("Profile: " + username);
        Paragraph description = new Paragraph(
                "This is your profile page. Here you can view and edit your profile information."
        );

        add(title, description);
    }
}

