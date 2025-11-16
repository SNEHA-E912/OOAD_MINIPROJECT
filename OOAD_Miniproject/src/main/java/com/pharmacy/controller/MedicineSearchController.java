package com.pharmacy.controller;

import com.pharmacy.model.Medicine;
import com.pharmacy.service.MedicineSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicine-search")
public class MedicineSearchController {

    private final MedicineSearchService service;

    @Autowired
    public MedicineSearchController(MedicineSearchService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public List<Medicine> search(@RequestParam String query) {
        return service.searchMedicines(query);
    }

    @GetMapping("/details/{id}")
    public Medicine getDetails(@PathVariable Long id) {
        return service.getMedicineDetails(id);
    }

    @GetMapping("/alternatives/{id}")
    public List<Medicine> getAlternatives(@PathVariable Long id) {
        return service.getAlternatives(id);
    }

    @GetMapping("/categories")
    public List<String> getAllCategories() {
        return service.getAllCategories();
    }

    @GetMapping("/by-category/{category}")
    public List<Medicine> getByCategory(@PathVariable String category) {
        return service.getMedicinesByCategory(category);
    }

    @GetMapping("/availability/{id}")
    public boolean checkAvailability(@PathVariable Long id) {
        Medicine medicine = service.getMedicineDetails(id);
        return medicine != null && medicine.getQuantity() > 0;
    }
}