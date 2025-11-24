package com.pm.frontend.views;

import com.pm.frontend.dto.LoginResponse;
import com.pm.frontend.dto.RegisterRequest;
import com.pm.frontend.service.AuthService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinServletResponse;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import jakarta.servlet.http.Cookie;

@Route("register")
@PageTitle("Register | Social App")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    private final AuthService authService;
    private final TextField username = new TextField("Username");
    private final EmailField email = new EmailField("Email");
    private final TextField fullName = new TextField("Full Name");
    private final PasswordField password = new PasswordField("Password");
    private final PasswordField confirmPassword = new PasswordField("Confirm Password");
    private final Button register = new Button("Register");

    public RegisterView(AuthService authService) {
        this.authService = authService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Create Account");
        Paragraph subtitle = new Paragraph("Join our social network");

        username.setPlaceholder("Choose a username");
        username.setWidth("300px");

        email.setPlaceholder("Enter your email");
        email.setWidth("300px");

        fullName.setPlaceholder("Enter your full name");
        fullName.setWidth("300px");

        password.setPlaceholder("Choose a password");
        password.setWidth("300px");

        confirmPassword.setPlaceholder("Confirm your password");
        confirmPassword.setWidth("300px");

        register.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        register.setWidth("300px");
        register.addClickListener(e -> handleRegister());

        RouterLink loginLink = new RouterLink("Already have an account? Login here", LoginView.class);

        add(
                title,
                subtitle,
                username,
                email,
                fullName,
                password,
                confirmPassword,
                register,
                loginLink
        );
    }

    private void handleRegister() {
        String usernameValue = username.getValue();
        String emailValue = email.getValue();
        String fullNameValue = fullName.getValue();
        String passwordValue = password.getValue();
        String confirmPasswordValue = confirmPassword.getValue();

        if (usernameValue.isEmpty() || emailValue.isEmpty() ||
            fullNameValue.isEmpty() || passwordValue.isEmpty()) {
            Notification notification = Notification.show("Please fill in all fields");
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        if (!passwordValue.equals(confirmPasswordValue)) {
            Notification notification = Notification.show("Passwords do not match");
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            RegisterRequest request = new RegisterRequest(
                    usernameValue,
                    emailValue,
                    passwordValue,
                    fullNameValue
            );

            LoginResponse response = authService.register(request);

            if (response != null && response.getToken() != null) {
                // Store JWT in cookie
                Cookie jwtCookie = new Cookie("jwt", response.getToken());
                jwtCookie.setPath("/");
                jwtCookie.setMaxAge(24 * 60 * 60); // 24 hours
                jwtCookie.setHttpOnly(true);

                VaadinServletResponse.getCurrent().addCookie(jwtCookie);

                // Show success notification
                Notification notification = Notification.show("Registration successful!");
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

                // Redirect to home
                UI.getCurrent().navigate(HomeView.class);
            } else {
                Notification notification = Notification.show("Registration failed");
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } catch (Exception e) {
            Notification notification = Notification.show("Registration failed: " + e.getMessage());
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}

