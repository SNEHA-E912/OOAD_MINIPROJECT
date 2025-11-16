package com.pharmacy.view;

import com.pharmacy.model.Medicine;
import com.pharmacy.service.MedicineSearchService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

@Route("medicine-detail")
@PageTitle("Medicine Details | Pharmacy")
public class MedicineDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final MedicineSearchService service;
    private Medicine medicine;

    public MedicineDetailView(MedicineSearchService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("medicine-detail-view");
    }

    @Override
    public void setParameter(BeforeEvent event, Long parameter) {
        try {
            medicine = service.getMedicineDetails(parameter);
            if (medicine == null) {
                event.rerouteTo(MedicineSearchView.class);
                return;
            }
            renderDetails();
        } catch (Exception e) {
            event.rerouteToError(Exception.class, "Could not load medicine details");
        }
    }

    private void renderDetails() {
        removeAll();
        
        if (medicine == null) {
            add(new Paragraph("Medicine not found"));
            return;
        }

        // Header with name and availability
        H2 title = new H2(medicine.getName());
        Span availabilityBadge = new Span(medicine.getQuantity() > 0 ? "In Stock" : "Out of Stock");
        availabilityBadge.getElement().getThemeList().add(
            medicine.getQuantity() > 0 ? "badge success" : "badge error");
        
        HorizontalLayout titleLayout = new HorizontalLayout(title, availabilityBadge);
        titleLayout.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        
        // Basic information
        VerticalLayout infoLayout = new VerticalLayout();
        infoLayout.add(
            new Paragraph("Category: " + medicine.getCategory()),
            new Paragraph("Stock: " + medicine.getQuantity()),
            new Paragraph(String.format("Price: $%.2f", medicine.getPrice())),
            new Paragraph("Expiry: " + medicine.getExpiryDate())
        );
        infoLayout.setSpacing(false);
        infoLayout.setPadding(false);
        
        // Detailed information sections
        VerticalLayout detailsLayout = new VerticalLayout();
        addSection(detailsLayout, "Description", medicine.getDescription());
        addSection(detailsLayout, "Composition", medicine.getComposition());
        addSection(detailsLayout, "Therapeutic Effects", medicine.getTherapeuticEffects());
        addSection(detailsLayout, "Usage Instructions", medicine.getUsageInstructions());
        addSection(detailsLayout, "Side Effects", medicine.getSideEffects());
        
        // Back button
        Button backButton = new Button("Back to Search", e -> 
            UI.getCurrent().navigate(MedicineSearchView.class));
        backButton.addClassName("back-button");
        
        add(titleLayout, infoLayout, detailsLayout, backButton);
        
        // Show alternatives if out of stock
        if (medicine.getQuantity() <= 0) {
            renderAlternatives();
        }
    }

    private void addSection(VerticalLayout layout, String header, String content) {
        if (content != null && !content.trim().isEmpty()) {
            layout.add(new H3(header), new Paragraph(content));
        }
    }

    private void renderAlternatives() {
        try {
            List<Medicine> alternatives = service.getAlternatives(medicine.getId());
            
            if (alternatives != null && !alternatives.isEmpty()) {
                H3 altHeader = new H3("Suggested Alternatives");
                Paragraph explanation = new Paragraph("These alternatives are suggested based on:");
                
                List<String> criteria = new ArrayList<>();
                if (medicine.getCategory() != null) criteria.add("same category");
                if (medicine.getComposition() != null) criteria.add("similar composition");
                if (medicine.getTherapeuticEffects() != null) criteria.add("similar therapeutic effects");
                
                explanation.setText(String.join(", ", criteria));
                
                HorizontalLayout cardsLayout = new HorizontalLayout();
                cardsLayout.setWidthFull();
                cardsLayout.setSpacing(true);
                
                for (Medicine alt : alternatives) {
                    if (alt != null) {
                        cardsLayout.add(createAlternativeCard(alt));
                    }
                }
                
                add(altHeader, explanation, cardsLayout);
            } else {
                Paragraph noAlts = new Paragraph("No alternative medicines found.");
                noAlts.addClassName("no-alternatives");
                add(noAlts);
            }
        } catch (Exception e) {
            Paragraph error = new Paragraph("Error loading alternatives");
            error.addClassName("error-message");
            add(error);
        }
    }

    private VerticalLayout createAlternativeCard(Medicine alt) {
        VerticalLayout card = new VerticalLayout();
        card.addClassName("alternative-card");
        card.setSpacing(false);
        card.setPadding(true);
        
        // Header
        H4 name = new H4(alt.getName());
        name.addClassName("alt-name");
        
        // Category
        Span category = new Span(alt.getCategory());
        category.addClassName("alt-category");
        
        // Price and stock
        HorizontalLayout priceStock = new HorizontalLayout(
            new Span(String.format("$%.2f", alt.getPrice())),
            new Span(alt.getQuantity() > 0 ? "In Stock" : "Out of Stock")
        );
        priceStock.getChildren().forEach(c -> c.addClassName("alt-info"));
        
        // View button
        Button viewBtn = new Button("View Details", e -> {
            if (alt.getId() != null) {
                UI.getCurrent().navigate(MedicineDetailView.class, alt.getId());
            }
        });
        viewBtn.addClassName("alt-button");
        viewBtn.setWidthFull();
        
        card.add(name, category, priceStock, viewBtn);
        return card;
    }
}