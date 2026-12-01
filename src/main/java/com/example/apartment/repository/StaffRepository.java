package com.example.apartment.repository;

import com.example.apartment.model.Category;
import com.example.apartment.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {
    List<Staff> findByAvailable(boolean available);
    List<Staff> findBySkill(Category skill);
    List<Staff> findByAvailableAndSkill(boolean available, Category skill);
    long countByAvailable(boolean available);
}
