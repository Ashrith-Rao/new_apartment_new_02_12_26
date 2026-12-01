package com.example.apartment.service;

import com.example.apartment.dto.SummaryReportResponse;
import com.example.apartment.model.Category;
import com.example.apartment.model.Status;
import com.example.apartment.repository.BillRepository;
import com.example.apartment.repository.MaintenanceRequestRepository;
import com.example.apartment.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final MaintenanceRequestRepository requestRepository;
    private final StaffRepository staffRepository;
    private final BillRepository billRepository;

    public ReportService(MaintenanceRequestRepository requestRepository,
                         StaffRepository staffRepository,
                         BillRepository billRepository) {
        this.requestRepository = requestRepository;
        this.staffRepository = staffRepository;
        this.billRepository = billRepository;
    }

    public SummaryReportResponse getSummary() {
        long totalRequests = requestRepository.count();

        // Guaranteed to include all 5 statuses
        Map<String, Long> requestsByStatus = new LinkedHashMap<>();
        for (Status s : Status.values()) {
            requestsByStatus.put(s.name(), requestRepository.countByStatus(s));
        }

        // Guaranteed to include all categories
        Map<String, Long> requestsByCategory = new LinkedHashMap<>();
        for (Category c : Category.values()) {
            requestsByCategory.put(c.name(), requestRepository.countByCategory(c));
        }

        Double avgRating = requestRepository.findAverageRating();
        if (avgRating != null) {
            avgRating = BigDecimal.valueOf(avgRating)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        } else {
            avgRating = 0.0;
        }

        long staffAvailable = staffRepository.countByAvailable(true);
        long staffBusy = staffRepository.countByAvailable(false);

        long totalBills = billRepository.count();
        long paidBills = billRepository.countByPaid(true);
        long unpaidBills = billRepository.countByPaid(false);
        long overdueBills = billRepository.countByPaidFalseAndDueDateBefore(LocalDate.now());
        BigDecimal outstandingAmount = billRepository.sumOutstandingAmount();

        return new SummaryReportResponse(
                totalRequests,
                requestsByStatus,
                requestsByCategory,
                avgRating,
                staffAvailable,
                staffBusy,
                totalBills,
                paidBills,
                unpaidBills,
                overdueBills,
                outstandingAmount
        );
    }
}
