package com.pharmacy.view;

import com.pharmacy.service.AuthenticationService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "main")
@PageTitle("Pharmacy Management System")
public class MainView extends VerticalLayout implements BeforeEnterObserver {

    private final AuthenticationService authenticationService;

    @Autowired
    public MainView(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authenticationService.isUserLoggedIn()) {
            event.forwardTo(DashboardView.class);
        } else {
            event.forwardTo(LoginView.class);
        }
    }
}