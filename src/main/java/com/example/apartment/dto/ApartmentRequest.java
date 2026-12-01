package com.example.apartment.dto;

import jakarta.validation.constraints.NotBlank;

public class ApartmentRequest {

    @NotBlank(message = "flatNumber is required")
    private String flatNumber;

    private String block;

    private Integer floor;

    public ApartmentRequest() {
    }

    public ApartmentRequest(String flatNumber, String block, Integer floor) {
        this.flatNumber = flatNumber;
        this.block = block;
        this.floor = floor;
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
