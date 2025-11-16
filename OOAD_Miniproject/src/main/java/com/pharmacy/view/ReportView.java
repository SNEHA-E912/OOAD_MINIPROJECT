package com.pharmacy.view;

import com.pharmacy.model.Medicine;
import com.pharmacy.model.SaleItem;
import com.pharmacy.service.SaleReportService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Route("reports")
public class ReportView extends VerticalLayout {

    private final SaleReportService reportService;

    private final Grid<Medicine> bestSellingGrid = new Grid<>(Medicine.class);
    private final Grid<Medicine> leastSellingGrid = new Grid<>(Medicine.class);
    private final Grid<SaleItem> weeklySalesGrid = new Grid<>(SaleItem.class);
    private final Grid<SaleItem> monthlySalesGrid = new Grid<>(SaleItem.class);
    private final Grid<SaleItem> dailySalesGrid = new Grid<>(SaleItem.class);
    private final Span dailyRevenueSpan = new Span();
    private final Span monthlyRevenueSpan = new Span();

    @Autowired
    public ReportView(SaleReportService reportService) {
        this.reportService = reportService;

        setSpacing(true);
        setPadding(true);

        add(
                new Button("Load Best Selling Medicines", e -> showBestSelling()),
                bestSellingGrid,
                new Button("Load Least Selling Medicines", e -> showLeastSelling()),
                leastSellingGrid,
                new Button("View Weekly Sales", e -> showWeeklySales()),
                weeklySalesGrid,
                new Button("View Monthly Sales", e -> showMonthlySales()),
                monthlySalesGrid,
                monthlyRevenueSpan,
                new Button("View Daily Sales", e -> showDailySales()),
                dailySalesGrid,
                dailyRevenueSpan);

        configureGrids();
    }

    private void configureGrids() {
        bestSellingGrid.setColumns("id", "name", "quantity", "price");
        leastSellingGrid.setColumns("id", "name", "quantity", "price");

        weeklySalesGrid.setColumns("id", "medicine.name", "quantity", "unitPrice");
        monthlySalesGrid.setColumns("id", "medicine.name", "quantity", "unitPrice");
        dailySalesGrid.setColumns("id", "medicine.name", "quantity", "unitPrice");

    }

    private void showBestSelling() {
        List<Medicine> best = reportService.getBestSellingMedicines();
        bestSellingGrid.setItems(best);
    }

    private void showLeastSelling() {
        List<Medicine> least = reportService.getLeastSellingMedicines();
        leastSellingGrid.setItems(least);
    }

    private void showWeeklySales() {
        List<SaleItem> sales = reportService.getWeeklySales();
        weeklySalesGrid.setItems(sales);
    }

    private void showMonthlySales() {
        List<SaleItem> sales = reportService.getMonthlySales();
        monthlySalesGrid.setItems(sales);

        double totalRevenue = sales.stream()
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        monthlyRevenueSpan.setText("Total Revenue This Month: ₹" + String.format("%.2f", totalRevenue));
    }

    private void showDailySales() {
        List<SaleItem> sales = reportService.getDailySales();
        dailySalesGrid.setItems(sales);

        double totalRevenue = sales.stream()
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        dailyRevenueSpan.setText("Total Revenue Today: ₹" + String.format("%.2f", totalRevenue));
    }

}
