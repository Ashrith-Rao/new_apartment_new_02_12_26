package com.example.apartment.dto;

import com.example.apartment.model.Category;

public class StaffResponse {

    private Long id;
    private String name;
    private String phone;
    private Category skill;
    private boolean available;

    public StaffResponse() {
    }

    public StaffResponse(Long id, String name, String phone, Category skill, boolean available) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.skill = skill;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
