package com.pharmacy.view;

import com.pharmacy.model.User;
import com.pharmacy.service.AuthenticationService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.springframework.beans.factory.annotation.Autowired;

@Route("dashboard")
@PageTitle("Dashboard | Pharmacy Management System")
public class DashboardView extends AppLayout {

    private final AuthenticationService authenticationService;

    @Autowired
    public DashboardView(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;

        // Check if user is logged in
        if (!authenticationService.isUserLoggedIn()) {
            getUI().ifPresent(ui -> ui.navigate("login"));
            return;
        }

        User currentUser = authenticationService.getCurrentUser();

        // Create header
        DrawerToggle toggle = new DrawerToggle();

        H1 title = new H1("Pharmacy Management System");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        HorizontalLayout header = new HorizontalLayout(toggle, title);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(title);
        header.setWidth("100%");
        header.addClassNames("py-0", "px-m");

        // User info and logout
        Span userInfo = new Span("Welcome, " + currentUser.getFullName());
        Button logoutButton = new Button("Logout", e -> authenticationService.logout());
        logoutButton.setIcon(new Icon(VaadinIcon.SIGN_OUT));

        HorizontalLayout userActions = new HorizontalLayout(userInfo, logoutButton);
        userActions.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        header.add(userActions);

        addToNavbar(header);

        // Create navigation tabs
        Tabs tabs = getTabs();
        addToDrawer(tabs);

        // Set content
        setContent(createDashboardContent(currentUser));
    }

    private Component createDashboardContent(User user) {
        VerticalLayout dashboardContent = new VerticalLayout();
        dashboardContent.setSizeFull();
        dashboardContent.setPadding(true);
        dashboardContent.setSpacing(true);

        H3 welcomeHeader = new H3("Welcome to the Pharmacy Management System");

        // Dashboard summary cards
        HorizontalLayout summaryCards = new HorizontalLayout();
        summaryCards.setWidthFull();
        summaryCards.setSpacing(true);

        // Inventory summary card
        VerticalLayout inventoryCard = createSummaryCard(
                "Inventory Management",
                "Manage medicine inventory, track stock levels, and receive alerts for low stock and expiring medicines.",
                VaadinIcon.PACKAGE);

        // Sales summary card
        VerticalLayout salesCard = createSummaryCard(
                "Sales & Reports",
                "View daily sales reports, analyze purchase trends, and track customer purchase patterns.",
                VaadinIcon.CHART);

        // Medicine info card
        VerticalLayout medicineInfoCard = createSummaryCard(
                "Medicine Information",
                "Search medicines by name, filter by expiry date, and view detailed medicine descriptions.",
                VaadinIcon.SEARCH);

        summaryCards.add(inventoryCard, salesCard, medicineInfoCard);

        dashboardContent.add(welcomeHeader, summaryCards);
        return dashboardContent;
    }

    private VerticalLayout createSummaryCard(String title, String description, VaadinIcon icon) {
        VerticalLayout card = new VerticalLayout();
        card.setWidth("30%");
        card.getStyle()
                .set("background-color", "var(--lumo-base-color)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("box-shadow", "var(--lumo-box-shadow-xs)")
                .set("padding", "var(--lumo-space-m)");

        Icon cardIcon = new Icon(icon);
        cardIcon.setSize("2em");
        cardIcon.getStyle().set("color", "var(--lumo-primary-color)");

        H3 cardTitle = new H3(title);
        cardTitle.getStyle().set("margin-top", "var(--lumo-space-s)");

        Span cardDescription = new Span(description);

        card.add(cardIcon, cardTitle, cardDescription);
        return card;
    }

    private Tabs getTabs() {
        Tabs tabs = new Tabs();
        tabs.add(
                createTab(VaadinIcon.DASHBOARD, "Dashboard", DashboardView.class),
                createTab(VaadinIcon.PACKAGE, "Inventory", InventoryView.class),
                createTab(VaadinIcon.SEARCH, "Medicine Search", MedicineSearchView.class),
                createTab(VaadinIcon.USERS, "User Management", UserManagementView.class),
                createTab(VaadinIcon.CHART, "Reports", ReportView.class));
        tabs.setOrientation(Tabs.Orientation.VERTICAL);
        return tabs;
    }

    private Tab createTab(VaadinIcon viewIcon, String viewName, Class<? extends Component> viewClass) {
        Icon icon = viewIcon.create();
        icon.getStyle().set("box-sizing", "border-box")
                .set("margin-inline-end", "var(--lumo-space-m)")
                .set("margin-inline-start", "var(--lumo-space-xs)")
                .set("padding", "var(--lumo-space-xs)");

        RouterLink link = new RouterLink();
        link.add(icon, new Span(viewName));
        link.setRoute(viewClass);
        link.setTabIndex(-1);

        return new Tab(link);
    }
}