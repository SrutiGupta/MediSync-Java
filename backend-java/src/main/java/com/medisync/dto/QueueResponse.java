package com.medisync.dto;

import java.util.List;

/**
 * Response payload for {@code GET /api/queue}.
 */
public class QueueResponse {

    private int queueLength;
    private List<QueuePatientDto> patients;

    public QueueResponse() {
    }

    public QueueResponse(int queueLength, List<QueuePatientDto> patients) {
        this.queueLength = queueLength;
        this.patients = patients;
    }

    public int getQueueLength() {
        return queueLength;
    }

    public void setQueueLength(int queueLength) {
        this.queueLength = queueLength;
    }

    public List<QueuePatientDto> getPatients() {
        return patients;
    }

    public void setPatients(List<QueuePatientDto> patients) {
        this.patients = patients;
    }
}
