package com.example.apartment.model;

import jakarta.persistence.*;

@Entity
@Table(name = "staff")
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category skill;

    @Column(nullable = false)
    private boolean available = true;

    public Staff() {
    }

    public Staff(String name, String phone, Category skill, boolean available) {
        this.name = name;
        this.phone = phone;
        this.skill = skill;
        this.available = available;
    }

    public Staff(Long id, String name, String phone, Category skill, boolean available) {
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
