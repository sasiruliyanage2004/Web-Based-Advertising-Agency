package com.example.Web_Based.Advertising.Agency.factory;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignCategory;
import com.example.Web_Based.Advertising.Agency.model.CampaignStatus;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.dto.CampaignCreationRequest;
import org.springframework.stereotype.Component;

@Component
public class PropertyCampaignFactory implements CampaignFactory {

    @Override
    public Campaign createCampaign(CampaignCreationRequest request, User owner) {
        validatePropertyRequirements(request);

        Campaign campaign = createBaseCampaign(request, owner);
        applyPropertySpecificLogic(campaign, request);

        return campaign;
    }

    @Override
    public boolean supports(CampaignCategory category) {
        return category == CampaignCategory.PROPERTY;
    }

    @Override
    public CampaignCategory getSupportedCategory() {
        return CampaignCategory.PROPERTY;
    }

    private Campaign createBaseCampaign(CampaignCreationRequest request, User owner) {
        Campaign campaign = new Campaign();
        campaign.setCampaignName(request.getCampaignName());
        campaign.setCategory(request.getCategory());
        campaign.setDescription(request.getDescription());
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        campaign.setBrand(request.getBrand());
        campaign.setTargetAudience(request.getTargetAudience());
        campaign.setOwner(owner);
        campaign.setStatus(CampaignStatus.DRAFT);
        return campaign;
    }

    private void applyPropertySpecificLogic(Campaign campaign, CampaignCreationRequest request) {
        // Set property-specific defaults
        if (campaign.getTargetAudience() == null || campaign.getTargetAudience().isEmpty()) {
            campaign.setTargetAudience("Property seekers aged 25-55");
        }

        // Add property-specific data
        String enhancedDescription = campaign.getDescription();
        if (request.getCategorySpecificData() != null) {
            String propertyType = (String) request.getCategorySpecificData().get("propertyType");
            String location = (String) request.getCategorySpecificData().get("location");

            if (propertyType != null) {
                enhancedDescription += "\nProperty Type: " + propertyType;
            }
            if (location != null) {
                enhancedDescription += "\nLocation: " + location;
            }
        }
        campaign.setDescription(enhancedDescription);
    }

    private void validatePropertyRequirements(CampaignCreationRequest request) {
        if (request.getCategorySpecificData() != null) {
            String location = (String) request.getCategorySpecificData().get("location");
            if (location == null || location.trim().isEmpty()) {
                throw new IllegalArgumentException("Location is required for property campaigns");
            }
        }
    }
}
