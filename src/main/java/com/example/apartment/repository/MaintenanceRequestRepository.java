package com.example.apartment.repository;

import com.example.apartment.model.Category;
import com.example.apartment.model.MaintenanceRequest;
import com.example.apartment.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

    boolean existsByResidentId(Long residentId);

    boolean existsByStaffId(Long staffId);

    long countByStatus(Status status);

    long countByCategory(Category category);

    @Query("SELECT AVG(r.rating) FROM MaintenanceRequest r WHERE r.rating IS NOT NULL")
    Double findAverageRating();

    @Query("SELECT r FROM MaintenanceRequest r " +
           "WHERE (:status IS NULL OR r.status = :status) " +
           "AND (:category IS NULL OR r.category = :category) " +
           "AND (:residentId IS NULL OR r.resident.id = :residentId)")
    List<MaintenanceRequest> filterRequests(@Param("status") Status status,
                                            @Param("category") Category category,
                                            @Param("residentId") Long residentId);
}
