package com.pharmacy.view;

import com.pharmacy.model.Medicine;
import com.pharmacy.service.MedicineSearchService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Objects;

@Route("medicine-search")
@PageTitle("Medicine Search | Pharmacy")
public class MedicineSearchView extends VerticalLayout {

    private final MedicineSearchService service;
    private final Grid<Medicine> grid = new Grid<>(Medicine.class);
    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final Button showOnlyInStock = new Button("Show Only In Stock");

    public MedicineSearchView(MedicineSearchService service) {
        this.service = Objects.requireNonNull(service, "MedicineSearchService cannot be null");
        setSizeFull();
        configureGrid();
        configureSearch();
        
        add(new H2("Medicine Search"), createToolbar(), grid);
        updateList();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.removeAllColumns();
        
        grid.addColumn(Medicine::getName).setHeader("Name").setSortable(true);
        grid.addColumn(Medicine::getCategory).setHeader("Category").setSortable(true);
        grid.addColumn(Medicine::getPrice).setHeader("Price").setSortable(true);
        
        grid.addComponentColumn(medicine -> {
            boolean available = medicine.getQuantity() > 0;
            Span status = new Span(available ? "In Stock" : "Out of Stock");
            status.getElement().getThemeList().add(available ? "badge success" : "badge error");
            return status;
        }).setHeader("Availability").setSortable(true);
        
        grid.addComponentColumn(medicine -> {
            Button detailsButton = new Button("View Details", e -> {
                if (medicine != null && medicine.getId() != null) {
                    UI.getCurrent().navigate(MedicineDetailView.class, medicine.getId());
                }
            });
            detailsButton.setEnabled(medicine != null && medicine.getId() != null);
            return detailsButton;
        }).setHeader("Actions");
        
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
    }
    private void configureSearch() {
        searchField.setPlaceholder("Search by medicine name...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());
        
        categoryFilter.setPlaceholder("Filter by category");
        categoryFilter.setItems(service.getAllCategories());
        categoryFilter.addValueChangeListener(e -> updateList());
        
        showOnlyInStock.addClickListener(e -> {
            if (showOnlyInStock.getText().equals("Show Only In Stock")) {
                grid.setItems(service.getAllInStockMedicines());
                showOnlyInStock.setText("Show All");
            } else {
                updateList();
                showOnlyInStock.setText("Show Only In Stock");
            }
        });
    }

    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout(searchField, categoryFilter, showOnlyInStock);
        toolbar.setWidthFull();
        toolbar.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        return toolbar;
    }

    private void updateList() {
        String searchTerm = searchField.getValue();
        String category = categoryFilter.getValue();
        
        if (category != null && !category.isEmpty()) {
            grid.setItems(service.getMedicinesByCategory(category));
        } else if (searchTerm != null && !searchTerm.isEmpty()) {
            grid.setItems(service.searchMedicines(searchTerm));
        } else {
            grid.setItems(service.searchMedicines(""));
        }
    }
}