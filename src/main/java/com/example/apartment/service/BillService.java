package com.example.apartment.service;

import com.example.apartment.dto.BillResponse;
import com.example.apartment.dto.GenerateBillRequest;
import com.example.apartment.exception.InvalidOperationException;
import com.example.apartment.exception.ResourceNotFoundException;
import com.example.apartment.model.Apartment;
import com.example.apartment.model.Bill;
import com.example.apartment.repository.ApartmentRepository;
import com.example.apartment.repository.BillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BillService {

    private final BillRepository billRepository;
    private final ApartmentRepository apartmentRepository;

    public BillService(BillRepository billRepository, ApartmentRepository apartmentRepository) {
        this.billRepository = billRepository;
        this.apartmentRepository = apartmentRepository;
    }

    public List<BillResponse> generateBills(GenerateBillRequest request) {
        List<Apartment> apartments = apartmentRepository.findAll();
        List<Bill> createdBills = new ArrayList<>();

        for (Apartment apt : apartments) {
            // Idempotent generation: skip apartments that already have a bill for this month
            if (!billRepository.existsByApartmentIdAndBillingMonth(apt.getId(), request.getBillingMonth())) {
                Bill bill = new Bill(apt, request.getBillingMonth(), request.getAmount(), request.getDueDate());
                bill.setPaid(false);
                Bill saved = billRepository.save(bill);
                createdBills.add(saved);
            }
        }

        return createdBills.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getAllBills(Long apartmentId) {
        List<Bill> bills = (apartmentId != null)
                ? billRepository.findByApartmentId(apartmentId)
                : billRepository.findAll();
        return bills.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getOverdueBills() {
        List<Bill> overdue = billRepository.findByPaidFalseAndDueDateBefore(LocalDate.now());
        return overdue.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public BillResponse payBill(Long id) {
        Bill bill = findEntityById(id);
        if (bill.isPaid()) {
            throw new InvalidOperationException("Bill with id " + id + " is already paid on " + bill.getPaidDate());
        }
        bill.setPaid(true);
        bill.setPaidDate(LocalDate.now());
        Bill saved = billRepository.save(bill);
        return toResponse(saved);
    }

    public Bill findEntityById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
    }

    private BillResponse toResponse(Bill bill) {
        return new BillResponse(
                bill.getId(),
                bill.getApartment().getId(),
                bill.getApartment().getFlatNumber(),
                bill.getBillingMonth(),
                bill.getAmount(),
                bill.getDueDate(),
                bill.isPaid(),
                bill.getPaidDate()
        );
    }
}
