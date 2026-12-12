package com.medisync.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for {@code POST /api/beds/release}.
 */
public class ReleaseBedRequest {

    @NotBlank(message = "bedId is required")
    private String bedId;

    public String getBedId() {
        return bedId;
    }

    public void setBedId(String bedId) {
        this.bedId = bedId;
    }
}
