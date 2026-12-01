package com.example.apartment.service;

import com.example.apartment.dto.ResidentRequest;
import com.example.apartment.dto.ResidentResponse;
import com.example.apartment.exception.ReferencedEntityException;
import com.example.apartment.exception.ResourceNotFoundException;
import com.example.apartment.model.Apartment;
import com.example.apartment.model.Resident;
import com.example.apartment.repository.MaintenanceRequestRepository;
import com.example.apartment.repository.ResidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ResidentService {

    private final ResidentRepository residentRepository;
    private final ApartmentService apartmentService;
    private final MaintenanceRequestRepository maintenanceRequestRepository;

    public ResidentService(ResidentRepository residentRepository,
                           ApartmentService apartmentService,
                           MaintenanceRequestRepository maintenanceRequestRepository) {
        this.residentRepository = residentRepository;
        this.apartmentService = apartmentService;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
    }

    @Transactional(readOnly = true)
    public List<ResidentResponse> getAllResidents(Long apartmentId) {
        List<Resident> residents = (apartmentId != null)
                ? residentRepository.findByApartmentId(apartmentId)
                : residentRepository.findAll();
        return residents.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ResidentResponse getResidentById(Long id) {
        Resident resident = findEntityById(id);
        return toResponse(resident);
    }

    public ResidentResponse createResident(ResidentRequest request) {
        Apartment apt = apartmentService.findEntityById(request.getApartmentId());
        Resident resident = new Resident(request.getName(), request.getEmail(), request.getPhone(), apt);
        Resident saved = residentRepository.save(resident);
        return toResponse(saved);
    }

    public ResidentResponse updateResident(Long id, ResidentRequest request) {
        Resident resident = findEntityById(id);
        Apartment apt = apartmentService.findEntityById(request.getApartmentId());
        resident.setName(request.getName());
        resident.setEmail(request.getEmail());
        resident.setPhone(request.getPhone());
        resident.setApartment(apt);
        Resident updated = residentRepository.save(resident);
        return toResponse(updated);
    }

    public void deleteResident(Long id) {
        Resident resident = findEntityById(id);
        if (maintenanceRequestRepository.existsByResidentId(id)) {
            throw new ReferencedEntityException("Cannot delete resident: maintenance requests exist for this resident");
        }
        residentRepository.delete(resident);
    }

    public Resident findEntityById(Long id) {
        return residentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found with id: " + id));
    }

    private ResidentResponse toResponse(Resident resident) {
        return new ResidentResponse(
                resident.getId(),
                resident.getName(),
                resident.getEmail(),
                resident.getPhone(),
                resident.getApartment().getId(),
                resident.getApartment().getFlatNumber()
        );
    }
}
