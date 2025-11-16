// src/main/java/com/pharmacy/service/AuthenticationService.java
package com.pharmacy.service;

import com.pharmacy.model.User;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthenticationService {

    private static final String CURRENT_USER_SESSION_ATTRIBUTE = "currentUser";
    
    private final UserService userService;

    @Autowired
    public AuthenticationService(UserService userService) {
        this.userService = userService;
    }

    public boolean authenticate(String username, String password) {
        boolean isAuthenticated = userService.authenticate(username, password);
        
        if (isAuthenticated) {
            Optional<User> user = userService.findByUsername(username);
            user.ifPresent(this::setCurrentUser);
        }
        
        return isAuthenticated;
    }

    public void logout() {
        VaadinSession.getCurrent().setAttribute(CURRENT_USER_SESSION_ATTRIBUTE, null);
        UI.getCurrent().navigate("login");
    }

    public User getCurrentUser() {
        return (User) VaadinSession.getCurrent().getAttribute(CURRENT_USER_SESSION_ATTRIBUTE);
    }

    public void setCurrentUser(User user) {
        VaadinSession.getCurrent().setAttribute(CURRENT_USER_SESSION_ATTRIBUTE, user);
    }

    public boolean isUserLoggedIn() {
        return getCurrentUser() != null;
    }

    public boolean hasRole(String role) {
        User currentUser = getCurrentUser();
        return currentUser != null && currentUser.getRole() != null && 
               currentUser.getRole().equalsIgnoreCase(role);
    }
}