package com.pharmacy.controller;

import com.pharmacy.model.Medicine;
import com.pharmacy.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/low-stock")
    public List<Medicine> getLowStockMedicines() {
        return notificationService.getLowStockMedicines(); // Changed from checkLowStock()
    }

    @GetMapping("/expiring")
    public List<Medicine> getExpiringMedicines() {
        return notificationService.getExpiringMedicines(); // Changed from checkExpiringMedicines()
    }

    @GetMapping("/expired")
    public List<Medicine> getExpiredMedicines() {
        return notificationService.getExpiredMedicines(); // New endpoint
    }
}