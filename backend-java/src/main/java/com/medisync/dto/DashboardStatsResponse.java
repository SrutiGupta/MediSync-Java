package com.medisync.dto;

/**
 * Response payload for {@code GET /api/dashboard/stats}.
 */
public class DashboardStatsResponse {

    private long totalPatients;
    private long waitingPatients;
    private long admittedPatients;
    private long dischargedPatients;
    private long availableBeds;
    private long occupiedBeds;

    public DashboardStatsResponse() {
    }

    public DashboardStatsResponse(
            long totalPatients,
            long waitingPatients,
            long admittedPatients,
            long dischargedPatients,
            long availableBeds,
            long occupiedBeds
    ) {
        this.totalPatients = totalPatients;
        this.waitingPatients = waitingPatients;
        this.admittedPatients = admittedPatients;
        this.dischargedPatients = dischargedPatients;
        this.availableBeds = availableBeds;
        this.occupiedBeds = occupiedBeds;
    }

    public long getTotalPatients() {
        return totalPatients;
    }

    public void setTotalPatients(long totalPatients) {
        this.totalPatients = totalPatients;
    }

    public long getWaitingPatients() {
        return waitingPatients;
    }

    public void setWaitingPatients(long waitingPatients) {
        this.waitingPatients = waitingPatients;
    }

    public long getAdmittedPatients() {
        return admittedPatients;
    }

    public void setAdmittedPatients(long admittedPatients) {
        this.admittedPatients = admittedPatients;
    }

    public long getDischargedPatients() {
        return dischargedPatients;
    }

    public void setDischargedPatients(long dischargedPatients) {
        this.dischargedPatients = dischargedPatients;
    }

    public long getAvailableBeds() {
        return availableBeds;
    }

    public void setAvailableBeds(long availableBeds) {
        this.availableBeds = availableBeds;
    }

    public long getOccupiedBeds() {
        return occupiedBeds;
    }

    public void setOccupiedBeds(long occupiedBeds) {
        this.occupiedBeds = occupiedBeds;
    }
}
