package com.example.apartment.dto;

public class ResidentResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private Long apartmentId;
    private String flatNumber;

    public ResidentResponse() {
    }

    public ResidentResponse(Long id, String name, String email, String phone, Long apartmentId, String flatNumber) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.apartmentId = apartmentId;
        this.flatNumber = flatNumber;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Long getApartmentId() {
        return apartmentId;
    }

    public void setApartmentId(Long apartmentId) {
        this.apartmentId = apartmentId;
    }

    public String getFlatNumber() {
        return flatNumber;
    }

    public void setFlatNumber(String flatNumber) {
        this.flatNumber = flatNumber;
    }
}
