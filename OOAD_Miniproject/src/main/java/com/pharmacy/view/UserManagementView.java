
package com.pharmacy.view;

import com.pharmacy.model.User;
import com.pharmacy.service.AuthenticationService;
import com.pharmacy.service.UserService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Route(value = "users", layout = DashboardView.class)
@PageTitle("User Management | Pharmacy Management System")
public class UserManagementView extends VerticalLayout {

    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final Grid<User> grid = new Grid<>(User.class);

    @Autowired
    public UserManagementView(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;

        // Check if user is logged in
        if (!authenticationService.isUserLoggedIn()) {
            getUI().ifPresent(ui -> ui.navigate("login"));
            return;
        }

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("User Management");

        configureGrid();
        updateList();

        Button addUserButton = new Button("Add New User", new Icon(VaadinIcon.PLUS));
        addUserButton.addClickListener(e -> openUserForm(new User()));

        HorizontalLayout toolbar = new HorizontalLayout(addUserButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.END);

        add(title, toolbar, grid);
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.setColumns("id", "username", "fullName", "email");
        grid.getColumnByKey("id").setHeader("ID").setWidth("100px").setFlexGrow(0);
        grid.getColumnByKey("username").setHeader("Username");
        grid.getColumnByKey("fullName").setHeader("Full Name");
        grid.getColumnByKey("email").setHeader("Email");

        // Add action column
        grid.addComponentColumn(user -> {
            HorizontalLayout actions = new HorizontalLayout();

            Button editButton = new Button(new Icon(VaadinIcon.EDIT));
            editButton.addClickListener(e -> openUserForm(user));

            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addClickListener(e -> {
                userService.deleteUser(user.getId());
                updateList();
                Notification notification = Notification.show("User deleted successfully");
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            });

            actions.add(editButton, deleteButton);
            return actions;
        }).setHeader("Actions").setWidth("150px").setFlexGrow(0);
    }

    private void updateList() {
        List<User> users = userService.findAllUsers();
        grid.setItems(users);
    }

    private void openUserForm(User user) {
        Dialog dialog = new Dialog();
        dialog.setWidth("400px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        H2 formTitle = new H2(user.getId() == null ? "Add New User" : "Edit User");

        TextField fullNameField = new TextField("Full Name");
        fullNameField.setWidth("100%");
        fullNameField.setValue(user.getFullName() != null ? user.getFullName() : "");
        fullNameField.setRequired(true);

        TextField usernameField = new TextField("Username");
        usernameField.setWidth("100%");
        usernameField.setValue(user.getUsername() != null ? user.getUsername() : "");
        usernameField.setRequired(true);

        EmailField emailField = new EmailField("Email");
        emailField.setWidth("100%");
        emailField.setValue(user.getEmail() != null ? user.getEmail() : "");
        emailField.setRequired(true);

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setWidth("100%");
        passwordField.setRequired(user.getId() == null); // Required only for new users

        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.setWidthFull();
        buttonLayout.setJustifyContentMode(JustifyContentMode.END);

        Button cancelButton = new Button("Cancel", e -> dialog.close());
        Button saveButton = new Button("Save", e -> {
            if (fullNameField.isEmpty() || usernameField.isEmpty() || emailField.isEmpty() ||
                    (user.getId() == null && passwordField.isEmpty())) {
                Notification notification = Notification.show("Please fill in all required fields");
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            try {
                user.setFullName(fullNameField.getValue());
                user.setUsername(usernameField.getValue());
                user.setEmail(emailField.getValue());

                // Only update password if provided
                if (!passwordField.isEmpty()) {
                    user.setPassword(passwordField.getValue());
                }

                // Ensure user has at least the PHARMACIST role
                if (user.getRole() == null || user.getRole().isEmpty()) {
                    user.setRole("PHARMACIST");
                }

                userService.updateUser(user);
                updateList();
                dialog.close();

                Notification notification = Notification.show("User saved successfully");
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification notification = Notification.show("Error saving user: " + ex.getMessage());
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        buttonLayout.add(cancelButton, saveButton);
        dialogLayout.add(formTitle, fullNameField, usernameField, emailField, passwordField, buttonLayout);
        dialog.add(dialogLayout);
        dialog.open();
    }
}
