package com.gearshare.domain.model;

import com.gearshare.domain.enums.AssetCategory;

/**
 * Unit 1: Concrete Subclass for Heavy Industrial Machinery.
 * Factor operating hours & license requirement for deposit calculation.
 */
public class MachineryAsset extends RentalItem {
    private static final long serialVersionUID = 1L;

    private int operatingHours;
    private boolean requiresOperatorLicense;

    public MachineryAsset(String itemId, String title, String description, String ownerId, 
                          double baseDailyRate, double replacementValue, 
                          int operatingHours, boolean requiresOperatorLicense) {
        super(itemId, title, description, ownerId, AssetCategory.MACHINERY, baseDailyRate, replacementValue);
        this.operatingHours = operatingHours;
        this.requiresOperatorLicense = requiresOperatorLicense;
    }

    @Override
    public double calculateSecurityDeposit() {
        double rate = requiresOperatorLicense ? 0.20 : 0.15;
        return Math.round(this.replacementValue * rate * 100.0) / 100.0;
    }

    public int getOperatingHours() { return operatingHours; }
    public boolean isRequiresOperatorLicense() { return requiresOperatorLicense; }

    public void setOperatingHours(int operatingHours) { this.operatingHours = operatingHours; }
    public void setRequiresOperatorLicense(boolean requiresOperatorLicense) { this.requiresOperatorLicense = requiresOperatorLicense; }
}
