package com.pm.frontend.views;

import com.pm.frontend.dto.LoginResponse;
import com.pm.frontend.service.AuthService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinServletResponse;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import jakarta.servlet.http.Cookie;

@Route("login")
@PageTitle("Login | Social App")
@AnonymousAllowed
public class LoginView extends VerticalLayout {

    private final AuthService authService;
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final Button login = new Button("Login");

    public LoginView(AuthService authService) {
        this.authService = authService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Social App");
        Paragraph subtitle = new Paragraph("Sign in to continue");

        username.setPlaceholder("Enter your username");
        username.setWidth("300px");

        password.setPlaceholder("Enter your password");
        password.setWidth("300px");

        login.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        login.setWidth("300px");
        login.addClickListener(e -> handleLogin());

        RouterLink registerLink = new RouterLink("Don't have an account? Register here", RegisterView.class);

        add(
                title,
                subtitle,
                username,
                password,
                login,
                registerLink
        );
    }

    private void handleLogin() {
        String usernameValue = username.getValue();
        String passwordValue = password.getValue();

        if (usernameValue.isEmpty() || passwordValue.isEmpty()) {
            Notification notification = Notification.show("Please enter username and password");
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            LoginResponse response = authService.login(usernameValue, passwordValue);

            if (response != null && response.getToken() != null) {
                // Store JWT in cookie
                Cookie jwtCookie = new Cookie("jwt", response.getToken());
                jwtCookie.setPath("/");
                jwtCookie.setMaxAge(24 * 60 * 60); // 24 hours
                jwtCookie.setHttpOnly(true);

                VaadinServletResponse.getCurrent().addCookie(jwtCookie);

                // Show success notification
                Notification notification = Notification.show("Login successful!");
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

                // Redirect to home
                UI.getCurrent().navigate(HomeView.class);
            } else {
                Notification notification = Notification.show("Login failed");
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } catch (Exception e) {
            Notification notification = Notification.show("Login failed: " + e.getMessage());
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}

