package com.example.apartment.repository;

import com.example.apartment.model.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    boolean existsByFlatNumber(String flatNumber);
    Optional<Apartment> findByFlatNumber(String flatNumber);
}
