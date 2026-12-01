package com.example.apartment.config;

import com.example.apartment.model.Apartment;
import com.example.apartment.model.Category;
import com.example.apartment.model.Resident;
import com.example.apartment.model.Staff;
import com.example.apartment.repository.ApartmentRepository;
import com.example.apartment.repository.ResidentRepository;
import com.example.apartment.repository.StaffRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ApartmentRepository apartmentRepository;
    private final ResidentRepository residentRepository;
    private final StaffRepository staffRepository;

    public DataSeeder(ApartmentRepository apartmentRepository,
                      ResidentRepository residentRepository,
                      StaffRepository staffRepository) {
        this.apartmentRepository = apartmentRepository;
        this.residentRepository = residentRepository;
        this.staffRepository = staffRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Seed only if tables are empty
        if (apartmentRepository.count() == 0) {
            seedApartmentsAndResidents();
        }
        if (staffRepository.count() == 0) {
            seedStaff();
        }
    }

    private void seedApartmentsAndResidents() {
        Apartment apt1 = apartmentRepository.save(new Apartment("A-101", "A", 1));
        Apartment apt2 = apartmentRepository.save(new Apartment("A-102", "A", 1));
        Apartment apt3 = apartmentRepository.save(new Apartment("B-201", "B", 2));

        residentRepository.save(new Resident("Anita Rao", "anita@mail.com", "9000011111", apt1));
        residentRepository.save(new Resident("Kiran Kumar", "kiran@mail.com", "9000022222", apt2));
        residentRepository.save(new Resident("Meera Shah", "meera@mail.com", "9000033333", apt3));
    }

    private void seedStaff() {
        // Seeded strictly in this order so IDs are predictable (1: PLUMBING, 2: ELECTRICAL, 3: CARPENTRY, 4: CLEANING)
        staffRepository.save(new Staff("Ravi", "9111111111", Category.PLUMBING, true));
        staffRepository.save(new Staff("Suresh", "9222222222", Category.ELECTRICAL, true));
        staffRepository.save(new Staff("Imran", "9333333333", Category.CARPENTRY, true));
        staffRepository.save(new Staff("Lakshmi", "9444444444", Category.CLEANING, true));
    }
}
