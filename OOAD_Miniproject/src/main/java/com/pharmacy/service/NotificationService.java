package com.pharmacy.service;

import com.pharmacy.model.Medicine;
import com.pharmacy.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class NotificationService {

    private final MedicineRepository medicineRepository;
    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final int EXPIRY_WARNING_DAYS = 30;

    @Autowired
    public NotificationService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // For API Endpoints
    // public List<Medicine> getLowStockMedicines() {
    // return medicineRepository.findByQuantityLessThan(LOW_STOCK_THRESHOLD);
    // }

    // public List<Medicine> getExpiringMedicines() {
    // Date warningDate = new Date(System.currentTimeMillis() + (EXPIRY_WARNING_DAYS
    // * 86400000L));
    // return medicineRepository.findByExpiryDateBetween(new Date(), warningDate);
    // }

    // public List<Medicine> getExpiredMedicines() {
    // return medicineRepository.findByExpiryDateBefore(new Date());
    // }

    // // Scheduled Tasks
    // @Scheduled(cron = "0 0 9 * * ?") // Runs daily at 9 AM
    // public void sendDailyAlerts() {
    // List<Medicine> lowStock = getLowStockMedicines();
    // List<Medicine> expiringSoon = getExpiringMedicines();
    // List<Medicine> expired = getExpiredMedicines();

    // // Implement your notification logic (log, email, etc.)
    // logAlerts(lowStock, expiringSoon, expired);
    // }

    // private void logAlerts(List<Medicine> lowStock,
    // List<Medicine> expiringSoon,
    // List<Medicine> expired) {
    // if (!lowStock.isEmpty()) {
    // System.out.println("LOW STOCK ALERT: " + lowStock.size() + " items below
    // threshold");
    // }
    // if (!expiringSoon.isEmpty()) {
    // System.out.println("EXPIRING SOON: " + expiringSoon.size() + " items within
    // 30 days");
    // }
    // if (!expired.isEmpty()) {
    // System.out.println("CRITICAL: " + expired.size() + " expired items");
    // }
    // }

    public List<Medicine> getLowStockMedicines() {
        return medicineRepository.findByQuantityLessThan(LOW_STOCK_THRESHOLD);
    }

    public List<Medicine> getExpiringMedicines() {
        Date today = new Date();
        Date warningDate = new Date(today.getTime() + (EXPIRY_WARNING_DAYS * 86400000L));
        return medicineRepository.findByExpiryDateBetween(today, warningDate);
    }

    public List<Medicine> getExpiredMedicines() {
        return medicineRepository.findByExpiryDateBefore(new Date());
    }

    // Add this new method for immediate UI alerts
    public boolean hasCriticalAlerts() {
        return !getExpiringMedicines().isEmpty() ||
                !getLowStockMedicines().isEmpty() ||
                !getExpiredMedicines().isEmpty();
    }

    @Scheduled(fixedRate = 3600000) // Check every hour
    public void checkAlerts() {
        List<Medicine> expiring = getExpiringMedicines();
        List<Medicine> lowStock = getLowStockMedicines();
        List<Medicine> expired = getExpiredMedicines();
        if (!lowStock.isEmpty()) {
            System.out.println("LOW STOCK ALERT: " + lowStock.size() + " items below threshold");
        }

        if (!expiring.isEmpty()) {
            System.out.println("ALERT: " + expiring.size() + " medicines expiring soon!");
            expiring.forEach(m -> System.out.println("- " + m.getName() + " expires on " + m.getExpiryDate()));
        }

        if (!expired.isEmpty()) {
            System.out.println("CRITICAL: " + expired.size() + " expired medicines!");
        }

    }

}