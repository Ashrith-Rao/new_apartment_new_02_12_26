package com.example.apartment.service;

import com.example.apartment.dto.*;
import com.example.apartment.exception.InvalidOperationException;
import com.example.apartment.exception.ResourceNotFoundException;
import com.example.apartment.model.*;
import com.example.apartment.repository.MaintenanceRequestRepository;
import com.example.apartment.repository.RequestUpdateRepository;
import com.example.apartment.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MaintenanceRequestService {

    private final MaintenanceRequestRepository requestRepository;
    private final RequestUpdateRepository updateRepository;
    private final ResidentService residentService;
    private final StaffService staffService;
    private final StaffRepository staffRepository;

    public MaintenanceRequestService(MaintenanceRequestRepository requestRepository,
                                     RequestUpdateRepository updateRepository,
                                     ResidentService residentService,
                                     StaffService staffService,
                                     StaffRepository staffRepository) {
        this.requestRepository = requestRepository;
        this.updateRepository = updateRepository;
        this.residentService = residentService;
        this.staffService = staffService;
        this.staffRepository = staffRepository;
    }

    public MaintenanceRequestResponse createRequest(CreateMaintenanceRequest dto) {
        Resident resident = residentService.findEntityById(dto.getResidentId());

        MaintenanceRequest req = new MaintenanceRequest();
        req.setTitle(dto.getTitle());
        req.setDescription(dto.getDescription());
        req.setCategory(dto.getCategory());
        req.setPriority(dto.getPriority());
        req.setStatus(Status.OPEN);
        req.setResident(resident);
        LocalDateTime now = LocalDateTime.now();
        req.setCreatedAt(now);
        req.setUpdatedAt(now);

        MaintenanceRequest saved = requestRepository.save(req);

        // Write initial history row (OPEN)
        RequestUpdate initialUpdate = new RequestUpdate(saved, Status.OPEN, "Request created", now);
        updateRepository.save(initialUpdate);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRequestResponse> getAllRequests(Status status, Category category, Long residentId) {
        List<MaintenanceRequest> list = requestRepository.filterRequests(status, category, residentId);
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MaintenanceRequestResponse getRequestById(Long id) {
        MaintenanceRequest req = findEntityById(id);
        return toResponse(req);
    }

    @Transactional(readOnly = true)
    public List<RequestUpdateResponse> getRequestHistory(Long requestId) {
        // Verify request exists
        findEntityById(requestId);
        List<RequestUpdate> updates = updateRepository.findByRequestIdOrderByUpdatedAtAscIdAsc(requestId);
        return updates.stream().map(this::toUpdateResponse).collect(Collectors.toList());
    }

    public MaintenanceRequestResponse assignStaff(Long requestId, Long staffId) {
        MaintenanceRequest req = findEntityById(requestId);

        if (req.getStatus() != Status.OPEN) {
            throw new InvalidOperationException("Cannot assign staff: request must be in OPEN status. Current status: " + req.getStatus());
        }

        Staff staff = staffService.findEntityById(staffId);

        if (staff.getSkill() != req.getCategory()) {
            throw new InvalidOperationException("Staff skill '" + staff.getSkill() + "' does not match request category '" + req.getCategory() + "'");
        }

        if (!staff.isAvailable()) {
            throw new InvalidOperationException("Staff member '" + staff.getName() + "' is currently busy and cannot be assigned");
        }

        // Apply assignment
        req.setStatus(Status.ASSIGNED);
        req.setStaff(staff);
        staff.setAvailable(false);
        staffRepository.save(staff);

        LocalDateTime now = LocalDateTime.now();
        req.setUpdatedAt(now);
        MaintenanceRequest updated = requestRepository.save(req);

        // Record history
        RequestUpdate history = new RequestUpdate(updated, Status.ASSIGNED, "Assigned to staff " + staff.getName(), now);
        updateRepository.save(history);

        return toResponse(updated);
    }

    public MaintenanceRequestResponse updateStatus(Long requestId, UpdateStatusRequest dto) {
        MaintenanceRequest req = findEntityById(requestId);
        Status current = req.getStatus();
        Status target = dto.getStatus();

        if (target == Status.CLOSED) {
            throw new InvalidOperationException("Setting status to CLOSED is not allowed through this endpoint. Closing occurs only via feedback.");
        }

        // Validate allowed transitions
        if (current == Status.ASSIGNED && target == Status.IN_PROGRESS) {
            // Valid transition
        } else if (current == Status.IN_PROGRESS && target == Status.RESOLVED) {
            // Valid transition - free the assigned staff
            if (req.getStaff() != null) {
                Staff staff = req.getStaff();
                staff.setAvailable(true);
                staffRepository.save(staff);
            }
        } else {
            throw new InvalidOperationException(
                    "Invalid status transition from " + current + " to " + target +
                    ". Allowed transitions are ASSIGNED -> IN_PROGRESS and IN_PROGRESS -> RESOLVED."
            );
        }

        req.setStatus(target);
        LocalDateTime now = LocalDateTime.now();
        req.setUpdatedAt(now);
        MaintenanceRequest saved = requestRepository.save(req);

        // Record history
        String remark = (dto.getRemark() != null && !dto.getRemark().isBlank())
                ? dto.getRemark()
                : "Status changed to " + target;
        RequestUpdate history = new RequestUpdate(saved, target, remark, now);
        updateRepository.save(history);

        return toResponse(saved);
    }

    public MaintenanceRequestResponse submitFeedback(Long requestId, FeedbackRequest dto) {
        MaintenanceRequest req = findEntityById(requestId);

        if (req.getStatus() != Status.RESOLVED) {
            throw new InvalidOperationException("Feedback can only be provided when request is in RESOLVED status. Current status: " + req.getStatus());
        }

        if (dto.getRating() == null || dto.getRating() < 1 || dto.getRating() > 5) {
            throw new InvalidOperationException("Rating must be between 1 and 5. Provided rating: " + dto.getRating());
        }

        req.setRating(dto.getRating());
        req.setFeedback(dto.getFeedback());
        req.setStatus(Status.CLOSED);

        LocalDateTime now = LocalDateTime.now();
        req.setUpdatedAt(now);
        MaintenanceRequest saved = requestRepository.save(req);

        // Record history
        String remark = (dto.getFeedback() != null && !dto.getFeedback().isBlank())
                ? "Closed with rating " + dto.getRating() + ": " + dto.getFeedback()
                : "Closed with rating " + dto.getRating();
        RequestUpdate history = new RequestUpdate(saved, Status.CLOSED, remark, now);
        updateRepository.save(history);

        return toResponse(saved);
    }

    public MaintenanceRequest findEntityById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance request not found with id: " + id));
    }

    private MaintenanceRequestResponse toResponse(MaintenanceRequest req) {
        Long staffId = req.getStaff() != null ? req.getStaff().getId() : null;
        String staffName = req.getStaff() != null ? req.getStaff().getName() : null;
        Long aptId = req.getResident() != null && req.getResident().getApartment() != null
                ? req.getResident().getApartment().getId() : null;
        String flatNumber = req.getResident() != null && req.getResident().getApartment() != null
                ? req.getResident().getApartment().getFlatNumber() : null;
        String resName = req.getResident() != null ? req.getResident().getName() : null;
        Long resId = req.getResident() != null ? req.getResident().getId() : null;

        return new MaintenanceRequestResponse(
                req.getId(),
                req.getTitle(),
                req.getDescription(),
                req.getCategory(),
                req.getPriority(),
                req.getStatus(),
                req.getCreatedAt(),
                req.getUpdatedAt(),
                resId,
                resName,
                aptId,
                flatNumber,
                staffId,
                staffName,
                req.getRating(),
                req.getFeedback()
        );
    }

    private RequestUpdateResponse toUpdateResponse(RequestUpdate update) {
        return new RequestUpdateResponse(
                update.getId(),
                update.getRequest().getId(),
                update.getStatus(),
                update.getRemark(),
                update.getUpdatedAt()
        );
    }
}
