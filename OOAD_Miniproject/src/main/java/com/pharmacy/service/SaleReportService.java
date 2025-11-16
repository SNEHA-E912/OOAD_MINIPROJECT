package com.pharmacy.service;

import com.pharmacy.model.SaleItem;
import com.pharmacy.model.Medicine;
import com.pharmacy.repository.SaleItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SaleReportService {

    @Autowired
    private SaleItemRepository saleItemRepository;

    // Best-selling
    public List<Medicine> getBestSellingMedicines() {
        return saleItemRepository.findBestSellingMedicines();
    }

    // Least-selling
    public List<Medicine> getLeastSellingMedicines() {
        return saleItemRepository.findLeastSellingMedicines();
    }

    // Weekly report
    public List<SaleItem> getWeeklySales() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneWeekAgo = now.minusDays(7);
        return saleItemRepository.findSalesBetween(oneWeekAgo, now);
    }

    // Monthly report
    public List<SaleItem> getMonthlySales() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0);
        return saleItemRepository.findSalesBetween(startOfMonth, now);
    }

    public List<SaleItem> getDailySales() {
        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        return saleItemRepository.findAll().stream()
                .filter(item -> {
                    LocalDateTime saleDate = item.getSale().getSaleDate();
                    return saleDate != null &&
                            !saleDate.isBefore(startOfDay) &&
                            !saleDate.isAfter(endOfDay);
                })
                .collect(Collectors.toList());
    }

}
