package com.gearshare.domain.model;

import com.gearshare.domain.enums.AssetCategory;

/**
 * Unit 1: Concrete Subclass for Cinema & Studio Electronics.
 * Polymorphically calculates security deposit based on sensor fragility.
 */
public class ElectronicsAsset extends RentalItem {
    private static final long serialVersionUID = 1L;

    private boolean fragileSensors;
    private int shutterCount;

    public ElectronicsAsset(String itemId, String title, String description, String ownerId, 
                            double baseDailyRate, double replacementValue, 
                            boolean fragileSensors, int shutterCount) {
        super(itemId, title, description, ownerId, AssetCategory.ELECTRONICS, baseDailyRate, replacementValue);
        this.fragileSensors = fragileSensors;
        this.shutterCount = shutterCount;
    }

    /**
     * Polymorphic implementation:
     * High-end electronics with fragile sensors hold 25% of replacement value in escrow,
     * otherwise 15%.
     */
    @Override
    public double calculateSecurityDeposit() {
        double rate = fragileSensors ? 0.25 : 0.15;
        return Math.round(this.replacementValue * rate * 100.0) / 100.0;
    }

    public boolean isFragileSensors() { return fragileSensors; }
    public int getShutterCount() { return shutterCount; }

    public void setFragileSensors(boolean fragileSensors) { this.fragileSensors = fragileSensors; }
    public void setShutterCount(int shutterCount) { this.shutterCount = shutterCount; }
}
