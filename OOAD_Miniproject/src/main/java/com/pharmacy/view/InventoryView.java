// package com.pharmacy.view;

// import java.util.List;

// import com.pharmacy.model.Medicine;
// import com.pharmacy.service.MedicineService;
// import com.pharmacy.service.NotificationService;
// import com.vaadin.flow.component.button.Button;
// import com.vaadin.flow.component.button.ButtonVariant;
// import com.vaadin.flow.component.dialog.Dialog;
// import com.vaadin.flow.component.grid.Grid;
// import com.vaadin.flow.component.html.H1;

// import com.vaadin.flow.component.notification.Notification;
// import com.vaadin.flow.component.notification.NotificationVariant;
// import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
// import com.vaadin.flow.component.orderedlayout.VerticalLayout;
// import com.vaadin.flow.router.Route;
// import org.springframework.beans.factory.annotation.Autowired;

// @Route("")
// public class InventoryView extends VerticalLayout {

//     private final MedicineService medicineService;
//     private final NotificationService notificationService;
//     private final Grid<Medicine> grid = new Grid<>(Medicine.class);

//     @Autowired
//     public InventoryView(MedicineService medicineService,
//             NotificationService notificationService) {
//         this.medicineService = medicineService;
//         this.notificationService = notificationService;

//         // Your existing setup
//         setupGrid();
//         addToolbar();
//         add(grid);
//         updateList();

//         // New alert features
//         addAlertIndicators();
//         showCriticalAlerts();
//         showAlertsNotification();

//     }

//     // 1. Your existing grid setup (unchanged)
//     private void setupGrid() {
//         grid.removeAllColumns();
//         grid.addColumn(Medicine::getName).setHeader("Name");
//        // grid.addColumn(Medicine::getManufacturer).setHeader("Manufacturer");
//         grid.addColumn(Medicine::getQuantity).setHeader("Stock");
//         grid.addColumn(Medicine::getPrice).setHeader("Price");
//         grid.addColumn(Medicine::getExpiryDate).setHeader("Expiry Date");
//         grid.addComponentColumn(medicine -> new Button("Edit", e -> openMedicineForm(medicine))).setHeader("Actions");

//         grid.addComponentColumn(medicine -> {
//             Button deleteBtn = new Button("Delete");
//             deleteBtn.addClickListener(e -> deleteMedicine(medicine));
//             return deleteBtn;
//         });

//     }

//     // 2. Your existing toolbar (unchanged)
//     private void addToolbar() {
//         HorizontalLayout toolbar = new HorizontalLayout(
//                 new H1("Pharmacy Inventory"),
//                 new Button("Add New Medicine", e -> openMedicineForm(new Medicine())));
//         toolbar.setAlignItems(Alignment.CENTER);
//         toolbar.setWidthFull();
//         add(toolbar);
//     }

//     // 3. NEW: Alert indicators at top
//     private void addAlertIndicators() {
//         HorizontalLayout alertBar = new HorizontalLayout();
//         alertBar.setSpacing(true);

//         // Low stock alert
//         if (!notificationService.getLowStockMedicines().isEmpty()) {
//             Button lowStockBtn = new Button(
//                     "⚠️ Low Stock: " + notificationService.getLowStockMedicines().size(),
//                     e -> Notification.show("Check Alerts page for details"));
//             lowStockBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
//             alertBar.add(lowStockBtn);
//         }

//         // Expiring soon alert
//         if (!notificationService.getExpiringMedicines().isEmpty()) {
//             Button expiringBtn = new Button(
//                     "⚠️ Expiring Soon: " + notificationService.getExpiringMedicines().size(),
//                     e -> Notification.show("Check Alerts page for details"));
//             expiringBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
//             alertBar.add(expiringBtn);
//         }

//         if (alertBar.getComponentCount() > 0) {
//             addComponentAsFirst(alertBar); // Add at top
//         }
//     }

//     // 4. NEW: Show critical alerts on load
//     private void showCriticalAlerts() {
//         // Expired medicines
//         if (!notificationService.getExpiredMedicines().isEmpty()) {
//             Notification.show(
//                     "Warning: " + notificationService.getExpiredMedicines().size() +
//                             " medicines have expired!",
//                     5000,
//                     Notification.Position.TOP_END).addThemeVariants(NotificationVariant.LUMO_ERROR);
//         }
//     }

//     private void showAlertsNotification() {
//         List<Medicine> expiringSoon = notificationService.getExpiringMedicines();
//         List<Medicine> lowStock = notificationService.getLowStockMedicines();

//         if (!expiringSoon.isEmpty() || !lowStock.isEmpty()) {
//             String message = "";
//             if (!expiringSoon.isEmpty()) {
//                 message += "⚠️ Expiring soon: " + expiringSoon.size() + " ";
//             }
//             if (!lowStock.isEmpty()) {
//                 message += "⚠️ Low stock: " + lowStock.size();
//             }

//             Button viewAlertsBtn = new Button(message, e -> getUI().ifPresent(ui -> ui.navigate("alerts")));
//             viewAlertsBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

//             HorizontalLayout persistentAlertBar = new HorizontalLayout(viewAlertsBtn);
//             persistentAlertBar.setAlignItems(Alignment.CENTER);
//             persistentAlertBar.setPadding(true);
//             persistentAlertBar.setSpacing(true);

//             addComponentAsFirst(persistentAlertBar); // 👈 Always visible at the top
//         }
//     }

//     private void openMedicineForm(Medicine medicine) {
//         Dialog dialog = new Dialog();
//         MedicineForm form = new MedicineForm(medicine);

