package com.example.Web_Based.Advertising.Agency.model;

public enum CampaignCategory {
    AUTOMOTIVE("Automotive"),
    PROPERTY("Property"),
    MOBILE_PHONES("Mobile Phones"),
    ELECTRONICS("Electronics"),
    FASHION_AND_BEAUTY("Fashion and Beauty"),
    EDUCATION("Education"),
    OTHER("Other");

    private final String displayName;

    CampaignCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
