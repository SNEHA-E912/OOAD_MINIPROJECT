package com.pharmacy.service;

import com.pharmacy.model.Medicine;
import com.pharmacy.repository.MedicineSearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class MedicineSearchService {

    private final MedicineSearchRepository repository;

    @Autowired
    public MedicineSearchService(MedicineSearchRepository repository) {
        this.repository = repository;
    }

    public List<Medicine> searchMedicines(String query) {
        if (query == null || query.isEmpty()) {
            return repository.findAll();
        }
        return repository.searchByName(query);
    }

    public Medicine getMedicineDetails(Long id) {
        return repository.findById(id).orElse(null);
    }

    public List<Medicine> getAlternatives(Long medicineId) {
        Medicine medicine = repository.findById(medicineId).orElse(null);
        if (medicine == null) {
            return List.of();
        }
        
        String keyword = extractPrimaryKeyword(
            Optional.ofNullable(medicine.getComposition()).orElse("") + " " +
            Optional.ofNullable(medicine.getTherapeuticEffects()).orElse("")
        );

        return repository.findBestAlternatives(
            keyword,
            medicine.getCategory(),
            medicineId
        );
    }

    private String extractPrimaryKeyword(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        String[] words = text.replaceAll("[^a-zA-Z0-9 ]", "").toLowerCase().split("\\s+");
        Set<String> commonWords = new HashSet<>(Arrays.asList(
            "and", "the", "of", "in", "to", "with", "for", "as", "is", "at"
        ));
        
        return Arrays.stream(words)
            .filter(word -> word.length() > 3)
            .filter(word -> !commonWords.contains(word))
            .max(Comparator.comparingInt(String::length))
            .orElse("");
    }

    public List<String> getAllCategories() {
        return repository.findAllCategories();
    }

    public List<Medicine> getMedicinesByCategory(String category) {
        if (category == null || category.isEmpty()) {
            return repository.findAll();
        }
        return repository.findByCategory(category);
    }

    public List<Medicine> getAllInStockMedicines() {
        return repository.findAllInStock();
    }
}