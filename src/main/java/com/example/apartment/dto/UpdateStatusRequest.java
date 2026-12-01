package com.example.apartment.dto;

import com.example.apartment.model.Status;
import jakarta.validation.constraints.NotNull;

public class UpdateStatusRequest {

    @NotNull(message = "status is required")
    private Status status;

    private String remark;

    public UpdateStatusRequest() {
    }

    public UpdateStatusRequest(Status status, String remark) {
        this.status = status;
        this.remark = remark;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
