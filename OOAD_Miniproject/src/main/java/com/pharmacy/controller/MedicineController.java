package com.pharmacy.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pharmacy.model.Medicine;
import com.pharmacy.service.MedicineService;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public List<Medicine> getAllMedicines() {
        return medicineService.getAllMedicines();
    }

    @GetMapping("/{id}")
    public Optional<Medicine> getMedicineById(@PathVariable Long id) {
        return medicineService.getMedicineById(id);
    }

    @PostMapping
    public Medicine addMedicine(@RequestBody Medicine medicine) {
        return medicineService.addMedicine(medicine);
    }

    @DeleteMapping("/{id}")
    public void deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
    }

    @GetMapping("/low-stock/{threshold}")
    public List<Medicine> getLowStockMedicines(@PathVariable int threshold) {
        return medicineService.getLowStockMedicines(threshold);
    }

    @GetMapping("/expiring")
    public List<Medicine> getExpiringMedicines() {
        return medicineService.getExpiringMedicines();
    }

    @GetMapping("/categories")
    public List<String> getAllCategories() {
        return medicineService.getAllCategories();
    }

    @GetMapping("/by-category/{category}")
    public List<Medicine> getByCategory(@PathVariable String category) {
        return medicineService.getMedicinesByCategory(category);
    }

    // Controller
    // MedicineController.java
    @PostMapping("/sell")
    public ResponseEntity<String> sellMedicine(@RequestParam Long medicineId,
            @RequestParam int quantity) {
        medicineService.sellMedicine(medicineId, quantity);
        return ResponseEntity.ok("Medicine sold successfully");
    }

}
