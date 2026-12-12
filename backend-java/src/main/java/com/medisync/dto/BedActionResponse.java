package com.medisync.dto;

/**
 * Response payload for bed mutations returning a message and the affected bed.
 */
public class BedActionResponse {

    private String message;
    private Object bed;

    public BedActionResponse() {
    }

    public BedActionResponse(String message, Object bed) {
        this.message = message;
        this.bed = bed;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getBed() {
        return bed;
    }

    public void setBed(Object bed) {
        this.bed = bed;
    }
}
