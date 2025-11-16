package com.pharmacy.service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pharmacy.model.Medicine;
import com.pharmacy.model.Sale;
import com.pharmacy.model.SaleItem;
import com.pharmacy.repository.MedicineRepository;
import com.pharmacy.repository.SaleItemRepository;
import com.pharmacy.repository.SaleRepository;

@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;
    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private SaleItemRepository saleItemRepository;

    public void sellMedicine(Long medicineId, int quantity) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        if (medicine.getQuantity() < quantity) {
            throw new RuntimeException("Not enough quantity in stock.");
        }

        // 1. Reduce quantity
        medicine.setQuantity(medicine.getQuantity() - quantity);
        medicineRepository.save(medicine);

        // 2. Create Sale
        Sale sale = new Sale();
        sale.setSaleDate(LocalDateTime.now());
        sale.setTotal(medicine.getPrice() * quantity);
        sale = saleRepository.save(sale); // Save to generate ID

        // 3. Create SaleItem
        SaleItem item = new SaleItem();
        item.setSale(sale);
        item.setMedicine(medicine);
        item.setQuantity(quantity);
        item.setUnitPrice(medicine.getPrice());

        saleItemRepository.save(item);
    }

    public void saveMedicine(Medicine medicine) {
        medicineRepository.save(medicine);
        System.out.println("Saved: " + medicine);
    }

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Optional<Medicine> getMedicineById(Long id) {
        return medicineRepository.findById(id);
    }

    public Medicine addMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }

    public List<Medicine> getLowStockMedicines(int threshold) {
        return medicineRepository.findByQuantityLessThan(threshold);
    }

    public List<Medicine> getExpiringMedicines() {
        return medicineRepository.findByExpiryDateBefore(new Date());
    }

    public List<String> getAllCategories() {
        return medicineRepository.findDistinctCategories();
    }

    public List<Medicine> getMedicinesByCategory(String category) {
        return medicineRepository.findByCategory(category);
    }

    public List<Medicine> searchMedicinesByName(String name) {
        return medicineRepository.findByNameContainingIgnoreCase(name);
    }

}