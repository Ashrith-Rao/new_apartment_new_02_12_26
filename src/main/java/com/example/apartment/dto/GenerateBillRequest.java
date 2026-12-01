package com.example.apartment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;

public class GenerateBillRequest {

    @NotBlank(message = "billingMonth is required")
    @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "billingMonth must be in yyyy-MM format")
    private String billingMonth;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "dueDate is required")
    private LocalDate dueDate;

    public GenerateBillRequest() {
    }

    public GenerateBillRequest(String billingMonth, BigDecimal amount, LocalDate dueDate) {
        this.billingMonth = billingMonth;
        this.amount = amount;
        this.dueDate = dueDate;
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
}