//         form.addSaveListener(e -> {
//             try {
//                 medicineService.saveMedicine(e.getMedicine());
//                 Notification.show("Medicine saved successfully");
//                 updateList();
//                 dialog.close();
//             } catch (Exception ex) {
//                 Notification.show("Error: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
//             }
//         });

//         form.addCancelListener(e -> dialog.close());
//         dialog.add(form);
//         dialog.open();
//     }

//     // 5. Your existing methods (unchanged)
//     private void updateList() {
//         grid.setItems(medicineService.getAllMedicines());
//     }

//     private void deleteMedicine(Medicine medicine) {
//         // Your existing delete logic
//         medicineService.deleteMedicine(medicine.getId());
//         Notification.show("Deleted: " + medicine.getName());
//         updateList();
//     }
// }

package com.pharmacy.view;

import java.util.List;

import com.pharmacy.model.Medicine;
import com.pharmacy.repository.MedicineRepository;
import com.pharmacy.service.MedicineService;
import com.pharmacy.service.NotificationService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "inventory")
public class InventoryView extends VerticalLayout {

    private final MedicineService medicineService;
    private final NotificationService notificationService;

    private final Grid<Medicine> grid = new Grid<>(Medicine.class);

    @Autowired
    public InventoryView(MedicineService medicineService,
            NotificationService notificationService, MedicineRepository medicineRepository) {
        this.medicineService = medicineService;
        this.notificationService = notificationService;

        setupGrid();
        addToolbar();
        add(grid);
        updateList();

        addAlertIndicators();
        showCriticalAlerts();
        showAlertsNotification();
        add(new H3("Pharmacist - Sell Medicine"));
        add(new SellForm(medicineService, medicineRepository));

    }

    private void setupGrid() {
        grid.removeAllColumns();
        grid.addColumn(Medicine::getName).setHeader("Name");
        grid.addColumn(Medicine::getCategory).setHeader("Category");
        grid.addColumn(Medicine::getQuantity).setHeader("Stock");
        grid.addColumn(Medicine::getPrice).setHeader("Price");
        grid.addColumn(Medicine::getExpiryDate).setHeader("Expiry Date");

        // Add action buttons
        grid.addComponentColumn(medicine -> new Button("Edit", e -> openMedicineForm(medicine)))
                .setHeader("Actions");

        grid.addComponentColumn(medicine -> {
            Button deleteBtn = new Button("Delete");
            deleteBtn.addClickListener(e -> deleteMedicine(medicine));
            return deleteBtn;
        });

    }

    private void addToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout(
                new H1("Pharmacy Inventory"),
                new Button("Add New Medicine", e -> openMedicineForm(new Medicine())));
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setWidthFull();
        add(toolbar);
    }

    private void addAlertIndicators() {
        HorizontalLayout alertBar = new HorizontalLayout();
        alertBar.setSpacing(true);

        if (!notificationService.getLowStockMedicines().isEmpty()) {
            Button lowStockBtn = new Button(
                    "⚠️ Low Stock: " + notificationService.getLowStockMedicines().size(),
                    e -> Notification.show("Check Alerts page for details"));
            lowStockBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
            alertBar.add(lowStockBtn);
        }

        if (!notificationService.getExpiringMedicines().isEmpty()) {
            Button expiringBtn = new Button(
                    "⚠️ Expiring Soon: " + notificationService.getExpiringMedicines().size(),
                    e -> Notification.show("Check Alerts page for details"));
            expiringBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            alertBar.add(expiringBtn);
        }

        if (alertBar.getComponentCount() > 0) {
            addComponentAsFirst(alertBar);
        }
    }

    private void showCriticalAlerts() {
        if (!notificationService.getExpiredMedicines().isEmpty()) {
            Notification.show(
                    "Warning: " + notificationService.getExpiredMedicines().size() + " medicines have expired!",
                    5000,
                    Notification.Position.TOP_END).addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void showAlertsNotification() {
        List<Medicine> expiringSoon = notificationService.getExpiringMedicines();
        List<Medicine> lowStock = notificationService.getLowStockMedicines();

        if (!expiringSoon.isEmpty() || !lowStock.isEmpty()) {
            String message = "";
            if (!expiringSoon.isEmpty()) {
                message += "⚠️ Expiring soon: " + expiringSoon.size() + " ";
            }
            if (!lowStock.isEmpty()) {
                message += "⚠️ Low stock: " + lowStock.size();
            }

            Button viewAlertsBtn = new Button(message, e -> getUI().ifPresent(ui -> ui.navigate("alerts")));
            viewAlertsBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

            HorizontalLayout persistentAlertBar = new HorizontalLayout(viewAlertsBtn);
            persistentAlertBar.setAlignItems(Alignment.CENTER);
            persistentAlertBar.setPadding(true);
            persistentAlertBar.setSpacing(true);

            addComponentAsFirst(persistentAlertBar); // 👈 Always visible at the top
        }
    }

    private void openMedicineForm(Medicine medicine) {
        Dialog dialog = new Dialog();
        MedicineForm form = new MedicineForm(medicine);

        form.addSaveListener(e -> {
            try {
                medicineService.saveMedicine(e.getMedicine());
                Notification.show("Medicine saved successfully");
                updateList();
                dialog.close();
            } catch (Exception ex) {
                Notification.show("Error: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
            }
        });

        form.addCancelListener(e -> dialog.close());
        dialog.add(form);
        dialog.open();
    }

    private void updateList() {
        grid.setItems(medicineService.getAllMedicines());
    }

    private void deleteMedicine(Medicine medicine) {
        medicineService.deleteMedicine(medicine.getId());
        Notification.show("Deleted: " + medicine.getName());
        updateList();
    }

}
