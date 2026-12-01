package com.example.apartment.service;

import com.example.apartment.dto.ApartmentRequest;
import com.example.apartment.dto.ApartmentResponse;
import com.example.apartment.exception.InvalidOperationException;
import com.example.apartment.exception.ReferencedEntityException;
import com.example.apartment.exception.ResourceNotFoundException;
import com.example.apartment.model.Apartment;
import com.example.apartment.repository.ApartmentRepository;
import com.example.apartment.repository.BillRepository;
import com.example.apartment.repository.ResidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;
    private final ResidentRepository residentRepository;
    private final BillRepository billRepository;

    public ApartmentService(ApartmentRepository apartmentRepository,
                            ResidentRepository residentRepository,
                            BillRepository billRepository) {
        this.apartmentRepository = apartmentRepository;
        this.residentRepository = residentRepository;
        this.billRepository = billRepository;
    }

    @Transactional(readOnly = true)
    public List<ApartmentResponse> getAllApartments() {
        return apartmentRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ApartmentResponse getApartmentById(Long id) {
        Apartment apt = findEntityById(id);
        return toResponse(apt);
    }

    public ApartmentResponse createApartment(ApartmentRequest request) {
        if (apartmentRepository.existsByFlatNumber(request.getFlatNumber())) {
            throw new InvalidOperationException("Apartment with flat number '" + request.getFlatNumber() + "' already exists");
        }
        Apartment apt = new Apartment(request.getFlatNumber(), request.getBlock(), request.getFloor());
        Apartment saved = apartmentRepository.save(apt);
        return toResponse(saved);
    }

    public ApartmentResponse updateApartment(Long id, ApartmentRequest request) {
        Apartment apt = findEntityById(id);
        if (!apt.getFlatNumber().equals(request.getFlatNumber()) &&
                apartmentRepository.existsByFlatNumber(request.getFlatNumber())) {
            throw new InvalidOperationException("Apartment with flat number '" + request.getFlatNumber() + "' already exists");
        }
        apt.setFlatNumber(request.getFlatNumber());
        apt.setBlock(request.getBlock());
        apt.setFloor(request.getFloor());
        Apartment updated = apartmentRepository.save(apt);
        return toResponse(updated);
    }

    public void deleteApartment(Long id) {
        Apartment apt = findEntityById(id);
        if (residentRepository.existsByApartmentId(id)) {
            throw new ReferencedEntityException("Cannot delete apartment: residents are still registered to this apartment");
        }
        if (billRepository.existsByApartmentId(id)) {
            throw new ReferencedEntityException("Cannot delete apartment: billing records exist for this apartment");
        }
        apartmentRepository.delete(apt);
    }

    public Apartment findEntityById(Long id) {
        return apartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found with id: " + id));
    }

    private ApartmentResponse toResponse(Apartment apt) {
        return new ApartmentResponse(apt.getId(), apt.getFlatNumber(), apt.getBlock(), apt.getFloor());
    }
}
