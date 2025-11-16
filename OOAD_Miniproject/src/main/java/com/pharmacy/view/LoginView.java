package com.pharmacy.view;

import com.pharmacy.service.AuthenticationService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.springframework.beans.factory.annotation.Autowired;

@Route("login")
@PageTitle("Login | Pharmacy Management System")
public class LoginView extends VerticalLayout {

    private final AuthenticationService authenticationService;

    @Autowired
    public LoginView(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // Create login form
        VerticalLayout loginForm = new VerticalLayout();
        loginForm.setWidth("400px");
        loginForm.setAlignItems(Alignment.CENTER);

        H1 title = new H1("Pharmacy Management System");
        H3 subtitle = new H3("Login");

        TextField usernameField = new TextField("Username");
        usernameField.setWidth("100%");
        usernameField.setRequired(true);

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setWidth("100%");
        passwordField.setRequired(true);

        Button loginButton = new Button("Login", event -> {
            String username = usernameField.getValue();
            String password = passwordField.getValue();

            if (username.isEmpty() || password.isEmpty()) {
                Notification notification = Notification.show("Please enter username and password");
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            // Using authenticationService here
            boolean isAuthenticated = authenticationService.authenticate(username, password);
            if (isAuthenticated) {
                UI.getCurrent().navigate("dashboard");
            } else {
                Notification notification = Notification.show("Invalid username or password");
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        loginButton.setWidth("100%");

        RouterLink registerLink = new RouterLink("Don't have an account? Register here", RegistrationView.class);

        loginForm.add(title, subtitle, usernameField, passwordField, loginButton, registerLink);
        add(loginForm);
    }
}