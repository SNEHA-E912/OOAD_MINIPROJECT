// package com.pharmacy.view;

// import com.pharmacy.model.Medicine;
// import com.vaadin.flow.component.ComponentEvent;
// import com.vaadin.flow.component.ComponentEventListener;
// import com.vaadin.flow.component.Key;
// import com.vaadin.flow.component.button.Button;
// import com.vaadin.flow.component.datepicker.DatePicker;
// import com.vaadin.flow.component.formlayout.FormLayout;
// import com.vaadin.flow.component.notification.Notification;
// import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
// import com.vaadin.flow.component.textfield.NumberField;
// import com.vaadin.flow.component.textfield.TextField;
// import com.vaadin.flow.shared.Registration;

// public class MedicineForm extends FormLayout {

//     private TextField name = new TextField("Name");
//     private TextField manufacturer = new TextField("Manufacturer");
//     private NumberField quantity = new NumberField("Quantity");
//     private NumberField price = new NumberField("Price");
//     private DatePicker expiryDate = new DatePicker("Expiry Date");

//     private Button save = new Button("Save");
//     private Button cancel = new Button("Cancel");

//     private Medicine medicine;

//     public MedicineForm(Medicine medicine) {
//         this.medicine = medicine;

//         name.setValue(medicine.getName() != null ? medicine.getName() : "");
//         //manufacturer.setValue(medicine.getManufacturer() != null ? medicine.getManufacturer() : "");
//         quantity.setValue((double) medicine.getQuantity());
//         price.setValue(medicine.getPrice());
//         expiryDate.setValue(
//                 medicine.getExpiryDate() != null ? new java.sql.Date(medicine.getExpiryDate().getTime()).toLocalDate()
//                         : null);

//         save.addClickListener(e -> validateAndSave());
//         save.addClickShortcut(Key.ENTER);

//         cancel.addClickListener(e -> fireEvent(new CancelEvent(this)));

//         HorizontalLayout buttons = new HorizontalLayout(save, cancel);

//         add(name, manufacturer, quantity, price, expiryDate, buttons);
//     }

//     private void validateAndSave() {
//         try {
//             medicine.setName(name.getValue());
//             medicine.setManufacturer(manufacturer.getValue());
//             medicine.setQuantity(quantity.getValue().intValue());
//             medicine.setPrice(price.getValue());
//             medicine.setExpiryDate(java.sql.Date.valueOf(expiryDate.getValue()));
//             fireEvent(new SaveEvent(this, medicine));
//         } catch (Exception e) {
//             Notification.show("Error: " + e.getMessage());
//         }
//     }

//     // ✅ Events
//     public static class SaveEvent extends ComponentEvent<MedicineForm> {
//         private final Medicine medicine;

//         public SaveEvent(MedicineForm source, Medicine medicine) {
//             super(source, false);
//             this.medicine = medicine;
//         }

//         public Medicine getMedicine() {
//             return medicine;
//         }
//     }

//     public static class CancelEvent extends ComponentEvent<MedicineForm> {
//         public CancelEvent(MedicineForm source) {
//             super(source, false);
//         }
//     }

//     // ✅ Listener Registration Methods
//     public Registration addSaveListener(ComponentEventListener<SaveEvent> listener) {
//         return addListener(SaveEvent.class, listener);
//     }

//     public Registration addCancelListener(ComponentEventListener<CancelEvent> listener) {
//         return addListener(CancelEvent.class, listener);
//     }
// }

package com.pharmacy.view;

import com.pharmacy.model.Medicine;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.shared.Registration;

public class MedicineForm extends FormLayout {

    private TextField name = new TextField("Name");
    private TextField category = new TextField("Category");
    private TextArea description = new TextArea("Description");
    private TextArea composition = new TextArea("Composition");
    private TextField dosage = new TextField("Dosage");
    private TextArea usageInstructions = new TextArea("Usage Instructions");
    private TextArea sideEffects = new TextArea("Side Effects");

    private NumberField quantity = new NumberField("Quantity");
    private NumberField price = new NumberField("Price");
    private DatePicker expiryDate = new DatePicker("Expiry Date");

    private Button save = new Button("Save");
    private Button cancel = new Button("Cancel");

    private Medicine medicine;

    public MedicineForm(Medicine medicine) {
        this.medicine = medicine;

        // Set existing values if editing
        name.setValue(medicine.getName() != null ? medicine.getName() : "");
        category.setValue(medicine.getCategory() != null ? medicine.getCategory() : "");
        description.setValue(medicine.getDescription() != null ? medicine.getDescription() : "");
        composition.setValue(medicine.getComposition() != null ? medicine.getComposition() : "");
        dosage.setValue(medicine.getDosage() != null ? medicine.getDosage() : "");
        usageInstructions.setValue(medicine.getUsageInstructions() != null ? medicine.getUsageInstructions() : "");
        sideEffects.setValue(medicine.getSideEffects() != null ? medicine.getSideEffects() : "");

        quantity.setValue((double) medicine.getQuantity());
        price.setValue(medicine.getPrice());
        expiryDate.setValue(
                medicine.getExpiryDate() != null ? new java.sql.Date(medicine.getExpiryDate().getTime()).toLocalDate()
                        : null);

        save.addClickListener(e -> validateAndSave());
        save.addClickShortcut(Key.ENTER);

        cancel.addClickListener(e -> fireEvent(new CancelEvent(this)));

        HorizontalLayout buttons = new HorizontalLayout(save, cancel);

        // Add all fields to the form
        add(
                name, category, description, composition, dosage,
                usageInstructions, sideEffects,
                quantity, price, expiryDate,
                buttons);

        // Optional: set text area height
        description.setHeight("100px");
        composition.setHeight("100px");
        usageInstructions.setHeight("100px");
        sideEffects.setHeight("100px");
    }

    private void validateAndSave() {
        try {
            if (name.isEmpty() || quantity.getValue() == null || price.getValue() == null
                    || expiryDate.getValue() == null) {
                Notification.show("Name, Quantity, Price, and Expiry Date are required", 3000,
                        Notification.Position.MIDDLE);
                return;
            }

            medicine.setName(name.getValue());
            medicine.setCategory(category.getValue());
            medicine.setDescription(description.getValue());
            medicine.setComposition(composition.getValue());
            medicine.setDosage(dosage.getValue());
            medicine.setUsageInstructions(usageInstructions.getValue());
            medicine.setSideEffects(sideEffects.getValue());
            medicine.setQuantity(quantity.getValue().intValue());
            medicine.setPrice(price.getValue());
            medicine.setExpiryDate(java.sql.Date.valueOf(expiryDate.getValue()));

            fireEvent(new SaveEvent(this, medicine));
        } catch (Exception e) {
            Notification.show("Error: " + e.getMessage());
        }
    }

    // ✅ Events
    public static class SaveEvent extends ComponentEvent<MedicineForm> {
        private final Medicine medicine;

        public SaveEvent(MedicineForm source, Medicine medicine) {
            super(source, false);
            this.medicine = medicine;
        }

        public Medicine getMedicine() {
            return medicine;
        }
    }

    public static class CancelEvent extends ComponentEvent<MedicineForm> {
        public CancelEvent(MedicineForm source) {
            super(source, false);
        }
    }

    // ✅ Listener Registration Methods
    public Registration addSaveListener(ComponentEventListener<SaveEvent> listener) {
        return addListener(SaveEvent.class, listener);
    }

    public Registration addCancelListener(ComponentEventListener<CancelEvent> listener) {
        return addListener(CancelEvent.class, listener);
    }
}
