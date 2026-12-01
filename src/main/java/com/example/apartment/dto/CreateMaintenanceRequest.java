package com.example.apartment.dto;

import com.example.apartment.model.Category;
import com.example.apartment.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateMaintenanceRequest {

    @NotBlank(message = "title is required")
    private String title;

    private String description;

    @NotNull(message = "category is required")
    private Category category;

    @NotNull(message = "priority is required")
    private Priority priority;

    @NotNull(message = "residentId is required")
    private Long residentId;

    public CreateMaintenanceRequest() {
    }

    public CreateMaintenanceRequest(String title, String description, Category category, Priority priority, Long residentId) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.residentId = residentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Long getResidentId() {
        return residentId;
    }

    public void setResidentId(Long residentId) {
        this.residentId = residentId;
    }
}
