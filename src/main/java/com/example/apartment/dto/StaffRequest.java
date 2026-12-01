package com.example.apartment.dto;

import com.example.apartment.model.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class StaffRequest {

    @NotBlank(message = "name is required")
    private String name;

    private String phone;

    @NotNull(message = "skill is required")
    private Category skill;

    private Boolean available = true;

    public StaffRequest() {
    }

    public StaffRequest(String name, String phone, Category skill, Boolean available) {
        this.name = name;
        this.phone = phone;
        this.skill = skill;
        this.available = available != null ? available : true;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Category getSkill() {
        return skill;
    }

    public void setSkill(Category skill) {
        this.skill = skill;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}
