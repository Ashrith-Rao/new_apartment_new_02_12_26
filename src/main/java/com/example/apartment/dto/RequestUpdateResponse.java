package com.example.apartment.dto;

import com.example.apartment.model.Status;

import java.time.LocalDateTime;

public class RequestUpdateResponse {

    private Long id;
    private Long requestId;
    private Status status;
    private String remark;
    private LocalDateTime updatedAt;

    public RequestUpdateResponse() {
    }

    public RequestUpdateResponse(Long id, Long requestId, Status status, String remark, LocalDateTime updatedAt) {
        this.id = id;
        this.requestId = requestId;
        this.status = status;
        this.remark = remark;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
