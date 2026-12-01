package com.example.apartment.dto;

import java.math.BigDecimal;
import java.util.Map;

public class SummaryReportResponse {

    private long totalRequests;
    private Map<String, Long> requestsByStatus;
    private Map<String, Long> requestsByCategory;
    private Double averageRating;
    private long staffAvailable;
    private long staffBusy;
    private long totalBills;
    private long paidBills;
    private long unpaidBills;
    private long overdueBills;
    private BigDecimal outstandingAmount;

    public SummaryReportResponse() {
    }

    public SummaryReportResponse(long totalRequests, Map<String, Long> requestsByStatus,
                                 Map<String, Long> requestsByCategory, Double averageRating,
                                 long staffAvailable, long staffBusy, long totalBills,
                                 long paidBills, long unpaidBills, long overdueBills,
                                 BigDecimal outstandingAmount) {
        this.totalRequests = totalRequests;
        this.requestsByStatus = requestsByStatus;
        this.requestsByCategory = requestsByCategory;
        this.averageRating = averageRating;
        this.staffAvailable = staffAvailable;
        this.staffBusy = staffBusy;
        this.totalBills = totalBills;
        this.paidBills = paidBills;
        this.unpaidBills = unpaidBills;
        this.overdueBills = overdueBills;
        this.outstandingAmount = outstandingAmount;
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(long totalRequests) {
        this.totalRequests = totalRequests;
    }

    public Map<String, Long> getRequestsByStatus() {
        return requestsByStatus;
    }

    public void setRequestsByStatus(Map<String, Long> requestsByStatus) {
        this.requestsByStatus = requestsByStatus;
    }

    public Map<String, Long> getRequestsByCategory() {
        return requestsByCategory;
    }

    public void setRequestsByCategory(Map<String, Long> requestsByCategory) {
        this.requestsByCategory = requestsByCategory;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public long getStaffAvailable() {
        return staffAvailable;
    }

    public void setStaffAvailable(long staffAvailable) {
        this.staffAvailable = staffAvailable;
    }

    public long getStaffBusy() {
        return staffBusy;
    }

    public void setStaffBusy(long staffBusy) {
        this.staffBusy = staffBusy;
    }

    public long getTotalBills() {
        return totalBills;
    }

    public void setTotalBills(long totalBills) {
        this.totalBills = totalBills;
    }

    public long getPaidBills() {
        return paidBills;
    }

    public void setPaidBills(long paidBills) {
        this.paidBills = paidBills;
    }

    public long getUnpaidBills() {
        return unpaidBills;
    }

    public void setUnpaidBills(long unpaidBills) {
        this.unpaidBills = unpaidBills;
    }

    public long getOverdueBills() {
        return overdueBills;
    }

    public void setOverdueBills(long overdueBills) {
        this.overdueBills = overdueBills;
    }

    public BigDecimal getOutstandingAmount() {
        return outstandingAmount;
    }

    public void setOutstandingAmount(BigDecimal outstandingAmount) {
        this.outstandingAmount = outstandingAmount;
    }
}
