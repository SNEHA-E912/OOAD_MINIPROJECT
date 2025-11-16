package com.pharmacy.view;

import com.pharmacy.model.Medicine;
import com.pharmacy.repository.MedicineRepository;
import com.pharmacy.service.MedicineService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;

import java.util.List;
import java.util.stream.Collectors;

public class SellForm extends HorizontalLayout {

    private final ComboBox<Medicine> medicineComboBox;
    private final IntegerField quantityField;
    private final Button sellButton;
    private final MedicineService medicineService;

    public SellForm(MedicineService medicineService, MedicineRepository medicineRepository) {
        this.medicineService = medicineService;
        
        // Get medicines with stock > 0
        List<Medicine> availableMedicines = medicineRepository.findByQuantityGreaterThan(0);
        
        medicineComboBox = new ComboBox<>("Select Medicine");
        medicineComboBox.setItems(availableMedicines);
        medicineComboBox.setItemLabelGenerator(Medicine::getName);
        medicineComboBox.setWidthFull();
        
        quantityField = new IntegerField("Quantity");
        quantityField.setValue(1);
        quantityField.setMin(1);
        quantityField.setWidth("150px");
        
        sellButton = new Button("Sell", e -> sellMedicine());
        sellButton.setEnabled(false);
        
        medicineComboBox.addValueChangeListener(e -> {
            Medicine selected = e.getValue();
            if (selected != null) {
                quantityField.setMax(selected.getQuantity());
                sellButton.setEnabled(true);
            } else {
                sellButton.setEnabled(false);
            }
        });
        
        add(medicineComboBox, quantityField, sellButton);
        setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        setWidthFull();
    }
    
    private void sellMedicine() {
        Medicine selected = medicineComboBox.getValue();
        int quantity = quantityField.getValue();
        
        if (selected == null) {
            Notification.show("Please select a medicine");
            return;
        }
        
        if (quantity <= 0 || quantity > selected.getQuantity()) {
            Notification.show("Invalid quantity");
            return;
        }
        
        try {
            medicineService.sellMedicine(selected.getId(), quantity);
            Notification.show("Sale completed successfully", 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            // Reset form
            medicineComboBox.setValue(null);
            quantityField.setValue(1);
            sellButton.setEnabled(false);
        } catch (Exception ex) {
            Notification.show("Error: " + ex.getMessage(), 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
