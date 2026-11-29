package com.gearshare.domain.enums;

/**
 * Unit 1: Enumeration representing equipment categories in GearShare.
 */
public enum AssetCategory {
    ELECTRONICS("Cinema & Studio Electronics"),
    MACHINERY("Heavy Industrial Machinery"),
    VEHICLE("Specialized Commercial Vehicles");

    private final String displayName;

    AssetCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
