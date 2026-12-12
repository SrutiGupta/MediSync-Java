package com.medisync.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for {@code POST /api/beds}.
 */
public class CreateBedRequest {

    @NotBlank(message = "bedNumber is required")
    private String bedNumber;

    @NotBlank(message = "ward is required")
    private String ward;

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }
}
