package com.pharmacy.view;

import com.pharmacy.model.Medicine;
import com.pharmacy.service.NotificationService;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import java.util.List;

@Route("alerts")
public class AlertsView extends VerticalLayout {

        public AlertsView(NotificationService notificationService) {
                // Low stock grid
                Grid<Medicine> lowStockGrid = createAlertGrid(
                                "⚠️ Low Stock Medicines",
                                notificationService.getLowStockMedicines(),
                                "Stock");

                // Expiring soon grid
                Grid<Medicine> expiringGrid = createAlertGrid(
                                "⚠️ Expiring Soon",
                                notificationService.getExpiringMedicines(),
                                "Expiry Date");

                // Expired medicines grid
                Grid<Medicine> expiredGrid = createAlertGrid(
                                "❌ Expired Medicines",
                                notificationService.getExpiredMedicines(),
                                "Expiry Date");

                add(new H2("Pharmacy Alerts Dashboard"),
                                lowStockGrid, expiringGrid, expiredGrid);
        }

        private Grid<Medicine> createAlertGrid(String title,
                        List<Medicine> items,
                        String valueColumnHeader) {
                Grid<Medicine> grid = new Grid<>();
                grid.addColumn(Medicine::getName).setHeader("Medicine");
                // grid.addColumn(Medicine::getManufacturer).setHeader("Manufacturer");

                if ("Stock".equals(valueColumnHeader)) {
                        grid.addColumn(Medicine::getQuantity)
                                        .setHeader(valueColumnHeader)
                                        .setFooter("Total: " + items.size() + " low stock items");
                } else {
                        grid.addColumn(Medicine::getExpiryDate)
                                        .setHeader(valueColumnHeader)
                                        .setFooter("Total: " + items.size() + " expiring items");
                }

                grid.setItems(items);
                grid.setWidthFull();
                grid.setHeight("300px");

                return grid;
        }
}