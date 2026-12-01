package com.example.apartment.model;

import jakarta.persistence.*;

@Entity
@Table(name = "apartments")
public class Apartment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String flatNumber;

    private String block;

    private Integer floor;

    public Apartment() {
    }

    public Apartment(String flatNumber, String block, Integer floor) {
        this.flatNumber = flatNumber;
        this.block = block;
        this.floor = floor;
    }

    public Apartment(Long id, String flatNumber, String block, Integer floor) {
        this.id = id;
        this.flatNumber = flatNumber;
        this.block = block;
        this.floor = floor;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFlatNumber() {
        return flatNumber;
    }

    public void setFlatNumber(String flatNumber) {
        this.flatNumber = flatNumber;
    }

    public String getBlock() {
        return block;
    }

    public void setBlock(String block) {
        this.block = block;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }
}
