package com.pm.mlmodelv2.presentation.dtos;

/**
 * API DTO for health check
 */
public class HealthResponseDTO {
    private String status;

    public HealthResponseDTO() {
    }

    public HealthResponseDTO(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

