package com.gearshare.domain.model;

import com.gearshare.domain.enums.AssetCategory;

/**
 * Unit 1: Concrete Subclass for Specialized Commercial Vehicles.
 * Polymorphically calculates security deposit factoring mileage limits.
 */
public class VehicleAsset extends RentalItem {
    private static final long serialVersionUID = 1L;

    private String licensePlate;
    private double mileageLimitPerDay;

    public VehicleAsset(String itemId, String title, String description, String ownerId, 
                        double baseDailyRate, double replacementValue, 
                        String licensePlate, double mileageLimitPerDay) {
        super(itemId, title, description, ownerId, AssetCategory.VEHICLE, baseDailyRate, replacementValue);
        this.licensePlate = licensePlate;
        this.mileageLimitPerDay = mileageLimitPerDay;
    }

    @Override
    public double calculateSecurityDeposit() {
        return Math.round(this.replacementValue * 0.10 * 100.0) / 100.0;
    }

    public String getLicensePlate() { return licensePlate; }
    public double getMileageLimitPerDay() { return mileageLimitPerDay; }

    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    public void setMileageLimitPerDay(double mileageLimitPerDay) { this.mileageLimitPerDay = mileageLimitPerDay; }
}
