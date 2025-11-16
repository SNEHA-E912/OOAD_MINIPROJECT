package com.pharmacy.view;

import com.pharmacy.model.User;
import com.pharmacy.service.UserService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.springframework.beans.factory.annotation.Autowired;

@Route("register")
@PageTitle("Register | Pharmacy Management System")
public class RegistrationView extends VerticalLayout {

    private final UserService userService;

    @Autowired
    public RegistrationView(UserService userService) {
        this.userService = userService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        VerticalLayout registrationForm = new VerticalLayout();
        registrationForm.setWidth("400px");
        registrationForm.setAlignItems(Alignment.CENTER);

        H1 title = new H1("Pharmacy Management System");
        H3 subtitle = new H3("Register New Account");

        TextField fullNameField = new TextField("Full Name");
        fullNameField.setWidth("100%");
        fullNameField.setRequired(true);

        TextField usernameField = new TextField("Username");
        usernameField.setWidth("100%");
        usernameField.setRequired(true);

        EmailField emailField = new EmailField("Email");
        emailField.setWidth("100%");
        emailField.setRequired(true);

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setWidth("100%");
        passwordField.setRequired(true);

        PasswordField confirmPasswordField = new PasswordField("Confirm Password");
        confirmPasswordField.setWidth("100%");
        confirmPasswordField.setRequired(true);

        Button registerButton = new Button("Register", event -> {
            if (fullNameField.isEmpty() || usernameField.isEmpty() || emailField.isEmpty() || 
                passwordField.isEmpty() || confirmPasswordField.isEmpty()) {
                Notification.show("Please fill in all required fields")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            if (!passwordField.getValue().equals(confirmPasswordField.getValue())) {
                Notification.show("Passwords do not match")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            try {
                User user = new User();
                user.setFullName(fullNameField.getValue());
                user.setUsername(usernameField.getValue());
                user.setEmail(emailField.getValue());
                user.setPassword(passwordField.getValue());
                // Role is automatically set to "PHARMACIST" in User constructor

                userService.registerUser(user);
                
                Notification.show("Registration successful! Please login.")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                
                UI.getCurrent().navigate("login");
            } catch (Exception e) {
                Notification.show("Registration failed: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        registerButton.setWidth("100%");

        RouterLink loginLink = new RouterLink("Already have an account? Login here", LoginView.class);

        registrationForm.add(title, subtitle, fullNameField, usernameField, emailField, 
                          passwordField, confirmPasswordField, registerButton, loginLink);
        add(registrationForm);
    }
}