package com.example.apartment.repository;

import com.example.apartment.model.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

    boolean existsByApartmentIdAndBillingMonth(Long apartmentId, String billingMonth);

    boolean existsByApartmentId(Long apartmentId);

    List<Bill> findByApartmentId(Long apartmentId);

    List<Bill> findByPaidFalseAndDueDateBefore(LocalDate date);

    long countByPaid(boolean paid);

    long countByPaidFalseAndDueDateBefore(LocalDate date);

    @Query("SELECT COALESCE(SUM(b.amount), 0) FROM Bill b WHERE b.paid = false")
    BigDecimal sumOutstandingAmount();
}
