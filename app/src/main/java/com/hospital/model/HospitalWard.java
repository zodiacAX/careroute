package com.hospital.model;

/**
 * Tracks bed occupancy and ICU/Trauma readiness for a government hospital department ward.
 */
public class HospitalWard {
    private final String wardId;
    private final String wardName;
    private final Department department;
    private final int totalBeds;
    private final boolean icuEquipped;
    private int occupiedBeds;

    public HospitalWard(
            String wardId,
            String wardName,
            Department department,
            int totalBeds,
            int occupiedBeds,
            boolean icuEquipped
    ) {
        if (totalBeds <= 0) {
            throw new IllegalArgumentException("Total beds must be positive.");
        }
        this.wardId = wardId;
        this.wardName = wardName;
        this.department = department;
        this.totalBeds = totalBeds;
        this.occupiedBeds = Math.max(0, Math.min(totalBeds, occupiedBeds));
        this.icuEquipped = icuEquipped;
    }

    public String getWardId() {
        return wardId;
    }

    public String getWardName() {
        return wardName;
    }

    public Department getDepartment() {
        return department;
    }

    public int getTotalBeds() {
        return totalBeds;
    }

    public int getOccupiedBeds() {
        return occupiedBeds;
    }

    public int getAvailableBeds() {
        return totalBeds - occupiedBeds;
    }

    public boolean isIcuEquipped() {
        return icuEquipped;
    }

    public synchronized boolean reserveBed() {
        if (occupiedBeds >= totalBeds) {
            return false;
        }
        occupiedBeds++;
        return true;
    }

    public synchronized boolean releaseBed() {
        if (occupiedBeds <= 0) {
            return false;
        }
        occupiedBeds--;
        return true;
    }
}
