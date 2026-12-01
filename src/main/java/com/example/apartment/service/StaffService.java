package com.example.apartment.service;

import com.example.apartment.dto.StaffRequest;
import com.example.apartment.dto.StaffResponse;
import com.example.apartment.exception.ReferencedEntityException;
import com.example.apartment.exception.ResourceNotFoundException;
import com.example.apartment.model.Category;
import com.example.apartment.model.Staff;
import com.example.apartment.repository.MaintenanceRequestRepository;
import com.example.apartment.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StaffService {

    private final StaffRepository staffRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;

    public StaffService(StaffRepository staffRepository,
                        MaintenanceRequestRepository maintenanceRequestRepository) {
        this.staffRepository = staffRepository;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getAllStaff(Boolean available, Category skill) {
        List<Staff> list;
        if (available != null && skill != null) {
            list = staffRepository.findByAvailableAndSkill(available, skill);
        } else if (available != null) {
            list = staffRepository.findByAvailable(available);
        } else if (skill != null) {
            list = staffRepository.findBySkill(skill);
        } else {
            list = staffRepository.findAll();
        }
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(Long id) {
        Staff staff = findEntityById(id);
        return toResponse(staff);
    }

    public StaffResponse createStaff(StaffRequest request) {
        boolean isAvailable = request.getAvailable() == null || request.getAvailable();
        Staff staff = new Staff(request.getName(), request.getPhone(), request.getSkill(), isAvailable);
        Staff saved = staffRepository.save(staff);
        return toResponse(saved);
    }

    public StaffResponse updateStaff(Long id, StaffRequest request) {
        Staff staff = findEntityById(id);
        staff.setName(request.getName());
        staff.setPhone(request.getPhone());
        staff.setSkill(request.getSkill());
        if (request.getAvailable() != null) {
            staff.setAvailable(request.getAvailable());
        }
        Staff updated = staffRepository.save(staff);
        return toResponse(updated);
    }

    public void deleteStaff(Long id) {
        Staff staff = findEntityById(id);
        if (maintenanceRequestRepository.existsByStaffId(id)) {
            throw new ReferencedEntityException("Cannot delete staff: staff member is assigned to maintenance requests");
        }
        staffRepository.delete(staff);
    }

    public Staff findEntityById(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + id));
    }

    private StaffResponse toResponse(Staff staff) {
        return new StaffResponse(
                staff.getId(),
                staff.getName(),
                staff.getPhone(),
                staff.getSkill(),
                staff.isAvailable()
        );
    }
}
