package com.example.apartment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BillResponse {

    private Long id;
    private Long apartmentId;
    private String flatNumber;
    private String billingMonth;
    private BigDecimal amount;
    private LocalDate dueDate;
    private boolean paid;
    private LocalDate paidDate;

    public BillResponse() {
    }

    public BillResponse(Long id, Long apartmentId, String flatNumber, String billingMonth,
                        BigDecimal amount, LocalDate dueDate, boolean paid, LocalDate paidDate) {
        this.id = id;
        this.apartmentId = apartmentId;
        this.flatNumber = flatNumber;
        this.billingMonth = billingMonth;
        this.amount = amount;
        this.dueDate = dueDate;
        this.paid = paid;
        this.paidDate = paidDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getApartmentId() {
        return apartmentId;
    }

    public void setApartmentId(Long apartmentId) {
        this.apartmentId = apartmentId;
    }

    public String getFlatNumber() {
        return flatNumber;
    }

    public void setFlatNumber(String flatNumber) {
        this.flatNumber = flatNumber;
    }

    public String getBillingMonth() {
        return billingMonth;
    }

    public void setBillingMonth(String billingMonth) {
        this.billingMonth = billingMonth;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public void setPaidDate(LocalDate paidDate) {
        this.paidDate = paidDate;
    }
}
